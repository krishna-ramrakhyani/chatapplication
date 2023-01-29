package backend;

import Helpers.CommunicationHelperConstants;
import java.util.regex.*;
import java.util.*;
public class MessageHandler{
	// It decodes the json string
	public static List<String> parse(String jsonString){
		Pattern p =  Pattern.compile("\\{\"name\":\\s\"(.*)\",\\s\"message\":\\s\"(.*)\"\\}");
		Matcher m = p.matcher(jsonString);
		List<String> arr = new ArrayList<>();
		if(m.matches()){
			arr.add(m.group(1));
			arr.add(m.group(2));
		}

		return arr;
	}
        
        public static int parseMessageType(String message){
            int index = message.indexOf("=");
            int type = Integer.parseInt(message.substring(0, index));
            
            return type;
        }
        
        public static String prepareExitMessage(){
            return CommunicationHelperConstants.EXIT + "=" + "exit";
        }
        public static boolean parseLoginStatus(String message){
            int index = message.indexOf("=");
            String str = message.substring(index+1, message.length());
            String[] statusArr = str.split(":", 2);
            boolean loginStatus = Boolean.parseBoolean(statusArr[0]);
            
            return loginStatus;
        }
        public static String parseLoginMessage(String message){
            int index = message.indexOf("=");
            String str = message.substring(index+1, message.length());
            String[] statusArr = str.split(":", 2);
            
            return statusArr[1];
        }
        public static User parseUserCredentials(String message){
            int index = message.indexOf("=");
            String str = message.substring(index+1, message.length());
            String[] user = str.split(":", 2);
            
            return new User(user[0], user[1]);           
        }
	// It will convert string into json string
	public static JSONObject stringify(String receiverName, String msg){
		String str1 = "\"name\": " + "\"" + receiverName + "\"";
		String str2 = "\"message\": " + "\"" + msg + "\"";
		return new JSONObject(str1, str2); 
	}
}