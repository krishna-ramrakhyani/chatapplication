/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package backend;

import Helpers.CommunicationHelperConstants;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author Krishna
 */
public class OnlineStatusChecker extends Thread{
    Map<String, Socket> clients;
    Map<String, Boolean> users;
    private boolean currentUserStatus = false;
    String email;
    public OnlineStatusChecker(ChatServer refObj, Map<String, Socket> clients, Map<String, Boolean> users){
        this.clients = clients;
        this.users = users;
    }
    private String broadcastUsers()throws IOException{
        String usersString = null;
        for (String user : users.keySet()) {
            if (user.equals(email)) {
                continue;
            }
            if(usersString == null){
                usersString = user + ":" + users.get(user);
            }else{
                usersString += ", " + user + ":" + users.get(user);
            }
        }
        return CommunicationHelperConstants.USERLIST + "=" + (usersString);
    }
    public void run(){
        while(currentUserStatus){
            try{
                Thread.sleep(10000);
                System.out.println("hii");
                for(String client : clients.keySet()){
                    Socket userSocket = clients.get(client);
                    String broadcastString = broadcastUsers();
                    new PrintWriter(userSocket.getOutputStream(), true).println(broadcastString);
                }
            }catch(InterruptedException | IOException e ){
                System.out.println(e);
            }
        }
    }
    public void startChecking(String email, Socket broadcastSocket){
        currentUserStatus = true;
        this.clients.put(email, broadcastSocket);
        this.email = email;
        this.start();
    }
    public void stopChecking(){
        currentUserStatus = false;
    }
}
