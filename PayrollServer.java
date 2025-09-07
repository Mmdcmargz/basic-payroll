import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * A network-enabled Payroll System for employees in the Philippines.
 * Listens on a TCP port so remote clients (e.g., Kali Linux in GNS3) can connect.
 */
public class PayrollServer {

    // --- Networking ---
    private static final int PORT = 5000;

    // --- File and Path Constants ---
    private static final String CSV_FILE_PATH = "employees.csv";
    private static final String CSV_HEADER = "employeeId,name,hourlyRate,hoursWorked";

    // --- Hardcoded Authentication Credentials ---
    private static final String USERNAME = "admin";
    private static final String PASSWORD = "password123";

    // --- Main Data Store ---
    private static List<Employee> employees = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("Payroll Server listening on port " + PORT);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connected: " + clientSocket.getInetAddress());

                // Handle one client at a time
                handleClient(clientSocket);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void handleClient(Socket socket) {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            out.println("--- Payroll System (TCP) ---");

            if (authenticate(in, out)) {
                out.println("Authentication successful. Welcome, admin!");
                loadEmployeesFromCsv();
                mainMenu(in, out);
            } else {
                out.println("Authentication failed. Closing connection.");
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static boolean authenticate(BufferedReader in, PrintWriter out) throws IOException {
        out.print("Enter username: ");
        out.flush();
        String username = in.readLine();

        out.print("Enter password: ");
        out.flush();
        String password = in.readLine();

        return USERNAME.equals(username) && PASSWORD.equals(password);
    }

    private static void mainMenu(BufferedReader in, PrintWriter out) throws IOException {
        boolean running = true;
        while (running) {
            out.println("\n--- Main Menu ---");
            out.println("1. Add New Employee");
            out.println("2. View All Employees");
            out.println("3. Calculate Weekly Payroll");
            out.println("4. Exit");
            out.print("Choose an option: ");
            out.flush();

            String choice = in.readLine();
            switch (choice) {
                case "1":
                    addEmployee(in, out);
                    break;
                case "2":
                    viewAllEmployees(out);
                    break;
                case "3":
                    calculateWeeklyPayroll(out);
                    break;
                case "4":
                    out.println("Saving employee data and exiting...");
                    saveEmployeesToCsv();
                    running = false;
                    break;
                default:
                    out.println("Invalid option. Please try again.");
            }
        }
    }

    private static void addEmployee(BufferedReader in, PrintWriter out) throws IOException {
        out.println("\n--- Add New Employee ---");
        out.print("Enter Employee ID: ");
        out.flush();
        String employeeId = in.readLine();

        out.print("Enter Employee Name: ");
        out.flush();
        String name = in.readLine();

        out.print("Enter Hourly Rate (PHP): ");
        out.flush();
        double hourlyRate = Double.parseDouble(in.readLine());

        out.print("Enter Hours Worked this week: ");
        out.flush();
        double hoursWorked = Double.parseDouble(in.readLine());

        employees.add(new Employee(employeeId, name, hourlyRate, hoursWorked));
        out.println("Employee added successfully!");
        saveEmployeesToCsv();
    }

    private static void viewAllEmployees(PrintWriter out) {
        out.println("\n--- All Employees ---");
        if (employees.isEmpty()) {
            out.println("No employees found.");
        } else {
            out.printf("%-15s%-25s%-15s%-15s\n", "ID", "Name", "Rate", "Hours");
            for (Employee emp : employees) {
                out.printf("%-15s%-25s%-15.2f%-15.2f\n",
                        emp.getEmployeeId(), emp.getName(), emp.getHourlyRate(), emp.getHoursWorked());
            }
        }
    }

    private static void calculateWeeklyPayroll(PrintWriter out) {
        out.println("\n--- Weekly Payroll Report ---");
        if (employees.isEmpty()) {
            out.println("No employees to process payroll for.");
            return;
        }

        for (Employee emp : employees) {
            double grossPay = emp.getGrossPay();
            double sssDeduction = calculateSssDeduction(grossPay);
            double philhealthDeduction = calculatePhilhealthDeduction(grossPay);
            double pagibigDeduction = calculatePagibigDeduction(grossPay);
            double taxableIncome = grossPay - sssDeduction - philhealthDeduction - pagibigDeduction;
            double withholdingTax = calculateWithholdingTax(taxableIncome);
            double totalDeductions = sssDeduction + philhealthDeduction + pagibigDeduction + withholdingTax;
            double netPay = grossPay - totalDeductions;

            out.printf("\nEmployee: %s (ID: %s)\n", emp.getName(), emp.getEmployeeId());
            out.printf("Gross Pay: PHP %.2f\n", grossPay);
            out.println("--- Deductions ---");
            out.printf("SSS: PHP %.2f\n", sssDeduction);
            out.printf("PhilHealth: PHP %.2f\n", philhealthDeduction);
            out.printf("Pag-IBIG: PHP %.2f\n", pagibigDeduction);
            out.printf("Withholding Tax: PHP %.2f\n", withholdingTax);
            out.printf("Total Deductions: PHP %.2f\n", totalDeductions);
            out.printf("Net Pay: PHP %.2f\n", netPay);
        }
    }

    // --- Philippine Deductions (same as your code) ---
    private static double calculateSssDeduction(double grossPay) {
        double monthlySalaryCredit = Math.min(grossPay, 30000.0);
        return monthlySalaryCredit * 0.045;
    }

    private static double calculatePhilhealthDeduction(double grossPay) {
        double contributionBase = Math.min(grossPay, 100000.0);
        return contributionBase * 0.0225;
    }

    private static double calculatePagibigDeduction(double grossPay) {
        if (grossPay > 5000) {
            return Math.min(grossPay * 0.02, 100.0);
        }
        return grossPay * 0.01;
    }

    private static double calculateWithholdingTax(double taxableIncome) {
        if (taxableIncome <= 20833) {
            return 0;
        } else if (taxableIncome <= 33333) {
            return (taxableIncome - 20833) * 0.20;
        } else if (taxableIncome <= 66667) {
            return 2500 + (taxableIncome - 33333) * 0.25;
        } else if (taxableIncome <= 166667) {
            return 10833 + (taxableIncome - 66667) * 0.30;
        } else if (taxableIncome <= 666667) {
            return 40833 + (taxableIncome - 166667) * 0.32;
        } else {
            return 200833 + (taxableIncome - 666667) * 0.35;
        }
    }

    private static void saveEmployeesToCsv() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CSV_FILE_PATH))) {
            writer.write(CSV_HEADER);
            writer.newLine();
            for (Employee emp : employees) {
                writer.write(emp.toCsvString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving employee data: " + e.getMessage());
        }
    }

    private static void loadEmployeesFromCsv() {
        Path path = Paths.get(CSV_FILE_PATH);
        if (!Files.exists(path)) {
            try {
                Files.createFile(path);
                saveEmployeesToCsv();
            } catch (IOException e) {
                System.err.println("Failed to create file: " + e.getMessage());
            }
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(CSV_FILE_PATH))) {
            String line;
            boolean firstLine = true;
            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue;
                }
                String[] data = line.split(",");
                if (data.length == 4) {
                    String employeeId = data[0];
                    String name = data[1];
                    double hourlyRate = Double.parseDouble(data[2]);
                    double hoursWorked = Double.parseDouble(data[3]);
                    employees.add(new Employee(employeeId, name, hourlyRate, hoursWorked));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error loading employee data: " + e.getMessage());
        }
    }
}

