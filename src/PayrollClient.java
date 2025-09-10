import java.io.*;
import java.net.*;
import java.util.Scanner;

public class PayrollClient {
    private static final String SERVER_HOST = "127.0.0.1"; // change to host IP
    private static final int SERVER_PORT = 5000;

    public static void main(String[] args) {
        try (
            Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            Scanner scanner = new Scanner(System.in)
        ) {
            System.out.println("[Client] Connected to Payroll Server at " + SERVER_HOST + ":" + SERVER_PORT);

            Thread readerThread = new Thread(() -> {
                try {
                    String response;
                    while ((response = in.readLine()) != null) {
                        System.out.println(response);
                    }
                } catch (IOException e) {
                    System.out.println("[Client] Disconnected from server.");
                }
            });
            readerThread.start();

            // Send input from console to server
            while (true) {
                String input = scanner.nextLine();
                out.println(input);
            }
        } catch (IOException e) {
            System.err.println("[Client] Error: " + e.getMessage());
        }
    }
}
