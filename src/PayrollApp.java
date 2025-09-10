import java.util.Scanner;

public class PayrollApp {
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("--- Payroll System ---");

        // Step 1: Initialize UserManager to ensure users.csv exists
        UserManager userManager = new UserManager();

        // Step 2: Login
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        UserManager.User user = UserManager.authenticate(username, password);
        if (user == null) {
            System.out.println("Authentication failed! Exiting.");
            return;
        }

        System.out.println("Authentication successful. Welcome, " + user.username + "!");
        System.out.println("Role: " + user.role);

        // Step 3: Show role-based menu
        if (user.role.equalsIgnoreCase("ADMIN")) {
            showAdminMenu();
        } else if (user.role.equalsIgnoreCase("EMPLOYEE")) {
            showEmployeeMenu();
        } else {
            System.out.println("Unknown role. Exiting.");
        }
    }

    private static void showAdminMenu() {
        EmployeeManager manager = new EmployeeManager();
        boolean running = true;

        while (running) {
            System.out.println("\n--- Main Menu (ADMIN) ---");
            System.out.println("1. Add New Employee");
            System.out.println("2. View All Employees");
            System.out.println("3. Calculate Weekly Payroll");
            System.out.println("4. Backup Employees");
            System.out.println("5. Exit");
            System.out.print("Choose option: ");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    manager.addEmployee(scanner);
                    break;
                case "2":
                    manager.getEmployees();
                    break;
                case "3":
                    manager.calculatePayroll();
                    break;
                case "4":
                    BackupManager.backupEmployees();
                    break;
                case "5":
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option!");
            }
        }
    }

    private static void showEmployeeMenu() {
        EmployeeManager manager = new EmployeeManager();
        boolean running = true;

        while (running) {
            System.out.println("\n--- Main Menu (EMPLOYEE) ---");
            System.out.println("1. View All Employees");
            System.out.println("2. Exit");
            System.out.print("Choose option: ");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    manager.getEmployees();
                    break;
                case "2":
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option!");
            }
        }
    }
}
