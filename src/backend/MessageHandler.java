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
        public static XMLObject prepareLoginMessage(String email, String password){
            ArrayList<String> data = new ArrayList<>();
            data.add("<data-packet>");
            data.add("	<message-type>" + CommunicationHelperConstants.LOGIN +"</message-type>");
            data.add("	<email>" + email + "</email>");
            data.add("	<password>" + password + "</password>");
            data.add("</data-packet>");
            
            return new XMLObject(data);
//            return CommunicationHelperConstants.LOGIN + "=" + email + ":" + password;
        }
        public static XMLObject prepareSignUpMessage(String email, String password){
            ArrayList<String> data = new ArrayList<>();
            data.add("<data-packet>");
            data.add("	<message-type>" + CommunicationHelperConstants.SIGNUP +"</message-type>");
            data.add("	<email>" + email + "</email>");
            data.add("	<password>" + password + "</password>");
            data.add("</data-packet>");
            
            return new XMLObject(data);
//            return CommunicationHelperConstants.SIGNUP + "=" + email + ":" + password;
        }
        public static XMLObject prepareExitMessage(){
            ArrayList<String> data = new ArrayList<>();
            data.add("<data-packet>");
            data.add("	<message-type>" + CommunicationHelperConstants.EXIT +"</message-type>");
            data.add("	<exit>exit</exit>");
            data.add("</data-packet>");
            
            return new XMLObject(data);
//            return CommunicationHelperConstants.EXIT + "=" + "exit";
        }
        public static XMLObject prepareUserSendMessage(String message, String receiver, String sender){
            ArrayList<String> data = new ArrayList<>();
            data.add("<data-packet>");
            data.add("	<message-type>" + CommunicationHelperConstants.MESSAGE +"</message-type>");
            data.add("	<sender>" + sender + "</sender>");
            data.add("	<receiver>" + receiver + "</receiver>");
            data.add("	<message>" + message + "</message>");
            data.add("</data-packet>");
            
            return new XMLObject(data);
//            return CommunicationHelperConstants.MESSAGE + "=" + sender + ":" + receiver + ":" + message;
        }
        public static String prepareUserStatusMessage(String username, boolean status){
            return CommunicationHelperConstants.USERSTATUS + "=" + username + ":" + status;
        }
        public static XMLObject prepareUserReceiveMessage(String message, String sender){
            ArrayList<String> data = new ArrayList<>();
            data.add("<data-packet>");
            data.add("	<message-type>" + CommunicationHelperConstants.MESSAGE +"</message-type>");
            data.add("	<sender>" + sender + "</sender>");
            data.add("	<message>" + message + "</message>");
            data.add("</data-packet>");
            
            return new XMLObject(data);
//            return CommunicationHelperConstants.MESSAGE + "=" + sender + ":" + message;
        }
        public static int parseMessageType(String xmlData){
            System.out.println(xmlData);
            String[] data = convertXMLStringToArray(xmlData);
            for(String s : data){
                Matcher matcher = Pattern.compile("<(.*?)>(.*?)</(.*?)>").matcher(s);
                if (matcher.find()) {
                    if(matcher.group(1).equals(matcher.group(3)) && matcher.group(1).equals("message-type") && matcher.group(3).equals("message-type")){
//                        System.out.println(getAttributeValue(s, matcher.group(1)));
                        int type = Integer.parseInt(getAttributeValue(s, matcher.group(1)));
                        return type;
                    }else{
                        // Throw exception
                    }
                }
            }
//            int index = message.indexOf("=");
//            int type = Integer.parseInt(message.substring(0, index));
            
            return -1;
        }
        public static User parseUserCredentials(String xmlData){
//            int index = message.indexOf("=");
//            String str = message.substring(index+1, message.length());
//            String[] user = str.split(":", 2);
            String[] data = convertXMLStringToArray(xmlData);
            String email = "";
            String password = "";
            for(String s : data){
                Matcher matcher = Pattern.compile("<(.*?)>(.*?)</(.*?)>").matcher(s);
                if (matcher.find()) {
                    if(matcher.group(1).equals(matcher.group(3))){
                        if(matcher.group(1).equals("email")){
                            email = matcher.group(2);
                        }else if(matcher.group(1).equals("password")){
                            password = matcher.group(2);
                        }
                    }else{
                        // Throw exception
                    }
                }
            }
            return new User(email, password);           
        }
        public static String[] parseUserReceiveMessage(String xmlData){
//            int index = message.indexOf("=");
//            String str = message.substring(index+1, message.length());
//            String[] arr = str.split(":", 2);
//            return arr;
            String[] data = convertXMLStringToArray(xmlData);
            ArrayList<String> info = new ArrayList<>();
            for(String s : data){
                Matcher matcher = Pattern.compile("<(.*?)>(.*?)</(.*?)>").matcher(s);
                if (matcher.find()) {
                    if(matcher.group(1).equals(matcher.group(3))){
                        if(matcher.group(1).equals("sender")){
                            info.add(matcher.group(2));
                        }else if(matcher.group(1).equals("message")){
                            info.add(matcher.group(2));
                        }
                    }else{
                        // Throw exception
                    }
                }
            }
            String[] temp = new String[info.size()];
            info.toArray(temp);
            
            return temp;
        }
        
        public static String[] parseUserSendMessage(String xmlData){
//            int index = message.indexOf("=");
//            String str = message.substring(index+1, message.length());
//            String[] arr = str.split(":", 3);
//            return arr;
            String[] data = convertXMLStringToArray(xmlData);
            ArrayList<String> info = new ArrayList<>();
            for(String s : data){
                Matcher matcher = Pattern.compile("<(.*?)>(.*?)</(.*?)>").matcher(s);
                if (matcher.find()) {
                    if(matcher.group(1).equals(matcher.group(3))){
                        switch (matcher.group(1)) {
                            case "sender":
                                info.add(matcher.group(2));
                                break;
                            case "receiver":
                                info.add(matcher.group(2));
                                break;
                            case "message":
                                info.add(matcher.group(2));
                                break;
                            default:
                                break;
                        }
                    }else{
                        // Throw exception
                    }
                }
            }
            String[] temp = new String[info.size()];
            info.toArray(temp);
            
            return temp;
        }
        public static String[] convertXMLStringToArray(String xmlData){
            String str1 = xmlData.replaceFirst("(<.*?>)", "");
            String str2 = str1.substring(0, str1.lastIndexOf("</"));
            String str = str2.replaceAll("(</.*?>)", "$1\n");
            String arr[] = str.split("\n");
            
            return arr;
        }
        public static String getAttributeValue(String input, String attr){
            return input.replaceAll("[\\s]*</*" + attr + ">[\\s]*", "");
	}
        
        
        public static boolean parseLoginStatus(String xmlData){
//            int index = message.indexOf("=");
//            String str = message.substring(index+1, message.length());
//            String[] statusArr = str.split(":", 2);
//            boolean loginStatus = Boolean.parseBoolean(statusArr[0]);
//            
//            return loginStatus;
            String[] data = convertXMLStringToArray(xmlData);
            ArrayList<String> info = new ArrayList<>();
            for(String s : data){
                Matcher matcher = Pattern.compile("<(.*?)>(.*?)</(.*?)>").matcher(s);
                if (matcher.find()) {
                    if(matcher.group(1).equals(matcher.group(3))){
                        if(matcher.group(1).equals("result-state")){
                            info.add(matcher.group(2));
                        }else if(matcher.group(1).equals("result-message")){
                            info.add(matcher.group(2));
                        }
                    }else{
                        // Throw exception
                    }
                }
            }
            String[] temp = new String[info.size()];
            info.toArray(temp);
            boolean loginStatus = Boolean.parseBoolean(temp[0]);
            
            return loginStatus;
        }
        public static String parseLoginMessage(String xmlData){
//            int index = message.indexOf("=");
//            String str = message.substring(index+1, message.length());
//            String[] statusArr = str.split(":", 2);
//            
//            return statusArr[1];
            String[] data = convertXMLStringToArray(xmlData);
            ArrayList<String> info = new ArrayList<>();
            for(String s : data){
                Matcher matcher = Pattern.compile("<(.*?)>(.*?)</(.*?)>").matcher(s);
                if (matcher.find()) {
                    if(matcher.group(1).equals(matcher.group(3))){
                        if(matcher.group(1).equals("result-state")){
                            info.add(matcher.group(2));
                        }else if(matcher.group(1).equals("result-message")){
                            info.add(matcher.group(2));
                        }
                    }else{
                        // Throw exception
                    }
                }
            }
            String[] temp = new String[info.size()];
            info.toArray(temp);
            
            return temp[1];
        }
        
        public static HashMap<String, Boolean> parseUsers(String xmlData){
//            int index = usersString.indexOf("=");
//            String str = usersString.substring(index+1, usersString.length());
//            String[] users = str.split(", ");
////            List<String> arr = new ArrayList<>();
////            arr.addAll(Arrays.asList(users));
//            HashMap<String, Boolean> usersMap = new HashMap<>();
//            for(String user : users){
//                String[] arr = user.split(":");
//                usersMap.put(arr[0], Boolean.valueOf(arr[1]));
//            }
//                
////            }
//            
//            return usersMap;
            String[] data = convertXMLStringToArray(xmlData);
            HashMap<String, Boolean> usersMap = new HashMap<>();
            for(String s : data){
                Matcher matcher = Pattern.compile("<(.*?)>(.*?)</(.*?)>").matcher(s);
                if (matcher.find()) {
                    if(matcher.group(1).equals(matcher.group(3))){
                        if(matcher.group(1).equals("user")){
                            // info.add(matcher.group(2));
                            String[] arr = matcher.group(2).split(":");
                            usersMap.put(arr[0], Boolean.valueOf(arr[1]));
                        }
                    }else{
                        // Throw exception
                    }
                }
            }
            return usersMap;
        }
}