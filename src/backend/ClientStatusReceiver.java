/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package backend;

import gui.UsersFrame;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.util.HashMap;

/**
 *
 * @author Krishna
 */
public class ClientStatusReceiver extends Thread{
    UsersFrame refObj;
    boolean status = false;
    Socket statusSocket;
    private BufferedReader serverRead;
    public ClientStatusReceiver(UsersFrame refObj, Socket statusSocket){
        try{
            this.refObj = refObj;
            this.statusSocket = statusSocket;
            serverRead = new BufferedReader(new InputStreamReader(statusSocket.getInputStream()));
        }catch(IOException e){
            System.out.println(e);
        }  
    }
    public void run(){
        try{
            while(status){
                String str = serverRead.readLine();
                HashMap<String, Boolean> users = MessageHandler.parseUsers(str);
                for(String user : users.keySet()){
                    refObj.changeUserOnlineStatus(user, users.get(user));
                }
            }
            statusSocket.close();
        }catch(IOException e){
            System.out.println(e);
        }
        
    }
    public void startReading(){
        status = true;
        this.start();
    }
    public void stopReading(){
        status = false;
    }
}
