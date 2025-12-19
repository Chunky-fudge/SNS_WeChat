import java.io.*;
import java.net.*;
import javax.net.ssl.*;


public class chatClient {
	
	//debug turned off for testing
	 public static final boolean DEBUG = false;
	 
	 public static final int portNumber = 43221;
	 public static final String hostName = "localhost";
	 
	 public static final String TRUSTSTORE_LOCATION ="resources\\Security\\ChatKeyStores\\ClientKeyStore.jks";
	 public static final String TRUSTSTORE_PASSWORD = "LaurenMariam";
	 
	 
	 public static void main(String[] args) throws IOException {

	 //Java uses this trust store to verify the server’s certificate during the SSL handshake
	 System.setProperty("javax.net.ssl.trustStore", TRUSTSTORE_LOCATION);
	 System.setProperty("javax.net.ssl.trustStorePassword", TRUSTSTORE_PASSWORD);

	 //enables SSL/TLS debugging when DEBUG = True. 
	 //This is what causes the red text you may notice when running.
	 //The second param determines how much it outputs
	 // setting it to "all" selects everything, but you can instead choose to be more specific
	 //handshake, ssl, keymanager,trustmanager,record, are all valid options.
	 
	 if (DEBUG)System.setProperty("javax.net.debug", "ssl");
	 
	 SSLSocketFactory f = (SSLSocketFactory) SSLSocketFactory.getDefault();
	 
	 try (SSLSocket chatSocket = (SSLSocket) f.createSocket(hostName, portNumber);
		     PrintWriter out = new PrintWriter(chatSocket.getOutputStream(), true);
		     BufferedReader in = new BufferedReader(new InputStreamReader(chatSocket.getInputStream()));
		     BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in))) {

		    chatSocket.startHandshake();
	
		    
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
		    while ((userInput = stdIn.readLine()) != null) {
		        out.println(userInput);
		    }

		} catch (UnknownHostException e) {
		    System.err.println("Unsure of host " + hostName);
		} catch (IOException e) {
		    System.err.println("Couldn't get I/O for connection to " + hostName);
		}
	 }
}

	

