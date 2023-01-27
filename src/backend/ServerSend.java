package Backend;

import java.io.*;
import java.net.*;
import java.util.*;
public class ServerSend extends Thread{
	Socket clientSocket;
	PrintWriter writeStream;
	String input = "";
	public ServerSend(Socket clientSocket, String input){
		this.clientSocket = clientSocket;
		this.input = input;
	}
	public void run(){
		try{
			BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
			writeStream = new PrintWriter(clientSocket.getOutputStream(), true);
			writeStream.println(input);
		}catch(IOException e){
			System.out.println(e);
		}	
	}
}