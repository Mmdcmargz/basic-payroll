# basic-payroll

This project is a **role-based payroll management system** implemented in Java.
It supports both **local console mode** and **remote multi-client mode** via `SocketServer`.

Key features:

- Role-Based Access Control (RBAC) → Admin vs Employee
- User authentication with salted password hashing (SHA-256)
- Employee management (add/view employees, weekly payroll calculation)
- CSV persistence (`users.csv`, `employees.csv`)
- Automatic file backup & integrity check
- Audit logging (`audit.log`)
- SocketServer mode for **remote access across machines**

## Prerequisites

To run this application, you must have a Java Development Kit (JDK) installed on your machine.

---

## Project Structure

```
basic-payroll/
├── src/
│   ├── PayrollApp.java         # Local console entry point
│   ├── PayrollServer.java      # Multi-client SocketServer entry point
│   ├── PayrollSession.java     # Handles each connected client session
│   ├── UserManager.java        # User authentication + password hashing
│   ├── Employee.java           # Employee entity class
│   ├── EmployeeManager.java    # Employee CRUD + payroll calculations
│   ├── AuditLogger.java        # Logs system/user actions
│   ├── BackupManager.java      # Backup system for employees.csv
│   ├── IntegrityChecker.java   # File integrity check using hash
│   └── PayrollUtils.java       # Payroll deduction & tax utilities
├── employees.csv               # Employee records (auto-created)
├── users.csv                   # User accounts (auto-created)
├── audit.log                   # System audit log
└── backup/                     # Backup copies of employees.csv
```

---

# Setup & Compilation

1. Clone repository:

   ```bash
   git clone https://codeberg.org/imperionite/basic-payroll.git
   cd basic-payroll
   ```

2. Compile all sources:

   ```bash
   javac src/*.java
   ```

---

## Running the Application

### **Local Console Mode**

Run the standalone payroll app:

```bash
java -cp src PayrollApp
```

- Admin → `admin / admin123`
- Employee → `employee / employee123`

---

### **Remote Multi-Client Mode**

Start the SocketServer:

```bash
java -cp src PayrollServer
```

Then connect via another terminal, machine, or VM (default port 5000):

```bash
# Using telnet
telnet <server-ip> 5000

# Using netcat
nc <server-ip> 5000
```

Multiple clients can connect simultaneously, each in a dedicated thread.

---

## Features

- **RBAC:**

  - Admin → Add employees, view all, calculate payroll, backup.
  - Employee → View employees, calculate payroll (view-only).

- **Authentication:**

  - Passwords stored with **salt + SHA-256 hashing**.
  - No plain-text passwords in `users.csv`.

- **Audit Logging:**

  - All logins, logouts, and actions logged in `audit.log`.

- **Backup & Integrity:**

  - `employees.csv` auto-backed up to `backup/` after each change.
  - Hash file ensures integrity checks.

- **Session Timeout Enforcement**
  The system now includes automatic session timeout (default: 2 minutes). If a user is inactive for longer than the configured period, the session will automatically log out, close the connection, and record the event in the audit log.

---

## Default Users

| Username | Password    | Role     |
| -------- | ----------- | -------- |
| admin    | admin123    | ADMIN    |
| employee | employee123 | EMPLOYEE |
