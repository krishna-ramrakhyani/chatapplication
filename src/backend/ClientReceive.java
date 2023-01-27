package backend;

import Helpers.CommunicationHelperConstants;
import java.io.*;
import java.net.*;
import java.util.*;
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
	public void run(){
            try{
                while(status){
                    str = serverRead.readLine();
                    int type = MessageHandler.parseMessageType(str);
                    switch(type){
                        case CommunicationHelperConstants.LOGIN:
                            boolean loginStatus = MessageHandler.parseLoginStatus(str);
                            if(loginStatus){
                                refObj.onLoginSuccessful(MessageHandler.parseLoginStatus(str));
                            }else{
                                System.out.println("please signup");
                            }
                            break;
                        case CommunicationHelperConstants.EXIT:
                            status = false;
                            s.close();
                            break;
                    }
                }        
            }catch(IOException e){
                    // e.printStackTrace();
                    System.out.println(e);
            }	
	}
}