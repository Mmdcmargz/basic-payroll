public class PayrollUtils {

    public static double calculateSssDeduction(double grossPay) {
        double monthlySalaryCredit = Math.min(grossPay, 30000.0);
        return monthlySalaryCredit * 0.045;
    }

    public static double calculatePhilhealthDeduction(double grossPay) {
        double contributionBase = Math.min(grossPay, 100000.0);
        return contributionBase * 0.0225;
    }

    public static double calculatePagibigDeduction(double grossPay) {
        if (grossPay > 5000) {
            return Math.min(grossPay * 0.02, 100.0);
        }
        return grossPay * 0.01;
    }

    public static double calculateWithholdingTax(double taxableIncome) {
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
}
