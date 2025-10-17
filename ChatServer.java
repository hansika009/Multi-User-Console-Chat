import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashSet;
import java.util.Scanner;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChatServer {

    // A set of all the print writers for all the clients, used for broadcasting.
    private static Set<PrintWriter> clientWriters = new HashSet<>();

    public static void main(String[] args) {
        System.out.println("The chat server is running on port 59001...");
        // A thread pool to efficiently handle multiple client connections.
        ExecutorService pool = Executors.newFixedThreadPool(500);
        try (ServerSocket listener = new ServerSocket(59001)) {
            while (true) {
                // Wait for a client to connect, then submit a new task to the pool.
                pool.execute(new ClientHandler(listener.accept()));
            }
        } catch (IOException e) {
            System.out.println("Error in server: " + e.getMessage());
        }
    }

    /**
     * A handler for a single client connection.
     */
    private static class ClientHandler implements Runnable {
        private final Socket socket;
        private PrintWriter out;
        private Scanner in;
        private String username;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                in = new Scanner(socket.getInputStream());
                out = new PrintWriter(socket.getOutputStream(), true);

                // Keep requesting a username until a valid one has been submitted.
                while (true) {
                    out.println("SUBMIT_USERNAME");
                    username = in.nextLine();
                    if (username == null || username.isBlank()) {
                        continue;
                    }
                    // For simplicity, we don't check for duplicate usernames.
                    break;
                }
                
                // Announce that a new user has joined.
                System.out.println(username + " has joined.");
                broadcastMessage("MESSAGE " + username + " has joined the chat.");
                
                // Add the client's writer to the set for broadcasting.
                clientWriters.add(out);
                
                // Accept messages from this client and broadcast them.
                while (true) {
                    String input = in.nextLine();
                    if (input.toLowerCase().startsWith("/quit")) {
                        return; // Ends the loop and this thread.
                    }
                    broadcastMessage("MESSAGE " + username + ": " + input);
                }
            } catch (Exception e) {
                System.out.println("Error handling client " + username + ": " + e.getMessage());
            } finally {
                // This client is going down! Remove its writer and close the socket.
                if (out != null) {
                    clientWriters.remove(out);
                }
                if (username != null) {
                    System.out.println(username + " has left.");
                    broadcastMessage("MESSAGE " + username + " has left the chat.");
                }
                try {
                    socket.close();
                } catch (IOException e) {
                    // Ignore the exception
                }
            }
        }
    }
    
    /**
     * Sends a message to every connected client.
     */
    private static void broadcastMessage(String message) {
        for (PrintWriter writer : clientWriters) {
            writer.println(message);
        }
    }
}