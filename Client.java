import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.Socket;

/**
Name: Viet Nguyen
Class: Java II
Assignment: Client side
*/

public class Client {

    private ObjectOutputStream output;
    private ObjectInputStream input;
    private String serverIP;
    private int port;
    private Socket client;

    private String name       = "NguyenViet";
    private int[]  numbers    = {7, 13, 42};

    public Client(String serverIP, int port) {
        this.serverIP = serverIP;
        this.port     = port;
    }

    public void runClient() {
        try {
            connectToServer();
            getStreams();
            processConnection();
        } catch (EOFException eofException) {
            System.out.println("\nClient terminated connection");
        } catch (IOException ioException) {
            ioException.printStackTrace();
        } finally {
            closeConnection();
        }
    }

    private void connectToServer() throws IOException {
        System.out.println("Attempting connection");
        client = new Socket(InetAddress.getByName(serverIP), port);
        System.out.println("Connected to: " + client.getInetAddress().getHostName());
    }

    private void getStreams() throws IOException {
        output = new ObjectOutputStream(client.getOutputStream());
        output.flush();
        input  = new ObjectInputStream(client.getInputStream());
        System.out.println("Got I/O streams");
    }

    private void processConnection() throws IOException {
        System.out.println("Sending to server: \"" + name + "\"");
        sendData(name);

        System.out.print("Sending to server: \"numbers\" where numbers was created from\nint[] numbers = {");
        for (int i = 0; i < numbers.length; i++) {
            System.out.print(numbers[i]);
            if (i < numbers.length - 1) System.out.print(",");
        }
        System.out.println("};");
        sendData(numbers);

        System.out.println("Waiting on message from server...");

        try {
            while (true) {
                Object message = input.readObject();

                if (message instanceof Integer) {
                    System.out.println("Secret number from Server: " + message);
                } else if (message instanceof String) {
                    String msg = (String) message;
                    if (msg.equals("TERMINATE")) {
                        System.out.println("Received 'TERMINATE' from Server");
                        break;
                    } else if (msg.startsWith("ERROR")) {
                        System.out.println("Server error: " + msg);
                        break;
                    } else {
                        System.out.println("Message from server: " + msg);
                    }
                }
            }
        } catch (ClassNotFoundException e) {
            System.out.println("Unknown object type received from server.");
        }
    }

    private void sendData(Object message) {
        try {
            output.writeObject(message);
            output.flush();
        } catch (IOException ioException) {
            System.out.println("\nError writing object");
        }
    }

    private void closeConnection() {
        System.out.println("Closing connection");
        try {
            if (output != null) output.close();
            if (input  != null) input.close();
            if (client != null) client.close();
        } catch (IOException ioException) {
            ioException.printStackTrace();
        }
    }
}
