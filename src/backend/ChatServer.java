package backend;

import java.io.*;
import java.net.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.*;
import java.util.regex.*;
import sql.DBConnect;

public class ChatServer{
        private Connection conn;
	private PrintWriter writeStream;
	private BufferedReader readStream;
	private ServerSocket s;
	private Map<String, Socket> clients;

	public ChatServer(){
            try{   
                initialize();
                createDatabase();
                acceptClients();
            }catch(IOException e){
                    System.out.println(e);
            }
	}
        
        public void createDatabase(){
            try{
                Statement stmt = conn.createStatement();

                //CREATE TABLE table_name(COLUMN1 DATATYPE, .....)
                stmt.execute("CREATE TABLE IF NOT EXISTS " + "users" + 
                                 "(" + "email" + " TEXT, " +
                                 "password" + " TEXT)");

            }catch(SQLException se){
                    System.out.println("Caught " + se);
            }
        }
        
	public void  initialize()throws IOException{
		s = new ServerSocket(8765);
                conn = DBConnect.getConnection();
		clients = new HashMap<String, Socket>();
	}

	public void acceptClients()throws IOException{
		while(true){
			Socket clientSocket = s.accept();
			readStream = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
			writeStream = new PrintWriter(clientSocket.getOutputStream(), true);

//			System.out.println("Client has been connected waiting for name.");
//			String clientName = acceptName(readStream, writeStream);
//			if(clientName != null){
//				clients.put(clientName, clientSocket);
                        new ServerReceive(clientSocket, readStream, writeStream, this).start();		
//			}	
		}
	}
	
	public String acceptName(BufferedReader readStream, PrintWriter writeStream){
		try{
			String nameMessage = readStream.readLine();
			System.out.println("Got A Message");
			Pattern p = Pattern.compile("name:(\\w*)");
			Matcher m;
	
			while(true){
				m = p.matcher(nameMessage);
				if(m.matches()){
					if(!clients.containsKey(m.group(1))){
						writeStream.println("client connected");
						System.out.println("Client " + m.group(1) + " joined");
						System.out.println("----------------------------------");
						return m.group(1);
					}else{
						System.out.println("This name already exists! Try Again!!");
						writeStream.println("name exists");
						System.out.println("Enter your name");
						nameMessage = readStream.readLine();
						System.out.println("Got A Message");
					}
				}else{
					System.out.println("Format of the name entered is not correct, Enter name in - (name:example123) following format");
					writeStream.println("error in name format");
					nameMessage = readStream.readLine();
					System.out.println("Got A Message");
				}
			}
		}catch(IOException e){ 
			System.out.println(e);
		}
		return null;
	}

	public Map<String, Socket> getClients(){
		return this.clients;
	}

	public static void main(String[] args)throws IOException{
		new ChatServer();
	}
}