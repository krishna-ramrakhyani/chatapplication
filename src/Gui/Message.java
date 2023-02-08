/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gui;

/**
 *
 * @author Krishna
 */
public class Message {
    String message;
    boolean isSender;
    public Message(String message, boolean isSender){
        this.message = message;
        this.isSender = isSender;
    }
    
    public String getMessage(){ return this.message; }
    public boolean isSender() { return this.isSender; }
   
}
