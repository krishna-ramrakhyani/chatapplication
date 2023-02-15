package backend;

import Helpers.CommunicationHelperConstants;
import gui.CustomDialog;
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
        private void initializeDialog(String message){
            CustomDialog cObj = new CustomDialog(refObj.login, false){
                @Override
                public void actions(String btnClicked, Object src){
                    if(btnClicked.equals("OK")){
                        dispose();
                    }
                }
            };
            cObj.showDialog(message, "error", CustomDialog.OK_OPTION, CustomDialog.WARNING_ICON);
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
                                    initializeDialog("Already Logged in");
                                }else if("sign up".equals(statusMessage)){
                                    initializeDialog("Please sign up");
                                }
                            }
                            break;
                        case CommunicationHelperConstants.EXIT:
                            status = false;
                            refObj.statusObj.stopReading();
                            s.close();
                            break;
                        case CommunicationHelperConstants.SIGNUP:
                            boolean signUpStatus = MessageHandler.parseLoginStatus(str);
                            String signUpStatusMessage = MessageHandler.parseLoginMessage(str);
                            if(signUpStatus){
                                refObj.onSignUpSuccessful(signUpStatus, signUpStatusMessage);
                            }else{
                                initializeDialog("User account already exists");
                            }
                            break;
                        case CommunicationHelperConstants.USERLIST:
                            HashMap<String, Boolean> users = MessageHandler.parseUsers(str);
                            refObj.c.addUsers(users);
                            break;
//                        case CommunicationHelperConstants.USERSTATUS:
//                            String username = MessageHandler.parseUserStatusMessage(str);
//                            boolean userStatus = MessageHandler.parseUserStatus(str);
//                            refObj.c.changeUserOnlineStatus(username, userStatus);
//                            break;
                        case CommunicationHelperConstants.MESSAGE:
                            String[] message = MessageHandler.parseUserReceiveMessage(str);
                            refObj.c.receiveMessage(message[1], message[0]);
                            break;
                        case CommunicationHelperConstants.MESSAGEERROR:
                            String[] error = MessageHandler.parseUserReceiveMessage(str);
                            refObj.c.removeAllMessages(error[0]);
                            initializeDialog(error[1]);
                            break;
                    }
                }        
            }catch(IOException e){
                    // e.printStackTrace();
                    System.out.println(e);
            }	
	}
}