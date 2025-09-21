import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class EmployeeManager {
    private static final String CSV_FILE = "employees.csv";
    private static final String BACKUP_FILE = "backup_employees.csv";
    private static final String HEADER = "employeeId,name,hourlyRate,hoursWorked";

    private final List<Employee> employees = new ArrayList<>();

    public EmployeeManager() {
        recoverOrCreate();
        loadEmployees();
        if (!IntegrityChecker.verifyHash(CSV_FILE)) {
            System.out.println("[EmployeeManager] WARNING: employees.csv integrity check failed!");
            AuditLogger.log("SYSTEM", "INTEGRITY_FAILED");
        } else {
            AuditLogger.log("SYSTEM", "INTEGRITY_OK");
        }
    }

    private void recoverOrCreate() {
        Path p = Paths.get(CSV_FILE);
        Path backup = Paths.get(BACKUP_FILE);
        try {
            if (!Files.exists(p)) {
                if (Files.exists(backup)) {
                    Files.copy(backup, p, StandardCopyOption.REPLACE_EXISTING);
                    System.out.println("[EmployeeManager] Recovered employees.csv from backup.");
                    AuditLogger.log("SYSTEM", "RECOVERED_FROM_BACKUP");
                } else {
                    Files.write(p, Collections.singletonList(HEADER));
                    System.out.println("[EmployeeManager] Created new employees.csv");
                    AuditLogger.log("SYSTEM", "CREATED_NEW_EMPLOYEES_CSV");
                }
            }
        } catch (IOException e) {
            System.err.println("[EmployeeManager] Error during recover/create: " + e.getMessage());
        }
    }

    private void loadEmployees() {
        employees.clear();
        Path p = Paths.get(CSV_FILE);
        if (!Files.exists(p)) return;
        try (BufferedReader br = Files.newBufferedReader(p)) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                if (first) { first = false; continue; }
                if (line.trim().isEmpty()) continue;
                Employee e = Employee.fromCsv(line);
                if (e != null) employees.add(e);
                else AuditLogger.log("SYSTEM", "SKIPPED_INVALID_CSV_LINE");
            }
        } catch (IOException e) {
            System.err.println("[EmployeeManager] Error loading employees: " + e.getMessage());
        }
    }

    /* -------------------- Utility: check duplicate ID -------------------- */
    private boolean employeeIdExists(String id) {
        return employees.stream()
                .anyMatch(e -> e.getEmployeeId().equalsIgnoreCase(id));
    }

    /* -------------------- Programmatic add (used by sessions) -------------------- */
    public void addEmployee(Employee emp, String username) {
        if (employeeIdExists(emp.getEmployeeId())) {
            System.out.println("Error: Employee ID already exists. Cannot add duplicate.");
            AuditLogger.log(username, "FAILED_ADD_DUPLICATE_ID=" + emp.getEmployeeId());
            return;
        }
        employees.add(emp);
        saveAndBackup();
        AuditLogger.log(username, "ADD_EMPLOYEE ID=" + emp.getEmployeeId());
    }

    /* -------------------- Console interactive add -------------------- */
    public void addEmployee(Scanner scanner, String username) {
        try {
            System.out.print("Employee ID: ");
            String id = scanner.nextLine().trim();
            if (id.isEmpty()) { System.out.println("ID cannot be empty."); return; }
            if (employeeIdExists(id)) {
                System.out.println("Error: Employee ID already exists. Operation cancelled.");
                AuditLogger.log(username, "FAILED_ADD_DUPLICATE_ID=" + id);
                return;
            }

            System.out.print("Name: ");
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) { System.out.println("Name cannot be empty."); return; }

            System.out.print("Hourly Rate: ");
            double rate = Double.parseDouble(scanner.nextLine().trim());
            if (rate < 0) { System.out.println("Rate must be >=0"); return; }

            System.out.print("Hours Worked: ");
            double hours = Double.parseDouble(scanner.nextLine().trim());
            if (hours < 0) { System.out.println("Hours must be >=0"); return; }

            Employee e = new Employee(id, name, rate, hours);
            addEmployee(e, username);
            System.out.println("Employee added and saved.");
        } catch (NumberFormatException ex) {
            System.out.println("Invalid number format. Operation cancelled.");
        } catch (Exception ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    /* -------------------- Socket interactive add -------------------- */
    public void addEmployee(BufferedReader in, PrintWriter out, String username) {
        try {
            out.print("Employee ID: ");
            out.flush();
            String id = in.readLine();
            if (id == null || id.trim().isEmpty()) {
                out.println("ID cannot be empty.");
                return;
            }
            if (employeeIdExists(id)) {
                out.println("Error: Employee ID already exists. Operation cancelled.");
                AuditLogger.log(username, "FAILED_ADD_DUPLICATE_ID=" + id);
                return;
            }

            out.print("Name: ");
            out.flush();
            String name = in.readLine();
            out.print("Hourly Rate: ");
            out.flush();
            double rate = Double.parseDouble(in.readLine());
            out.print("Hours Worked: ");
            out.flush();
            double hours = Double.parseDouble(in.readLine());

            Employee e = new Employee(id, name, rate, hours);
            addEmployee(e, username);
            out.println("Employee added and saved.");
        } catch (NumberFormatException ex) {
            out.println("Invalid number format. Operation cancelled.");
        } catch (IOException ex) {
            out.println("I/O error: " + ex.getMessage());
        } catch (Exception ex) {
            out.println("Error: " + ex.getMessage());
        }
    }

    /* -------------------- Console view -------------------- */
    public void viewEmployees() {
        System.out.println("\n--- Employee List ---");
        if (employees.isEmpty()) {
            System.out.println("(No employees found)");
            return;
        }
        System.out.printf("%-10s %-20s %-8s %-6s%n", "ID", "Name", "Rate", "Hours");
        for (Employee e : employees) {
            System.out.printf("%-10s %-20s %8.2f %6.2f%n",
                    e.getEmployeeId(), e.getName(), e.getHourlyRate(), e.getHoursWorked());
        }
        AuditLogger.log("SYSTEM", "VIEW_EMPLOYEES_CONSOLE");
    }

    /* -------------------- Socket view -------------------- */
    public void getEmployees(PrintWriter out) {
        out.println("\n--- Employee List ---");
        if (employees.isEmpty()) {
            out.println("(No employees found)");
            out.flush();
            return;
        }
        out.printf("%-10s %-20s %-8s %-6s%n", "ID", "Name", "Rate", "Hours");
        for (Employee e : employees) {
            out.printf("%-10s %-20s %8.2f %6.2f%n",
                    e.getEmployeeId(), e.getName(), e.getHourlyRate(), e.getHoursWorked());
        }
        out.flush();
        AuditLogger.log("SYSTEM", "VIEW_EMPLOYEES_SOCKET");
    }

    /* -------------------- Console payroll -------------------- */
    public void calculatePayroll() {
        if (employees.isEmpty()) {
            System.out.println("No employees to process payroll for.");
            return;
        }
        System.out.println("\n--- Weekly Payroll Report ---");
        for (Employee emp : employees) {
            double gross = emp.getGrossPay();
            double sss = PayrollUtils.calculateSssDeduction(gross);
            double ph = PayrollUtils.calculatePhilhealthDeduction(gross);
            double pag = PayrollUtils.calculatePagibigDeduction(gross);
            double taxable = gross - sss - ph - pag;
            double tax = PayrollUtils.calculateWithholdingTax(taxable);
            double totalDed = sss + ph + pag + tax;
            double net = gross - totalDed;

            System.out.printf("\nEmployee: %s (ID: %s)%n", emp.getName(), emp.getEmployeeId());
            System.out.printf("Gross Pay: PHP %.2f%n", gross);
            System.out.println("--- Deductions ---");
            System.out.printf("SSS: PHP %.2f%n", sss);
            System.out.printf("PhilHealth: PHP %.2f%n", ph);
            System.out.printf("Pag-IBIG: PHP %.2f%n", pag);
            System.out.printf("Withholding Tax: PHP %.2f%n", tax);
            System.out.printf("Total Deductions: PHP %.2f%n", totalDed);
            System.out.printf("Net Pay: PHP %.2f%n", net);
        }
        AuditLogger.log("SYSTEM", "CALCULATE_PAYROLL_CONSOLE");
    }

    /* -------------------- Socket payroll -------------------- */
    public void calculatePayroll(PrintWriter out) {
        if (employees.isEmpty()) {
            out.println("No employees to process payroll for.");
            out.flush();
            return;
        }
        out.println("\n--- Weekly Payroll Report ---");
        for (Employee emp : employees) {
            double gross = emp.getGrossPay();
            double sss = PayrollUtils.calculateSssDeduction(gross);
            double ph = PayrollUtils.calculatePhilhealthDeduction(gross);
            double pag = PayrollUtils.calculatePagibigDeduction(gross);
            double taxable = gross - sss - ph - pag;
            double tax = PayrollUtils.calculateWithholdingTax(taxable);
            double totalDed = sss + ph + pag + tax;
            double net = gross - totalDed;

            out.printf("\nEmployee: %s (ID: %s)%n", emp.getName(), emp.getEmployeeId());
            out.printf("Gross Pay: PHP %.2f%n", gross);
            out.println("--- Deductions ---");
            out.printf("SSS: PHP %.2f%n", sss);
            out.printf("PhilHealth: PHP %.2f%n", ph);
            out.printf("Pag-IBIG: PHP %.2f%n", pag);
            out.printf("Withholding Tax: PHP %.2f%n", tax);
            out.printf("Total Deductions: PHP %.2f%n", totalDed);
            out.printf("Net Pay: PHP %.2f%n", net);
        }
        out.flush();
        AuditLogger.log("SYSTEM", "CALCULATE_PAYROLL_SOCKET");
    }

    /* -------------------- Save & backup -------------------- */
    private void saveAndBackup() {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(CSV_FILE))) {
            writer.write(HEADER);
            writer.newLine();
            for (Employee e : employees) {
                writer.write(e.toCsvString());
                writer.newLine();
            }
            AuditLogger.log("SYSTEM", "SAVED_EMPLOYEES");
        } catch (IOException e) {
            System.err.println("[EmployeeManager] Error saving employees: " + e.getMessage());
        }

        IntegrityChecker.generateHash(CSV_FILE);

        try {
            Files.copy(Paths.get(CSV_FILE), Paths.get(BACKUP_FILE), StandardCopyOption.REPLACE_EXISTING);
            AuditLogger.log("SYSTEM", "BACKUP_CREATED");
        } catch (IOException e) {
            System.err.println("[EmployeeManager] Backup failed: " + e.getMessage());
        }
    }
}
