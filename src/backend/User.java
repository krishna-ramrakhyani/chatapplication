/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package backend;

/**
 *
 * @author Krishna
 */
public class User {
    String email;
    String password;
    public User(String email, String password){
        this.email = email;
        this.password = password;
    }
    
    @Override
    public String toString(){
        return "[" + this.email + ", " + this.password + "]";
    }
}