// Employee class stays the same as in your original code
class Employee {
    private String employeeId;
    private String name;
    private double hourlyRate;
    private double hoursWorked;

    private static final int STANDARD_WORK_WEEK_HOURS = 40;
    private static final double OVERTIME_RATE = 1.5;

    public Employee(String employeeId, String name, double hourlyRate, double hoursWorked) {
        this.employeeId = employeeId;
        this.name = name;
        this.hourlyRate = hourlyRate;
        this.hoursWorked = hoursWorked;
    }

    public String getEmployeeId() { return employeeId; }
    public String getName() { return name; }
    public double getHourlyRate() { return hourlyRate; }
    public double getHoursWorked() { return hoursWorked; }

    public double getGrossPay() {
        if (hoursWorked > STANDARD_WORK_WEEK_HOURS) {
            double regularPay = STANDARD_WORK_WEEK_HOURS * hourlyRate;
            double overtimeHours = hoursWorked - STANDARD_WORK_WEEK_HOURS;
            double overtimePay = overtimeHours * hourlyRate * OVERTIME_RATE;
            return regularPay + overtimePay;
        } else {
            return hoursWorked * hourlyRate;
        }
    }

    public String toCsvString() {
        return String.format("%s,%s,%.2f,%.2f", employeeId, name, hourlyRate, hoursWorked);
    }
}
