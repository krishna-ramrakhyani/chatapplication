package backend;

import java.io.*;
import java.net.*;
import java.util.*;
import Helpers.CommunicationHelperConstants;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import sql.DBConnect;
public class ServerReceive extends Thread{
	Socket clientSocket;
	BufferedReader readStream;
	PrintWriter writeStream;
	Map<String, Socket> clients;
        Map<String, Boolean> users;
	String str, name = "";
        Connection conn;
        boolean status = true;
        boolean loginStatus = false;
	public ServerReceive(Socket clientSocket, ChatServer refObj){
		this.clientSocket = clientSocket;
                conn = DBConnect.getConnection();
		clients = refObj.getClients();
                users = refObj.getUsers();
                initialize();
	}
        private void initialize(){
            try{
                readStream = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                writeStream = new PrintWriter(clientSocket.getOutputStream(), true);
            }catch(IOException e){
                System.out.println(e);
            }
            
        }
        private void broadcastNewLoggedInUser(String username)throws IOException{
            for (String user : clients.keySet()) {
                Socket userSocket = clients.get(user);
                String statusString = MessageHandler.prepareUserStatusMessage(username, true);
                new PrintWriter(userSocket.getOutputStream(), true).println(statusString);
            }
        }
        private void broadcastNewLoggedOutUser(String username)throws IOException{
            for (String user : clients.keySet()) {
                Socket userSocket = clients.get(user);
                String statusString = MessageHandler.prepareUserStatusMessage(username, false);
                new PrintWriter(userSocket.getOutputStream(), true).println(statusString);
            }
        }
        private boolean signup(User user){
            boolean signUpSuccessful = false;
            try{
                PreparedStatement check = conn.prepareStatement("SELECT email FROM users WHERE email = ? AND password = ?");
                check.setString(1, user.email);
                check.setString(2, user.password);
                ResultSet rs = check.executeQuery();
                if(!rs.next()){
                    PreparedStatement ps = conn.prepareStatement("INSERT INTO users (email, password) VALUES (?, ?)");
                    ps.setString(1, user.email);
                    ps.setString(2, user.password);
                    if(ps.executeUpdate() > 0){
                        signUpSuccessful = true;
                        this.name = user.email;
                    }
                }else{
                    return false;
                }  
            }catch (SQLException e){
                System.out.println(e);
            }
            return signUpSuccessful;
        }
        private String sendUsers(){
            String usersString = null;
            for (String user : users.keySet()) {
                if (user.equals(name)) {
                    continue;
                }
                if(usersString == null){
                    usersString = user + ":" + users.get(user);
                }else{
                    usersString += ", " + user + ":" + users.get(user);
                }
            }
            return CommunicationHelperConstants.USERLIST + "=" + (usersString);
        }
        private boolean login(User user){
            boolean loginSuccessful = false;
            if(!clients.containsKey(user.email)){
                try{
                    PreparedStatement ps = conn.prepareStatement("SELECT email FROM users WHERE email = ? AND password = ?");
                    ps.setString(1, user.email);
                    ps.setString(2, user.password);
                    ResultSet rs = ps.executeQuery();
                    if(rs.next()){
                        loginStatus = true;
                        loginSuccessful = true;
                        this.name = user.email;
                    }
                }catch (SQLException e){
                    System.out.println(e);
                }
            }else{
                loginStatus = true;
            }
            
            return loginSuccessful;
        }
        public String makeLoginResultString(boolean resultState, String resultMessage){
            return CommunicationHelperConstants.LOGIN + "=" + resultState + ":" + resultMessage;
        }
        public String makeSignUpResultString(boolean resultState, String resultMessage){
            return CommunicationHelperConstants.SIGNUP + "=" + resultState + ":" + resultMessage;
        }
	public void run(){
		try{
                    while(status){
                        str = readStream.readLine();
                        int type = MessageHandler.parseMessageType(str);
                        switch(type){
                            case CommunicationHelperConstants.LOGIN:
                                User user = MessageHandler.parseUserCredentials(str);
                                boolean success = login(user);
                                if(success){
                                    System.out.println("dekh dekh");
                                    writeStream.println(makeLoginResultString(success, user.email));
                                    users.replace(user.email, true);
                                    writeStream.println(sendUsers());
                                    broadcastNewLoggedInUser(user.email);
                                    clients.put(name, clientSocket);
                                }else if(loginStatus){
                                    writeStream.println(makeLoginResultString(!loginStatus, "already logged in"));
                                }else{
                                    writeStream.println(makeLoginResultString(success, "sign up"));
                                }
                                break;
                            case CommunicationHelperConstants.EXIT:
                                status = false;
                                writeStream.println(MessageHandler.prepareExitMessage());
                                users.replace(name, false);
                                broadcastNewLoggedOutUser(name);
                                clients.remove(name);
                                break;
                            case CommunicationHelperConstants.SIGNUP:
                                User newUser = MessageHandler.parseUserCredentials(str);
                                boolean signUpSuccess = signup(newUser);
                                
                                if(signUpSuccess){
                                    writeStream.println(makeSignUpResultString(signUpSuccess, newUser.email));
                                    clients.put(name, clientSocket);
                                }else{
                                    writeStream.println(makeSignUpResultString(signUpSuccess, "exists"));
                                }
                        }
//				if(str.equals("exit")){
//					writeStream.println(str);
//					clients.remove(name);
//					break;
//				}else if(str != null){
//					System.out.println(str);
//					List<String> arr = MessageHandler.parse(str);
//            		String receiverName = arr.get(0);
//            		str = name + ": " + arr.get(1);
//            		System.out.println(str);
//            		new ServerSend(clients.get(receiverName), str).start();
//				}
                    }
//			System.out.println("Client " + name + " disconnected");
                    readStream.close();
                    clientSocket.close();
		}catch(IOException e){
                    e.printStackTrace();
			System.out.println(e);
		}	
	}
}