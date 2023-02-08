/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package events;

import gui.ChatPanel;
import gui.Message;
import gui.MessagePanel;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import javax.swing.BoxLayout;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 *
 * @author Krishna
 */
public class SendButtonMouseListener extends MouseAdapter{
    JTextArea txtUserMsg;
    ChatPanel refObj;
    
    public SendButtonMouseListener(JTextArea txtUserMsg, ChatPanel refObj){
        this.txtUserMsg = txtUserMsg;
        this.refObj = refObj;
        
    }
    @Override
    public void mouseClicked(MouseEvent e){
        if(!txtUserMsg.getText().isEmpty()){
            String str = escapeNewline(txtUserMsg.getText());
            MessagePanel message = refObj.addMessage(str, true);
            refObj.showMessage(message);
            refObj.sendMessage(str);
        }
    }
    public String escapeNewline(String message){
        String str = message.replaceAll("\n", "<br>");
        return "<html>" + str + "</html>";
                
    }
}
