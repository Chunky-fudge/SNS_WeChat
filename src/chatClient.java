import java.io.*;
import java.net.*;


public class chatClient {
public static void main(String[] args) throws IOException {



	String hostName= "localhost";
	int portNumber = 43221;
	
	try ( Socket chatSocket = new Socket(hostName, portNumber);
			PrintWriter out =
					new PrintWriter(chatSocket.getOutputStream(), true);
			BufferedReader in = new BufferedReader(
					new InputStreamReader(chatSocket.getInputStream()));
			BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in));
			){

		//reads messages
		Thread readerThread = new Thread(() -> {
		    try {
		        String serverMessage;
		        while ((serverMessage = in.readLine()) != null) {
		            System.out.println(serverMessage);
		        }
		    } catch (IOException e) {
		        System.out.println("Disconnected from server.");
		    }
		});
		readerThread.start();

String userInput;

while ((userInput = stdIn.readLine()) !=null) {
	out.println(userInput);
}
	}catch (UnknownHostException e) {
		System.err.println("Unsure of host" + hostName);
		System.exit(1);
		
	}catch(IOException e) {
		System.err.println("Couldn't get I/O for connection to" + hostName);
		System.exit(1);
	}
		
		
	}
}
	

