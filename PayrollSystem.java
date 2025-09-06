import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * A console-based Payroll System for employees in the Philippines.
 * This system automates the calculation of weekly salaries, including SSS, PhilHealth, and Pag-IBIG deductions,
 * as well as a simplified withholding tax. Employee records are stored in a CSV file.
 */
public class PayrollSystem {

    // --- File and Path Constants ---
    private static final String CSV_FILE_PATH = "employees.csv";
    private static final String CSV_HEADER = "employeeId,name,hourlyRate,hoursWorked";

    // --- Hardcoded Authentication Credentials ---
    private static final String USERNAME = "admin";
    private static final String PASSWORD = "password123";

    // --- Main Data Store ---
    private static List<Employee> employees = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);

    // --- Main Application Entry Point ---
    public static void main(String[] args) {
        System.out.println("--- Console Payroll System ---");

        if (authenticate()) {
            System.out.println("Authentication successful. Welcome, admin!");
            loadEmployeesFromCsv();
            mainMenu();
        } else {
            System.out.println("Authentication failed. Exiting application.");
        }
    }

    /**
     * Handles the basic username and password authentication.
     * @return true if authentication is successful, false otherwise.
     */
    private static boolean authenticate() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        return USERNAME.equals(username) && PASSWORD.equals(password);
    }

    /**
     * Displays the main menu and handles user input.
     */
    private static void mainMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1. Add New Employee");
            System.out.println("2. View All Employees");
            System.out.println("3. Calculate Weekly Payroll");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    addEmployee();
                    break;
                case "2":
                    viewAllEmployees();
                    break;
                case "3":
                    calculateWeeklyPayroll();
                    break;
                case "4":
                    System.out.println("Saving employee data and exiting...");
                    saveEmployeesToCsv();
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    /**
     * Prompts the user to add a new employee and saves the record.
     */
    private static void addEmployee() {
        System.out.println("\n--- Add New Employee ---");
        System.out.print("Enter Employee ID: ");
        String employeeId = scanner.nextLine();
        System.out.print("Enter Employee Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Hourly Rate (PHP): ");
        double hourlyRate = Double.parseDouble(scanner.nextLine());
        System.out.print("Enter Hours Worked this week: ");
        double hoursWorked = Double.parseDouble(scanner.nextLine());

        employees.add(new Employee(employeeId, name, hourlyRate, hoursWorked));
        System.out.println("Employee added successfully!");
        saveEmployeesToCsv();
    }

    /**
     * Displays a list of all current employees.
     */
    private static void viewAllEmployees() {
        System.out.println("\n--- All Employees ---");
        if (employees.isEmpty()) {
            System.out.println("No employees found.");
        } else {
            System.out.printf("%-15s%-25s%-15s%-15s\n", "ID", "Name", "Rate", "Hours");
            for (Employee emp : employees) {
                System.out.printf("%-15s%-25s%-15.2f%-15.2f\n",
                        emp.getEmployeeId(), emp.getName(), emp.getHourlyRate(), emp.getHoursWorked());
            }
        }
    }

    /**
     * Calculates and displays the weekly payroll for all employees.
     */
    private static void calculateWeeklyPayroll() {
        System.out.println("\n--- Weekly Payroll Report ---");
        if (employees.isEmpty()) {
            System.out.println("No employees to process payroll for.");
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

            System.out.printf("\nEmployee: %s (ID: %s)\n", emp.getName(), emp.getEmployeeId());
            System.out.printf("Gross Pay: PHP %.2f\n", grossPay);
            System.out.println("--- Deductions ---");
            System.out.printf("SSS: PHP %.2f\n", sssDeduction);
            System.out.printf("PhilHealth: PHP %.2f\n", philhealthDeduction);
            System.out.printf("Pag-IBIG: PHP %.2f\n", pagibigDeduction);
            System.out.printf("Withholding Tax: PHP %.2f\n", withholdingTax);
            System.out.printf("Total Deductions: PHP %.2f\n", totalDeductions);
            System.out.printf("Net Pay: PHP %.2f\n", netPay);
        }
    }

    // --- Philippine Government Deductions (Simplified) ---
    // Note: These calculations are for demonstration purposes and are simplified.
    // In a real-world application, you would use a detailed and up-to-date
    // contribution table to handle various salary brackets.

    /**
     * Calculates the SSS deduction based on gross pay.
     * Assumes a fixed rate for simplicity, though this varies by salary bracket.
     * @param grossPay The employee's gross pay.
     * @return The calculated SSS contribution.
     */
    private static double calculateSssDeduction(double grossPay) {
        // As of 2024, the SSS rate is 14% of the MSC, with a max MSC of PHP 30,000.
        // For employees, the employer covers 9.5% and the employee 4.5%.
        // We'll use the employee's contribution rate (4.5%) on the gross pay, capped at MSC.
        double monthlySalaryCredit = Math.min(grossPay, 30000.0);
        return monthlySalaryCredit * 0.045;
    }

    /**
     * Calculates the PhilHealth deduction based on gross pay.
     * Assumes a fixed rate for simplicity.
     * @param grossPay The employee's gross pay.
     * @return The calculated PhilHealth contribution.
     */
    private static double calculatePhilhealthDeduction(double grossPay) {
        // As of 2024, the PhilHealth rate is 4.5% of the basic salary, split equally between
        // the employee and employer (2.25% each). The ceiling is a monthly salary of PHP 100,000.
        double contributionBase = Math.min(grossPay, 100000.0);
        return contributionBase * 0.0225;
    }

    /**
     * Calculates the Pag-IBIG deduction based on gross pay.
     * @param grossPay The employee's gross pay.
     * @return The calculated Pag-IBIG contribution.
     */
    private static double calculatePagibigDeduction(double grossPay) {
        // Pag-IBIG contribution is 2% for monthly compensation over PHP 5,000,
        // with a maximum contribution of PHP 100 per month (based on 5000 * 2%).
        // We will calculate a weekly amount based on this.
        if (grossPay > 5000) {
            return Math.min(grossPay * 0.02, 100.0);
        }
        return grossPay * 0.01;
    }

    /**
     * Calculates a simplified withholding tax based on taxable income.
     * Note: A real system would use the official BIR tax table. This is a progressive
     * calculation for demonstration purposes.
     * @param taxableIncome The employee's taxable income.
     * @return The calculated withholding tax.
     */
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

    // --- CSV File Operations ---

    /**
     * Saves the current list of employees to the CSV file.
     */
    private static void saveEmployeesToCsv() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CSV_FILE_PATH))) {
            writer.write(CSV_HEADER);
            writer.newLine();
            for (Employee emp : employees) {
                writer.write(emp.toCsvString());
                writer.newLine();
            }
            System.out.println("Employee data saved to " + CSV_FILE_PATH);
        } catch (IOException e) {
            System.err.println("Error saving employee data: " + e.getMessage());
        }
    }

    /**
     * Loads employee data from the CSV file. Creates the file if it doesn't exist.
     */
    private static void loadEmployeesFromCsv() {
        Path path = Paths.get(CSV_FILE_PATH);
        if (!Files.exists(path)) {
            System.out.println("Employee data file not found. Creating a new one.");
            try {
                Files.createFile(path);
                saveEmployeesToCsv(); // Write the header to the new file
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
                    firstLine = false; // Skip header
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
            System.out.println("Employee data loaded from " + CSV_FILE_PATH);
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error loading employee data: " + e.getMessage());
        }
    }
}

