public class Employee {
    private final String employeeId;
    private final String name;
    private final double hourlyRate;
    private final double hoursWorked;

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

    public static Employee fromCsv(String csvLine) {
        String[] p = csvLine.split(",");
        if (p.length < 4) return null;
        try {
            return new Employee(p[0].trim(), p[1].trim(),
                    Double.parseDouble(p[2].trim()), Double.parseDouble(p[3].trim()));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
