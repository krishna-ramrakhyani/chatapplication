package backend;

import Helpers.CommunicationHelperConstants;
import gui.ContactPanel;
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
        public static String prepareUserStatusMessage(String username, boolean status){
            return CommunicationHelperConstants.USERSTATUS + "=" + username + ":" + status;
        }
        public static boolean parseUserStatus(String message){
            int index = message.indexOf("=");
            String str = message.substring(index+1, message.length());
            String[] statusArr = str.split(":", 2);
            boolean userStatus = Boolean.parseBoolean(statusArr[1]);
            
            return userStatus;
        }
        public static String parseUserStatusMessage(String message){
            int index = message.indexOf("=");
            String str = message.substring(index+1, message.length());
            String[] statusArr = str.split(":", 2);
            
            return statusArr[0];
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
        public static HashMap<String, Boolean> parseUsers(String usersString){
            int index = usersString.indexOf("=");
            String str = usersString.substring(index+1, usersString.length());
            String[] users = str.split(", ");
//            List<String> arr = new ArrayList<>();
//            arr.addAll(Arrays.asList(users));
            HashMap<String, Boolean> usersMap = new HashMap<>();
            for(String user : users){
                String[] arr = user.split(":");
                usersMap.put(arr[0], Boolean.valueOf(arr[1]));
            }
                
//            }
            
            return usersMap;
        }
	// It will convert string into json string
	public static JSONObject stringify(String receiverName, String msg){
		String str1 = "\"name\": " + "\"" + receiverName + "\"";
		String str2 = "\"message\": " + "\"" + msg + "\"";
		return new JSONObject(str1, str2); 
	}
}