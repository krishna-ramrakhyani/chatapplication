package backend;

import gui.LoginPage;
import Helpers.CommunicationHelperConstants;
import gui.UsersFrame;
import java.io.*;
import java.net.Socket;

public class ChatClient{
	private Socket s, statusSocket;
	private PrintWriter serverWrite;
	private BufferedReader serverRead;
	private BufferedReader br;
        LoginPage login;
        UsersFrame c;
        ClientStatusReceiver statusObj;
	public ChatClient()throws IOException{
            login = new LoginPage(this);
            s = new Socket("127.0.0.1", 8765);
            statusSocket = new Socket("127.0.0.1", 8766);
            initialize();
            new ClientReceive(s, serverRead, this).start();
	}
	
	public void initialize()throws IOException{
            serverWrite = new PrintWriter(s.getOutputStream(), true);
            serverRead = new BufferedReader(new InputStreamReader(s.getInputStream()));
            br = new BufferedReader(new InputStreamReader(System.in));
	}
        
        public void login(String email, String password){
           send(prepareLoginMessage(email, password));
        }
        public void signUp(String email, String password){
            send(prepareSignUpMessage(email, password));
        }
        public void onLoginSuccessful(boolean loginStatus, String email){
            login.dispose();
            c = new UsersFrame(this, email);
            statusObj = new ClientStatusReceiver(c, statusSocket);
            statusObj.startReading();
        }
        public void onSignUpSuccessful(boolean signUpStatus, String email){
            login.dispose();
            c = new UsersFrame(this, email);
        }
        public void send(String message){
            serverWrite.println(message);
        }
        public void exit()throws IOException{
            send(MessageHandler.prepareExitMessage());
        }
          
        public String prepareLoginMessage(String email, String password){
            return CommunicationHelperConstants.LOGIN + "=" + email + ":" + password;
        }
        public String prepareSignUpMessage(String email, String password){
            return CommunicationHelperConstants.SIGNUP + "=" + email + ":" + password;
        }
        public static void main(String args[]){
            try{
                ChatClient clientObj = new ChatClient();
            }catch(IOException e){
                System.out.println(e);
            }
        }
}