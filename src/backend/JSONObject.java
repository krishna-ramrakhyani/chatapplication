package backend;

public class JSONObject{
	String nameStr;
	String msgStr;
	public JSONObject(String nameStr, String msgStr){
		this.nameStr = nameStr;
		this.msgStr = msgStr;
	}

	@Override
	public String toString(){
		return "{" + nameStr + ", " + msgStr + "}";
	}
}