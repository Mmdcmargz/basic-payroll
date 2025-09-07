# basic-payroll

This is a console-based Java application designed to manage and calculate the weekly payroll for employees in the Philippines. It handles basic employee records and automates the calculation of gross pay, including overtime, as well as government-mandated deductions.

## Prerequisites

To run this application, you must have a Java Development Kit (JDK) installed on your machine.

## How to Run the Application

This project is a single-file Java application, which means you can compile and run it directly from your terminal.

1. To get a local copy of this project:
   ```
   git clone https://codeberg.org/imperionite/basic-payroll.git
   ```
2. **Save the file:** Ensure the `PayrollServer.java` file is saved in a folder on your computer.  
3. **Open your terminal:** Navigate to the directory where you saved the file.  
4. **Compile the source code:** Use the `javac` command to compile the Java file. This will create a `PayrollServer.class` file.  
   ```
   javac PayrollServer.java
   ```  
5. **Run the application:** Now, use the `java` command to start the program.  
   ```
   java PayrollServer
   ```  
The application will launch, and you will be prompted for a username and password before you can access the main menu.

## Features

- **Authentication:** Simple username and password authentication to secure access.  
- **Employee Management:** Add new employees with their unique ID, name, hourly rate, and hours worked.  
- **Weekly Payroll Calculation:** Automatically computes gross pay, SSS, PhilHealth, Pag-IBIG, and withholding tax deductions.  
- **CSV Data Storage:** All employee records are automatically saved to and loaded from a file named `employees.csv` in the same directory as the application.

## Authentication Details

- **Username:** admin  
- **Password:** password123  

You can modify these credentials directly in the `PayrollServer.java` file.