import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ChatClient {

    private final String serverAddress;
    private final int serverPort;
    private PrintWriter out;
    private Scanner in;

    public ChatClient(String serverAddress, int serverPort) {
        this.serverAddress = serverAddress;
        this.serverPort = serverPort;
    }

    public void start() throws IOException {
        // Connect to the server.
        Socket socket = new Socket(serverAddress, serverPort);
        in = new Scanner(socket.getInputStream());
        out = new PrintWriter(socket.getOutputStream(), true);

        // A separate thread to listen for messages from the server.
        Thread serverListener = new Thread(() -> {
            try {
                while (in.hasNextLine()) {
                    String line = in.nextLine();
                    if (line.startsWith("SUBMIT_USERNAME")) {
                        System.out.print("Enter your username: ");
                        // Username is read and sent in the main thread.
                    } else if (line.startsWith("MESSAGE")) {
                        // Print messages from the server to the console.
                        System.out.println(line.substring(8));
                    }
                }
            } catch (Exception e) {
                System.out.println("Lost connection to the server.");
            }
        });
        serverListener.start();

        // Main thread reads user input from the console and sends it to the server.
        try (Scanner consoleScanner = new Scanner(System.in)) {
            while (consoleScanner.hasNextLine()) {
                out.println(consoleScanner.nextLine());
            }
        }
    }

    public static void main(String[] args) {
        // You can change "localhost" to the server's IP address to connect remotely.
        ChatClient client = new ChatClient("localhost", 59001);
        try {
            System.out.println("Connecting to chat server. Type '/quit' to exit.");
            client.start();
        } catch (IOException e) {
            System.out.println("Error connecting to the server: " + e.getMessage());
        }
    }
}

