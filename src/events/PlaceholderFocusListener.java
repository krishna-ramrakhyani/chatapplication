/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package events;

import java.awt.Color;
import java.awt.TextField;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 *
 * @author Krishna
 */
public class PlaceholderFocusListener implements FocusListener{
    JTextArea textComponent;
    String userText = "";
    String placeholderText;
    public PlaceholderFocusListener(JTextArea textComponent, String placeholderText){
        this.textComponent = textComponent;
        this.placeholderText = placeholderText;
        textComponent.setText(placeholderText);
        textComponent.setForeground(Color.GRAY);
    }
    public void focusGained(FocusEvent fe){
        textComponent.setText(userText);
        textComponent.setForeground(Color.GRAY);
    }
    public void focusLost(FocusEvent fe){
        if(textComponent.getText().isEmpty()){
            textComponent.setForeground(Color.GRAY);
            textComponent.setText(placeholderText);
            userText = "";
        }
        else{
            userText = textComponent.getText();
        }
    }
}
