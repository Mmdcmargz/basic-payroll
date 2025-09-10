import java.io.*;
import java.net.Socket;

public class PayrollSession implements Runnable {
    private Socket socket;

    public PayrollSession(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            out.println("--- Payroll System (remote) ---");

            // Initialize user manager to ensure users.csv exists
            new UserManager();

            out.print("Enter username: ");
            out.flush();
            String username = in.readLine();

            out.print("Enter password: ");
            out.flush();
            String password = in.readLine();

            UserManager.User user = UserManager.authenticate(username, password);
            if (user == null) {
                out.println("Authentication failed. Closing.");
                AuditLogger.log(username, "AUTH_FAIL_REMOTE");
                return;
            }

            out.println("Authentication successful. Welcome, " + user.username + "!");
            out.println("Role: " + user.role);
            AuditLogger.log(user.username, "AUTH_SUCCESS_REMOTE");

            if ("ADMIN".equalsIgnoreCase(user.role)) {
                showAdminMenu(in, out, user.username);
            } else {
                showEmployeeMenu(in, out, user.username);
            }

        } catch (IOException e) {
            System.err.println("[PayrollSession] I/O error: " + e.getMessage());
        } finally {
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    private void showAdminMenu(BufferedReader in, PrintWriter out, String username) throws IOException {
        EmployeeManager manager = new EmployeeManager();
        boolean running = true;
        while (running) {
            out.println("\n--- Main Menu (ADMIN) ---");
            out.println("1. Add New Employee");
            out.println("2. View All Employees");
            out.println("3. Calculate Weekly Payroll");
            out.println("4. Backup Employees");
            out.println("5. Exit");
            out.print("Choose option: ");
            out.flush();

            String choice = in.readLine();
            if (choice == null) break;
            switch (choice.trim()) {
                case "1":
                    // Use socket interactive add
                    manager.addEmployee(in, out, username);
                    break;
                case "2":
                    manager.getEmployees(out);
                    break;
                case "3":
                    manager.calculatePayroll(out);
                    break;
                case "4":
                    BackupManager.backupEmployees();
                    out.println("Backup completed.");
                    break;
                case "5":
                    out.println("Goodbye.");
                    AuditLogger.log(username, "LOGOUT_REMOTE");
                    running = false;
                    break;
                default:
                    out.println("Invalid option!");
            }
        }
    }

    private void showEmployeeMenu(BufferedReader in, PrintWriter out, String username) throws IOException {
        EmployeeManager manager = new EmployeeManager();
        boolean running = true;
        while (running) {
            out.println("\n--- Main Menu (EMPLOYEE) ---");
            out.println("1. View All Employees");
            out.println("2. Calculate Weekly Payroll (view)");
            out.println("3. Exit");
            out.print("Choose option: ");
            out.flush();

            String choice = in.readLine();
            if (choice == null) break;
            switch (choice.trim()) {
                case "1":
                    manager.getEmployees(out);
                    break;
                case "2":
                    manager.calculatePayroll(out);
                    break;
                case "3":
                    out.println("Goodbye.");
                    AuditLogger.log(username, "LOGOUT_REMOTE");
                    running = false;
                    break;
                default:
                    out.println("Invalid option!");
            }
        }
    }
}
