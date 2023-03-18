package backend;

import java.io.*;
import java.net.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.*;
import java.util.regex.*;
import sql.DBConnect;

public class ChatServer{
        private Connection conn;
	private ServerSocket s;
        private ServerSocket messageServer;
	private Map<String, Socket> clients;
        private Map<String, Boolean> users;
        public Map<String, Socket> broadCastSockets;
	public ChatServer(){
            try{
//                MessageHandler.parseXML(MessageHandler.prepareXML());
                initialize();
                createDatabase();
                loadUsers();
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
            messageServer = new ServerSocket(8766);
            conn = DBConnect.getConnection();
            clients = new HashMap<String, Socket>();
            broadCastSockets = new HashMap<String, Socket>();
            users = new HashMap<String, Boolean>();
	}
        
        public void loadUsers(){
            try{
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM users");
                while(rs.next()){
                    users.put(rs.getString("email"), false);
                }
            }catch(SQLException e){
                System.out.println(e);
            }
        }
	public void acceptClients()throws IOException{
            while(true){
                Socket clientSocket = s.accept();
                Socket userSocket = messageServer.accept();
                new ServerReceive(clientSocket, userSocket, this).start();		
            }
	}
        
	public Map<String, Socket> getClients(){
		return this.clients;
	}
        public Map<String, Socket> getBroadcastSockets(){
            return this.broadCastSockets;
        }
        public Map<String, Boolean> getUsers(){
		return this.users;
	}
        
	public static void main(String[] args)throws IOException{
		new ChatServer();
	}
}