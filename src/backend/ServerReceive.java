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
        ChatServer refObj;
        boolean status = true;
        boolean loginStatus = false;
	public ServerReceive(Socket clientSocket, ChatServer refObj){
            this.clientSocket = clientSocket;
            conn = DBConnect.getConnection();
            clients = refObj.getClients();
            users = refObj.getUsers();
            this.refObj = refObj;
            initialize();
	}
        private void initialize(){
            System.out.println("server started");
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
        private void sendMessage(String message, String email, String sender)throws IOException{
            Socket clientSocket = clients.get(email);
            String str = "";
            if(clientSocket != null){
                str = MessageHandler.prepareUserReceiveMessage(message, sender);
                new PrintWriter(clientSocket.getOutputStream(), true).println(str);
            }else{
                str = CommunicationHelperConstants.MESSAGEERROR + "=" + email + ":" + "User is Offline";
                writeStream.println(str);
            }
            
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
                                    users.put(newUser.email, true);
                                    writeStream.println(sendUsers());
                                    
                                    broadcastNewLoggedInUser(newUser.email);
                                    clients.put(newUser.email, clientSocket);
                                    
                                }else{
                                    writeStream.println(makeSignUpResultString(signUpSuccess, "exists"));
                                }
                                break;
                            case CommunicationHelperConstants.MESSAGE:
                                String[] arr = MessageHandler.parseUserSendMessage(str);
                                sendMessage(arr[2], arr[1], arr[0]);
                                break;
                        }
                    }
                    readStream.close();
                    clientSocket.close();
		}catch(IOException e){
                    e.printStackTrace();
                    System.out.println(e);
		}	
	}
}