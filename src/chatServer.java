import java.io.*;
import java.net.*;
import java.util.*;
import javax.net.ServerSocketFactory;
import javax.net.ssl.*;


public class chatServer {
	//turned off debug to avoid flooding in console
	//enables debug info to see handshake / encryption details
	public static final boolean DEBUG = false;
	
	//keystore location stored here
	public static final String KEYSTORE_LOCATION = "resources\\Security\\ChatKeyStores\\ServerKeyStore.jks";
	public static final String KEYSTORE_PASSWORD = "LaurenMariam";

	//clients stored here
	private static Set<PrintWriter> clientOutputs = Collections.synchronizedSet(new HashSet<>());
	
	//usernames and passwords for authentication
	private static Map<String, String> users = new HashMap<>();
	static {
		users.put("Lauren", "lauren04");
		users.put("Mariam", "mariam25");
		users.put("Bob", "bobby2025");
		users.put("Sam", "pass25");
	}
	
	public static void main(String[] args) throws IOException {
	
		int portNumber = 43221;
		
		//Set system properties
		System.setProperty("javax.net.ssl.keyStore", KEYSTORE_LOCATION);
		System.setProperty("javax.net.ssl.keyStorePassword", KEYSTORE_PASSWORD);
		
		//enables SSL/TLS debugging when DEBUG = True. 
		//This is what causes the red text you may notice when running.
		//The second param determines how much it outputs
		// setting it to "all" selects everything, but you can instead choose to be more specific
		//handshake, ssl, keymanager,trustmanager,record, are all valid options.
		 
		if (DEBUG)System.setProperty("javax.net.debug", "ssl");
		
		
		try{
			//Create SSL socket using our port number
			ServerSocketFactory ssf = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();
			SSLServerSocket serverSocket = (SSLServerSocket) ssf.createServerSocket(portNumber);
			
			//Restricts the server to use only TLSv1.2 and v1.3 protocols
			serverSocket.setEnabledProtocols(new String[]{"TLSv1.3", "TLSv1.2"});
			
			while (true) {
				Socket clientSocket = serverSocket.accept();
				
				PrintWriter out =
						new PrintWriter(clientSocket.getOutputStream(), true);
				
				//new client
				
				
				//new thread for new client
				new Thread(new HandleClient(clientSocket, out)).start();
			}
			
		} catch (IOException e) {
			System.out.println("Exception caught when trying to listen on port "
	                + portNumber);
	            System.out.println(e.getMessage());
		}
}


	

public static void broadcast(String message, PrintWriter exclude) {  //clients get broadcasted a message
	synchronized (clientOutputs) {
		for (PrintWriter writer : clientOutputs) {
			if (writer !=exclude) {
				writer.println(message);
			}
		}
	}
}


static class HandleClient implements Runnable {  //clients handled separately

	private Socket socket;
	private PrintWriter out;
	
	public HandleClient(Socket socket, PrintWriter out) {
		this.socket = socket;
		this.out = out;
	}
	
	
	//Level one originally allowed users to type their name
	//replaced with level 3-authenticated usernames and passwords
	@Override

	// TODO Auto-generated method stub
	public void run() {
		 String name = ""; 
	    try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

	        // Level 3 username and password
	        out.println("Username:");
	        String Username = in.readLine();
	        out.println("Password:");
	        String password = in.readLine();
	        
	        if (!users.containsKey(Username) || ! users.get(Username).equals(password)) {
	        	out.println("Incorrect username or password");
	        	socket.close();
	        	return;
	        }
	        
	        //authentication passed
	        name = Username;
	        clientOutputs.add(out);

	        // Level 1-join group chat
	        chatServer.broadcast(name + " joined the group", null);

	        // Read messages from this client and broadcast to others
	        String inputLine;
	        while ((inputLine = in.readLine()) != null) {
	            chatServer.broadcast("[" + name + "]: " + inputLine, out); // exclude sender if you want
	        }

	    } catch (IOException e) {
	        // user leaves group
	    } finally {
	    	if(!name.equals("")) {
	    		chatServer.broadcast(name + " left the group", null);

	        chatServer.clientOutputs.remove(out);
	        try { socket.close(); } catch (IOException e) {}
	    }
	    }
	}
}
}
		
	
		
