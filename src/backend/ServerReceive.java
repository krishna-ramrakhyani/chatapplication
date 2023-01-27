package backend;

import java.io.*;
import java.net.*;
import java.util.*;
import Helpers.CommunicationHelperConstants;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import sql.DBConnect;
public class ServerReceive extends Thread{
	Socket clientSocket;
	BufferedReader readStream;
	PrintWriter writeStream;
	Map<String, Socket> clients;
	String str, name = "";
        Connection conn;
        boolean status = true;
	public ServerReceive(Socket clientSocket, BufferedReader readStream, PrintWriter writeStream, ChatServer refObj){
		this.clientSocket = clientSocket;
		this.readStream = readStream;
		this.writeStream = writeStream;
                conn = DBConnect.getConnection();
		clients = refObj.getClients();
	}
        private boolean signup(User user){
            boolean signUpSuccessful = false;
            try{
                PreparedStatement ps = conn.prepareStatement("INSERT INTO users (email, password) VALUES (?, ?)");
                ps.setString(1, user.email);
                ps.setString(2, user.password);
                if(ps.executeUpdate() > 0){
                    signUpSuccessful = true;
                    this.name = user.email;
                }
            }catch (SQLException e){
                System.out.println(e);
            }
            return signUpSuccessful;
        }
        private boolean login(User user){
            boolean loginSuccessful = false;
            try{
                PreparedStatement ps = conn.prepareStatement("SELECT email FROM users WHERE email = ? AND password = ?");
                ps.setString(1, user.email);
                ps.setString(2, user.password);
                ResultSet rs = ps.executeQuery();
                if(rs.next()){
                    loginSuccessful = true;
                    this.name = user.email;
                }
            }catch (SQLException e){
                System.out.println(e);
            }
            return loginSuccessful;
        }
        public String makeLoginResultString(boolean resultState){
            return CommunicationHelperConstants.LOGIN + "=" + resultState;
        }
        public String makeSignUpResultString(boolean resultState){
            return CommunicationHelperConstants.SIGNUP + "=" + resultState;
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
                                writeStream.println(makeLoginResultString(success));
                                if(success){
                                    System.out.println("dekh dekh");
                                    clients.put(name, clientSocket);
                                }                               
                                break;
                            case CommunicationHelperConstants.EXIT:
                                status = false;
                                writeStream.println(MessageHandler.prepareExitMessage());
                                break;
                            case CommunicationHelperConstants.SIGNUP:
                                User newUser = MessageHandler.parseUserCredentials(str);
                                boolean signUpSuccess = signup(newUser);
                                writeStream.println(makeSignUpResultString(signUpSuccess));
                                if(signUpSuccess){
                                    clients.put(name, clientSocket);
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
			System.out.println(e);
		}	
	}
}