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
	private Socket clientSocket, broadcastSocket;
	private BufferedReader readStream;
	private PrintWriter writeStream;
	private final Map<String, Socket> clients;
        Map<String, Socket> tp;
        private final Map<String, Boolean> users;
	private String name = "";
        private Connection conn;
        private ChatServer refObj;
        private boolean loginStatus = false;
	public ServerReceive(Socket clientSocket, Socket broadcastSocket, ChatServer refObj){
            this.clientSocket = clientSocket;
            this.broadcastSocket = broadcastSocket;
            conn = DBConnect.getConnection();
            clients = refObj.getClients();
            users = refObj.getUsers();
            tp = refObj.getBroadcastSockets();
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
        private XMLObject sendUsers(){
            ArrayList<String> data = new ArrayList<>();
            data.add("<data-packet>");
            data.add("	<message-type>" + CommunicationHelperConstants.USERLIST +"</message-type>");
            String usersString = null;
            for (String user : users.keySet()) {
                if (user.equals(name)) {
                    continue;
                }
                if(usersString == null){
                    
                    usersString = user + ":" + users.get(user);
                    data.add("	<user>" + usersString + "</user>");
                }else{
                    usersString = user + ":" + users.get(user);
                    data.add("	<user>" + usersString + "</user>");
                }
            }
            data.add("</data-packet>");
            return new XMLObject(data);
        }
        private void sendMessage(String message, String email, String sender)throws IOException{
            Socket clientSocket = clients.get(email);
            String str = "";
            XMLObject msg;
            if(clientSocket != null){
//                str = MessageHandler.prepareUserReceiveMessage(message, sender);
                msg = MessageHandler.prepareUserReceiveMessage(message, sender);
                new PrintWriter(clientSocket.getOutputStream(), true).println(msg);
            }else{
                ArrayList<String> data = new ArrayList<>();
                data.add("<data-packet>");
                data.add("	<message-type>" + CommunicationHelperConstants.MESSAGEERROR +"</message-type>");
                data.add("	<sender>" + email + "</sender>");
                data.add("	<message>" + "User is offline" + "</message>");
                data.add("</data-packet>");
//                str = CommunicationHelperConstants.MESSAGEERROR + "=" + email + ":" + "User is Offline";
                writeStream.println(new XMLObject(data));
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
        public XMLObject makeLoginResultString(boolean resultState, String resultMessage){
            ArrayList<String> data = new ArrayList<>();
            data.add("<data-packet>");
            data.add("	<message-type>" + CommunicationHelperConstants.LOGIN +"</message-type>");
            data.add("	<result-state>" + resultState + "</result-state>");
            data.add("	<result-message>" + resultMessage + "</result-message>");
            data.add("</data-packet>");
            return new XMLObject(data);
//            return CommunicationHelperConstants.LOGIN + "=" + resultState + ":" + resultMessage;
        }
        public XMLObject makeSignUpResultString(boolean resultState, String resultMessage){
            ArrayList<String> data = new ArrayList<>();
            data.add("<data-packet>");
            data.add("	<message-type>" + CommunicationHelperConstants.SIGNUP +"</message-type>");
            data.add("	<result-state>" + resultState + "</result-state>");
            data.add("	<result-message>" + resultMessage + "</result-message>");
            data.add("</data-packet>");
            return new XMLObject(data);
//            return CommunicationHelperConstants.SIGNUP + "=" + resultState + ":" + resultMessage;
        }
        
	public void run(){
            try{
                boolean status = true;
                OnlineStatusChecker statusObj = new OnlineStatusChecker(refObj, tp, users);
                while(status){
                    String str = readStream.readLine();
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
                                
                                statusObj.startChecking(user.email, broadcastSocket);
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
                            statusObj.stopChecking();
                            clients.remove(name);
                            break;
                        case CommunicationHelperConstants.SIGNUP:
                            User newUser = MessageHandler.parseUserCredentials(str);
                            boolean signUpSuccess = signup(newUser);

                            if(signUpSuccess){
                                writeStream.println(makeSignUpResultString(signUpSuccess, newUser.email));
                                users.put(newUser.email, true);
                                writeStream.println(sendUsers());

//                                broadcastNewLoggedInUser(newUser.email);
                                statusObj.startChecking(newUser.email, broadcastSocket);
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