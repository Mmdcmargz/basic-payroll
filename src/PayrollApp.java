import java.util.Scanner;

public class PayrollApp {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        // create UserManager so users.csv exists
        new UserManager();
        EmployeeManager empManager = new EmployeeManager();

        System.out.println("--- Payroll System (Local Console) ---");
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        UserManager.User user = UserManager.authenticate(username, password);
        if (user == null) {
            System.out.println("Authentication failed. Exiting.");
            return;
        }

        System.out.println("Welcome, " + user.username + " (Role=" + user.role + ")");
        if ("ADMIN".equalsIgnoreCase(user.role)) {
            adminLoop(scanner, empManager, user.username);
        } else {
            employeeLoop(scanner, empManager, user.username);
        }

        System.out.println("Session ended.");
    }

    private static void adminLoop(Scanner scanner, EmployeeManager em, String username) {
        boolean running = true;
        while (running) {
            System.out.println("\n--- ADMIN MENU ---");
            System.out.println("1. Add New Employee");
            System.out.println("2. View All Employees");
            System.out.println("3. Calculate Weekly Payroll");
            System.out.println("4. Backup Employees");
            System.out.println("5. Exit");
            System.out.print("Choose: ");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    em.addEmployee(scanner, username);
                    break;
                case "2":
                    em.viewEmployees();
                    break;
                case "3":
                    em.calculatePayroll();
                    break;
                case "4":
                    BackupManager.backupEmployees();
                    break;
                case "5":
                    AuditLogger.log(username, "LOGOUT_CONSOLE");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void employeeLoop(Scanner scanner, EmployeeManager em, String username) {
        boolean running = true;
        while (running) {
            System.out.println("\n--- EMPLOYEE MENU ---");
            System.out.println("1. View All Employees");
            System.out.println("2. Calculate Weekly Payroll (view)");
            System.out.println("3. Exit");
            System.out.print("Choose: ");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    em.viewEmployees();
                    AuditLogger.log(username, "VIEW_EMPLOYEES_CONSOLE");
                    break;
                case "2":
                    em.calculatePayroll();
                    AuditLogger.log(username, "CALCULATE_PAYROLL_CONSOLE");
                    break;
                case "3":
                    AuditLogger.log(username, "LOGOUT_CONSOLE");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}
