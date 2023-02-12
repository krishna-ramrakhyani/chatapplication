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
//		try{
//                    
//                }
//		}catch(IOException e){
//                    System.out.println(e);
//		}	
	}

	
}