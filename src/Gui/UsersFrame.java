/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package gui;

import backend.ChatClient;
import backend.MessageHandler;
import events.ContactMouseListener;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JPanel;
import javax.swing.plaf.basic.BasicScrollBarUI;
import net.coobird.thumbnailator.Thumbnails;

/**
 *
 * @author Krishna
 */
public class UsersFrame extends javax.swing.JFrame {
    ChatClient clientObj;
    String email;
    HashMap<String, ContactPanel> contacts;
    public Map<String, ChatPanel> chatWindows;
    HashMap<String, Boolean> usersList;
    int mouseX;
    int mouseY;
    int sendMessageX = 590;
    int reciveMessageX = 10;
    int messageY = 10;
    int j = 0;
    /**
     * Creates new form ChatFrame
     */
    public UsersFrame(ChatClient clientObj, String email) {
        this.clientObj = clientObj;
        this.email = email;
        initComponents();
        this.setLocation(Toolkit.getDefaultToolkit().getScreenSize().width/2 - this.getWidth()/2,
                        Toolkit.getDefaultToolkit().getScreenSize().height/2 - this.getHeight()/2);
        lblEmail.setText(email);
        chatWindows = new HashMap<>();
        BufferedImage thumbnail;
        try {
            thumbnail = Thumbnails.of("C:\\Users\\Krishna\\Desktop\\2022\\AdvanceJava\\networking\\ChatApplication\\src\\resources\\meetme32.png").size(50, 50).asBufferedImage();
            this.setIconImage(thumbnail);
        } catch (IOException ex) {
            Logger.getLogger(UsersFrame.class.getName()).log(Level.SEVERE, null, ex);
        }
        jspUsers.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(242, 127, 100);
            }
        });
        setVisible(true);
    }
    public void sendMessage(String message, String username){
        contacts.get(username).setCurrentMessage(message);
        System.out.println(MessageHandler.prepareUserSendMessage(message, username, email));
        clientObj.send(MessageHandler.prepareUserSendMessage(message, username, email));
    }
    public void receiveMessage(String message, String sender){
        System.out.println("hi from receive " + email);
        System.out.println(chatWindows);
        contacts.get(sender).setCurrentMessage(message);
        ChatPanel myPanel = chatWindows.get(sender);
        MessagePanel messagePanel = myPanel.addMessage(message, false);
        myPanel.showMessage(messagePanel);
    }
    public void removeAllMessages(String sender){
        ChatPanel myPanel = chatWindows.get(sender);
        myPanel.removeMessages();
    }
    public void addUsers(HashMap<String, Boolean> users){
        this.usersList = users;
        System.out.println(users);
        makeListUI();
    }
    public void changeUserOnlineStatus(String username, boolean status){
          ContactPanel c = contacts.get(username);
          ChatPanel chat = chatWindows.get(username);
          if(c != null){
              c.changeOnlineStatus(status);
              chat.changeOnlineStatus(status);
          }else if(!username.equals(email)){
              if(status){
                  ContactPanel newUser = new ContactPanel(username);
                  newUser.setBounds(0, j, lblUserList.getWidth(), 88);
                  ChatPanel chatPanel = new ChatPanel(username, this);
                  chatWindows.put(username, chatPanel);
                  newUser.addMouseListener(new ContactMouseListener(username, this));
                  contacts.put(username, newUser);
                  newUser.changeOnlineStatus(status);
                  chatPanel.changeOnlineStatus(status);
                  lblUserList.add(newUser);
                  newUser.setVisible(true);
                  this.validate();
                  j+=88;
              }
              
          }
          
    }
    public void makeListUI(){     
        contacts = new HashMap<>();
        System.out.println(usersList);
        for(String user : usersList.keySet()){
            System.out.println(user);
            if(usersList.size() >= 8){
                System.out.println("Scrollbar");
                jspUsers.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
                lblUserList.setPreferredSize(new Dimension(lblUserList.getWidth(), lblUserList.getHeight()+30));
            }
            ContactPanel c = new ContactPanel(user);
            c.setBounds(0, j, lblUserList.getWidth(), 88);
            ChatPanel newUser = new ChatPanel(user, this);
            chatWindows.put(user, newUser);
            c.addMouseListener(new ContactMouseListener(user, this));
            contacts.put(user, c);
            boolean status = usersList.get(user);
            if(status){
                System.out.println(status + " " + user);
                c.changeOnlineStatus(status);
                newUser.changeOnlineStatus(status);
            }else{
                c.changeOnlineStatus(false);
                newUser.changeOnlineStatus(false);
            }
            
            lblUserList.add(c);
            c.setVisible(true);
            this.validate();
            j+=88;
        }
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jPanel1 = new javax.swing.JPanel();
        lblToClose = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        lblEmail = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jspUsers = new javax.swing.JScrollPane();
        lblUserList = new javax.swing.JPanel();
        jSeparator2 = new javax.swing.JSeparator();
        pnlChatFrame = new javax.swing.JPanel();
        jSeparator1 = new javax.swing.JSeparator();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(255, 255, 255));
        setMinimumSize(new java.awt.Dimension(1263, 763));
        setUndecorated(true);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setMaximumSize(new java.awt.Dimension(1263, 32767));
        jPanel1.setMinimumSize(new java.awt.Dimension(1263, 0));
        jPanel1.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            public void mouseDragged(java.awt.event.MouseEvent evt) {
                jPanel1MouseDragged(evt);
            }
        });
        jPanel1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                jPanel1MousePressed(evt);
            }
        });

        lblToClose.setBackground(new java.awt.Color(255, 51, 51));
        lblToClose.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        lblToClose.setForeground(new java.awt.Color(255, 255, 255));
        lblToClose.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblToClose.setText("X");
        lblToClose.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lblToClose.setOpaque(true);
        lblToClose.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lblToCloseMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(lblToClose, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(lblToClose, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jPanel3.setBackground(new java.awt.Color(241, 242, 246));

        lblEmail.setBackground(new java.awt.Color(204, 204, 204));
        lblEmail.setFont(new java.awt.Font("Tahoma", 0, 20)); // NOI18N
        lblEmail.setForeground(new java.awt.Color(51, 51, 51));
        lblEmail.setText("Username");

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/icons8-user-50.png"))); // NOI18N

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/logout.png"))); // NOI18N
        jLabel2.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jLabel2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel2MouseClicked(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblEmail)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel2)
                .addGap(17, 17, 17))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblEmail, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel2)
                .addGap(22, 22, 22))
        );

        jspUsers.setBorder(null);
        jspUsers.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        jspUsers.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);

        lblUserList.setBackground(new java.awt.Color(255, 255, 255));

        javax.swing.GroupLayout lblUserListLayout = new javax.swing.GroupLayout(lblUserList);
        lblUserList.setLayout(lblUserListLayout);
        lblUserListLayout.setHorizontalGroup(
            lblUserListLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 394, Short.MAX_VALUE)
        );
        lblUserListLayout.setVerticalGroup(
            lblUserListLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 711, Short.MAX_VALUE)
        );

        jspUsers.setViewportView(lblUserList);

        jSeparator2.setForeground(new java.awt.Color(102, 102, 102));
        jSeparator2.setMinimumSize(new java.awt.Dimension(50, 2));
        jSeparator2.setPreferredSize(new java.awt.Dimension(50, 2));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jSeparator2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jspUsers)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(1, 1, 1))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 4, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(2, 2, 2)
                .addComponent(jspUsers, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addGap(0, 0, 0))
        );

        pnlChatFrame.setBackground(new java.awt.Color(241, 242, 246));

        jSeparator1.setForeground(new java.awt.Color(102, 102, 102));
        jSeparator1.setOrientation(javax.swing.SwingConstants.VERTICAL);

        javax.swing.GroupLayout pnlChatFrameLayout = new javax.swing.GroupLayout(pnlChatFrame);
        pnlChatFrame.setLayout(pnlChatFrameLayout);
        pnlChatFrameLayout.setHorizontalGroup(
            pnlChatFrameLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlChatFrameLayout.createSequentialGroup()
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(939, Short.MAX_VALUE))
        );
        pnlChatFrameLayout.setVerticalGroup(
            pnlChatFrameLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlChatFrameLayout.createSequentialGroup()
                .addComponent(jSeparator1, javax.swing.GroupLayout.DEFAULT_SIZE, 711, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(pnlChatFrame, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlChatFrame, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
    public JPanel getChatPanel(){
        return pnlChatFrame;
    }
    private void lblToCloseMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblToCloseMouseClicked
        CustomDialog cObj = new CustomDialog(this, false){
            @Override
            public void actions(String btnClicked, Object src){
                if(btnClicked.equals("YES")){
                    try{
                        clientObj.exit();
                        System.exit(1);
                    }catch(IOException e){
                        System.out.println(e);
                    }
                }else if(btnClicked.equals("NO")){
                    this.dispose();
                }
            }
        };
        cObj.showDialog("Are you Sure you want to close", "confirm?", CustomDialog.YES_NO_OPTION, CustomDialog.CONFIRM_ICON);
    }//GEN-LAST:event_lblToCloseMouseClicked

    private void jPanel1MousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel1MousePressed
        this.mouseX = evt.getX();
        this.mouseY = evt.getY();
    }//GEN-LAST:event_jPanel1MousePressed

    private void jPanel1MouseDragged(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel1MouseDragged
        int x = evt.getXOnScreen();
        int y = evt.getYOnScreen();
        this.setLocation(x - mouseX, y - mouseY);
    }//GEN-LAST:event_jPanel1MouseDragged

    private void jLabel2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel2MouseClicked
        try{
            this.setVisible(false);
            clientObj.exit();
            ChatClient clientObj = new ChatClient();
        }catch(IOException e){
            System.out.println(e);
        }
    }//GEN-LAST:event_jLabel2MouseClicked

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(UsersFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(UsersFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(UsersFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(UsersFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
//                new ChatFrame().
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JScrollPane jspUsers;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblToClose;
    private javax.swing.JPanel lblUserList;
    private javax.swing.JPanel pnlChatFrame;
    // End of variables declaration//GEN-END:variables
}
