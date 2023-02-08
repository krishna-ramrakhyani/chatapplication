/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package events;

import gui.ChatPanel;
import gui.ContactPanel;
import gui.UsersFrame;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;

/**
 *
 * @author Krishna
 */
public class ContactMouseListener extends MouseAdapter{
    String email;
    UsersFrame refObj;
    public ContactMouseListener(String email, UsersFrame refObj){
        this.email = email;
        this.refObj = refObj;
    }
    
    @Override
    public void mouseClicked(MouseEvent e){
        ContactPanel user = (ContactPanel)e.getSource();
        ChatPanel c = refObj.chatWindows.get(user.username);
        if(c != null){
            System.out.println("inside first if" + c.isVisible());
//            if(!c.isVisible()){
                System.out.println("inside second if");
                makeChildComponentsDisable();
                c.setBounds(0, 0, 942, 717);
                refObj.getChatPanel().add(c);
                c.setVisible(true);
                refObj.getChatPanel().validate();
//            }
        }
//        }else{
//            ChatPanel newUser = new ChatPanel(email, refObj);
//            refObj.chatWindows.put(email, newUser);
//            makeChildComponentsDisable();
//            newUser.setBounds(0, 0, 942, 717);
//            refObj.getChatPanel().add(newUser);
//            newUser.setVisible(true);
//            refObj.getChatPanel().validate();
//        }
    }
    
    public void makeChildComponentsDisable(){
        for(String user : refObj.chatWindows.keySet()){
            ChatPanel temp = refObj.chatWindows.get(user);
            temp.setVisible(false);
        }
    }
}
