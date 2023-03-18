package backend;

import java.util.ArrayList;

public class XMLObject{
	private ArrayList<String> packet;
	public XMLObject(ArrayList<String> packet){
		this.packet = packet;
	}
        
        public ArrayList<String> getPacket(){ return packet; }
        public void setPacket(ArrayList<String> packet){
            this.packet = packet;
        }
        
        @Override
        public String toString(){
            String data = "";
            for(String s : packet){
                if(!s.isEmpty()){
                    String s1 = s.replaceAll("\n", "");
                    data += s1.trim();
                }
            }
            return data;
        }
}