import java.io.*;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicLong;

public class PayrollSession implements Runnable {
    private static final long TIMEOUT_MS = 2 * 60 * 1000; // 2 minutes

    private Socket socket;
    private volatile boolean active = true;
    private AtomicLong lastActivity = new AtomicLong(System.currentTimeMillis());

    public PayrollSession(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            // Start timeout watcher thread
            Thread timeoutWatcher = new Thread(() -> {
                while (active) {
                    if (System.currentTimeMillis() - lastActivity.get() > TIMEOUT_MS) {
                        try {
                            out.println("Session timed out due to inactivity.");
                            AuditLogger.log("SYSTEM", "SESSION_TIMEOUT");
                            socket.close();
                        } catch (IOException ignored) {}
                        active = false;
                        break;
                    }
                    try {
                        Thread.sleep(5000); // check every 5s
                    } catch (InterruptedException ignored) {}
                }
            });
            timeoutWatcher.setDaemon(true);
            timeoutWatcher.start();

            out.println("--- Payroll System (remote) ---");

            // Initialize user manager to ensure users.csv exists
            new UserManager();

            out.print("Enter username: ");
            out.flush();
            String username = in.readLine();
            updateActivity();

            out.print("Enter password: ");
            out.flush();
            String password = in.readLine();
            updateActivity();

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
            active = false;
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    private void showAdminMenu(BufferedReader in, PrintWriter out, String username) throws IOException {
        EmployeeManager manager = new EmployeeManager();
        boolean running = true;
        while (running && active) {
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
            updateActivity();

            switch (choice.trim()) {
                case "1":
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
        while (running && active) {
            out.println("\n--- Main Menu (EMPLOYEE) ---");
            out.println("1. View All Employees");
            out.println("2. Calculate Weekly Payroll (view)");
            out.println("3. Exit");
            out.print("Choose option: ");
            out.flush();

            String choice = in.readLine();
            if (choice == null) break;
            updateActivity();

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

    private void updateActivity() {
        lastActivity.set(System.currentTimeMillis());
    }
}
