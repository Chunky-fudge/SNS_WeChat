import java.io.*;
import java.net.*;
import java.util.*;
import javax.net.ServerSocketFactory;
import javax.net.ssl.*;


public class chatServer {
	
	//enables debug info to see handshake / encryption details
	public static final boolean DEBUG = true;
	
	//keystore location stored here
	public static final String KEYSTORE_LOCATION = "resources\\Security\\ChatKeyStores\\ServerKeyStore.jks";
	public static final String KEYSTORE_PASSWORD = "LaurenMariam";

	//clients stored here
	private static Set<PrintWriter> clientOutputs = Collections.synchronizedSet(new HashSet<>());
	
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
				clientOutputs.add(out);
				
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
	
	@Override

	// TODO Auto-generated method stub
	public void run() {
		 String name = ""; 
	    try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

	        // Ask for name
	        out.println("Type your Name:");
	        name = in.readLine();

	        // Broadcast join message to everyone
	        chatServer.broadcast(name + " joined the group", null);

	        // Read messages from this client and broadcast to others
	        String inputLine;
	        while ((inputLine = in.readLine()) != null) {
	            chatServer.broadcast("[" + name + "]: " + inputLine, out); // exclude sender if you want
	        }

	    } catch (IOException e) {
	        // user leaves group
	    } finally {
	        chatServer.broadcast("User left the group", null); // include all
	        chatServer.clientOutputs.remove(out);
	        try { socket.close(); } catch (IOException e) {}
	    }
	}
		
		
			}
		}
		
