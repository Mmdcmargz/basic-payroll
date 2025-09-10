import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class PayrollServer {
    private static final int PORT = 8080;

    public static void main(String[] args) {
        System.out.println("[PayrollServer] Listening on port " + PORT + "...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("[PayrollServer] Client connected: " + clientSocket.getInetAddress());

                // Spawn a new thread for each client
                PayrollSession session = new PayrollSession(clientSocket);
                new Thread(session).start();
            }
        } catch (IOException e) {
            System.err.println("[PayrollServer] Error: " + e.getMessage());
        }
    }
}
