package backend;

import Helpers.CommunicationHelperConstants;
import java.io.*;
import java.net.*;
import java.util.*;
import javax.swing.JOptionPane;
public class ClientReceive extends Thread{
	Socket s;
	String str = "";
	BufferedReader serverRead;
        boolean status = true;
        ChatClient refObj;
	public ClientReceive(Socket s, BufferedReader serverRead, ChatClient refObj){
            this.s = s;
            this.serverRead = serverRead;
            this.refObj = refObj;
	}
        @Override
	public void run(){
            try{
                while(status){
                    str = serverRead.readLine();
                    int type = MessageHandler.parseMessageType(str);
                    switch(type){
                        case CommunicationHelperConstants.LOGIN:
                            boolean loginStatus = MessageHandler.parseLoginStatus(str);
                            String statusMessage = MessageHandler.parseLoginMessage(str);
                            if(loginStatus){
                                refObj.onLoginSuccessful(loginStatus, statusMessage);
                            }else{
                                if("already logged in".equals(statusMessage)){
                                    System.out.println("already logged in");
                                    JOptionPane.showMessageDialog(null, "Already Logged in", "Error", JOptionPane.ERROR_MESSAGE);
                                }else if("sign up".equals(statusMessage)){
                                    System.out.println("Please sign up");
                                    JOptionPane.showMessageDialog(null, "Please sign up", "Error", JOptionPane.ERROR_MESSAGE);
                                }
                            }
                            break;
                        case CommunicationHelperConstants.EXIT:
                            status = false;
                            s.close();
                            break;
                        case CommunicationHelperConstants.SIGNUP:
                            boolean signUpStatus = MessageHandler.parseLoginStatus(str);
                            String signUpStatusMessage = MessageHandler.parseLoginMessage(str);
                            if(signUpStatus){
                                refObj.onSignUpSuccessful(signUpStatus, signUpStatusMessage);
                            }else{
                                JOptionPane.showMessageDialog(null, "User account already exists", "Error", JOptionPane.ERROR_MESSAGE);
                            }
                            break;
                        case CommunicationHelperConstants.USERLIST:
                            HashMap<String, Boolean> users = MessageHandler.parseUsers(str);
//                            List<String> users = MessageHandler.parseUsers(str);
                            refObj.c.addUsers(users);
                            break;
                        case CommunicationHelperConstants.USERSTATUS:
                            String username = MessageHandler.parseUserStatusMessage(str);
                            boolean userStatus = MessageHandler.parseUserStatus(str);
                            refObj.c.changeUserOnlineStatus(username, userStatus);
                            break;
                        case CommunicationHelperConstants.MESSAGE:
                            String[] message = MessageHandler.parseUserReceiveMessage(str);
                            refObj.c.receiveMessage(message[1], message[0]);
                            break;
                    }
                }        
            }catch(IOException e){
                    // e.printStackTrace();
                    System.out.println(e);
            }	
	}
}