/**
 * Represents an employee with their payroll-related details.
 */
class Employee {
    private String employeeId;
    private String name;
    private double hourlyRate;
    private double hoursWorked;

    // Standard work week is 40 hours
    private static final int STANDARD_WORK_WEEK_HOURS = 40;
    // Overtime is paid at 1.5x the standard rate
    private static final double OVERTIME_RATE = 1.5;

    public Employee(String employeeId, String name, double hourlyRate, double hoursWorked) {
        this.employeeId = employeeId;
        this.name = name;
        this.hourlyRate = hourlyRate;
        this.hoursWorked = hoursWorked;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public String getName() {
        return name;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public double getHoursWorked() {
        return hoursWorked;
    }

    /**
     * Calculates the employee's gross pay for the week, including overtime.
     * @return The total gross pay.
     */
    public double getGrossPay() {
        double regularPay = 0;
        double overtimePay = 0;

        if (hoursWorked > STANDARD_WORK_WEEK_HOURS) {
            regularPay = STANDARD_WORK_WEEK_HOURS * hourlyRate;
            double overtimeHours = hoursWorked - STANDARD_WORK_WEEK_HOURS;
            overtimePay = overtimeHours * hourlyRate * OVERTIME_RATE;
        } else {
            regularPay = hoursWorked * hourlyRate;
        }

        return regularPay + overtimePay;
    }

    /**
     * Converts the employee object to a CSV string format.
     * @return A comma-separated string of the employee's data.
     */
    public String toCsvString() {
        return String.format("%s,%s,%.2f,%.2f", employeeId, name, hourlyRate, hoursWorked);
    }
}
