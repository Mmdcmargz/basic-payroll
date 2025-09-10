import java.io.*;
import java.nio.file.*;
import java.util.*;

public class EmployeeManager {
    private static final String EMPLOYEE_FILE = "employees.csv";

    public EmployeeManager() {
        ensureEmployeeFile();
    }

    // Ensure employees.csv exists with a header row
    private void ensureEmployeeFile() {
        Path path = Paths.get(EMPLOYEE_FILE);
        if (!Files.exists(path)) {
            try {
                Files.write(path, Collections.singletonList("id,name,rate,hoursWorked"));
                System.out.println("[EmployeeManager] Created employees.csv");
                AuditLogger.log("SYSTEM", "EMPLOYEE_FILE_CREATED");
            } catch (IOException e) {
                System.err.println("[EmployeeManager] Error creating employees.csv: " + e.getMessage());
            }
        }
    }

    // Add new employee via console input
    public void addEmployee(Scanner scanner) {
        try {
            System.out.print("Enter Employee ID: ");
            String id = scanner.nextLine();
            System.out.print("Enter Employee Name: ");
            String name = scanner.nextLine();
            System.out.print("Enter Hourly Rate: ");
            double rate = Double.parseDouble(scanner.nextLine());
            System.out.print("Enter Hours Worked: ");
            double hours = Double.parseDouble(scanner.nextLine());

            String line = String.join(",", id, name, String.valueOf(rate), String.valueOf(hours));
            Files.write(Paths.get(EMPLOYEE_FILE), Collections.singletonList(line), StandardOpenOption.APPEND);

            System.out.println("[EmployeeManager] Employee added successfully.");
            AuditLogger.log("ADMIN", "EMPLOYEE_ADDED " + id);
        } catch (Exception e) {
            System.err.println("[EmployeeManager] Error adding employee: " + e.getMessage());
        }
    }

    // View all employees
    public void getEmployees() {
        try {
            List<String> lines = Files.readAllLines(Paths.get(EMPLOYEE_FILE));
            if (lines.size() <= 1) { // only header present
                System.out.println("No employees found.");
                return;
            }

            System.out.println("\n--- Employee List ---");
            for (int i = 1; i < lines.size(); i++) { // skip header
                String[] parts = lines.get(i).split(",");
                if (parts.length >= 4) {
                    System.out.printf("ID: %s | Name: %s | Rate: %s | Hours Worked: %s%n",
                            parts[0], parts[1], parts[2], parts[3]);
                }
            }
        } catch (IOException e) {
            System.err.println("[EmployeeManager] Error reading employees: " + e.getMessage());
        }
    }

    // Calculate weekly payroll for all employees
    public void calculatePayroll() {
        try {
            List<String> lines = Files.readAllLines(Paths.get(EMPLOYEE_FILE));
            if (lines.size() <= 1) {
                System.out.println("No employees to calculate payroll for.");
                return;
            }

            System.out.println("\n--- Weekly Payroll ---");
            for (int i = 1; i < lines.size(); i++) {
                String[] parts = lines.get(i).split(",");
                if (parts.length >= 4) {
                    String id = parts[0];
                    String name = parts[1];
                    double rate = Double.parseDouble(parts[2]);
                    double hours = Double.parseDouble(parts[3]);
                    double pay = rate * hours;
                    System.out.printf("ID: %s | Name: %s | Pay: %.2f%n", id, name, pay);
                }
            }
        } catch (IOException e) {
            System.err.println("[EmployeeManager] Error calculating payroll: " + e.getMessage());
        }
    }
}
