public class ClientTest {

    public static void main(String[] args) {
        Client myClient = new Client("127.0.0.1", 55555);
        myClient.runClient();
    }
}
