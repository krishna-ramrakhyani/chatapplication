package backend;

import Gui.LoginPage;
import Helpers.CommunicationHelperConstants;
import gui.UsersFrame;
import java.io.*;
import java.net.Socket;

public class ChatClient{
	private Socket s;
	private PrintWriter serverWrite;
	private BufferedReader serverRead;
	private BufferedReader br;
        LoginPage login;
        UsersFrame c;
	public ChatClient()throws IOException{
            login = new LoginPage(this);
            s = new Socket("127.0.0.1", 8765);
            initialize();
//            giveName();
//            new ClientSend(s, serverWrite).start();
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
            System.out.println("hii");
            c = new UsersFrame(this, email);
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
        
	public void giveName()throws IOException{
		while(true){
                    serverWrite.println(br.readLine());
                    String str = serverRead.readLine();
                    if(str.equalsIgnoreCase("client connected")){
                            break;
                    }
		}
		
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