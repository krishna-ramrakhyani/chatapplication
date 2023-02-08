package backend;

import java.io.*;
import java.net.*;
import java.util.*;
public class ClientSend extends Thread{
	Socket s;
	String name, msg = "";
	PrintWriter serverWrite;
	public ClientSend(Socket s, PrintWriter serverWrite){
		this.s = s;
		this.serverWrite = serverWrite;
	}
	public void run(){
		try{
			BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
			while(!"exit".equalsIgnoreCase(name)){
				System.out.println("Enter name of the receiver: ");
        		name = br.readLine();
        		if("exit".equalsIgnoreCase(name)){
        			serverWrite.println(name);
    				break;
				}
        		System.out.println("Enter message you want to send: ");
        		msg = br.readLine();
//        		JSONObject json = MessageHandler.stringify(name, msg);
//        		serverWrite.println(json);
			}
		}catch(IOException e){
			System.out.println(e);
		}	
	}

	
}