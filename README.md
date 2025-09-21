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
├── audit.log                   # System audit log (auto-created)
└── backup/                     # Backup copies of employees.csv (auto-created)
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

## Security Auditing Guide for Milestone 2: Connecting Kali Linux VM to Java Server on Host Machine

- A **Java console server app** runs on **your computer (host)**, listening on **port 5000**.
- A **Kali Linux VM (guest in VirtualBox)** connects to this app to simulate an attacker using **Netcat (`nc`)** or **Telnet**.
- The VM network is set to **Bridged Adapter** so both host and VM are on the **same local network** and can communicate.
- This helps to test attacker access to the server over the network.

---

## Why Same Subnet and Bridged Adapter Matter

For Kali Linux VM to reach the server on your host machine, both must be on the same subnet (network segment). Their IP addresses must be similar within the same subnet mask range.

### Example:

| Device        | IP Address    | Subnet Mask   | Same Subnet? |
| ------------- | ------------- | ------------- | ------------ |
| Host Computer | 192.168.1.100 | 255.255.255.0 | Yes          |
| Kali Linux VM | 192.168.1.14  | 255.255.255.0 | Yes          |

Because both share the subnet mask and network prefix (192.168.1.x), they communicate directly.

---

## Step-by-Step Guide

### 1. Set Kali Linux VM to Bridged Adapter

In VirtualBox:

```
┌────────────────────────────┐
│ VirtualBox - Kali Settings │
├────────────────────────────┤
│ Network                   ▼│
├────────────────────────────┤
│ [x] Enable Network Adapter │
│ Attached to: [Bridged Adapter ▼] │
│ Name:        [Intel(R) Wi-Fi 6 AX201] │
└────────────────────────────┘
```

- Go to Kali Linux VM settings > Network
- Select **Attached to:** Bridged Adapter
- Set **Name:** to your actual network interface (Wi-Fi or Ethernet)

---

### 2. Compile and Run Java Server on Host

Open terminal or Command Prompt on your host and run:

```bash
git clone https://codeberg.org/imperionite/basic-payroll.git
cd basic-payroll
javac src/*.java          # Compile Java files
java -cp src PayrollServer  # Start server listening on port 5000
```

---

### 3. Find Your Host IP Address

Use the command for your operating system:

#### Windows (Command Prompt):

```
C:\Users\User>ipconfig

Wireless LAN adapter Wi-Fi:

   IPv4 Address. . . . . . . . . . . : 192.168.1.100
```

#### Linux (Terminal):

```bash
$ ip a
3: enp3s0: <BROADCAST,MULTICAST,UP,LOWER_UP> mtu 1500 qdisc fq_codel state UP group default qlen 1000
    inet 192.168.1.100/24 brd 192.168.1.255 scope global dynamic enp3s0
```

or simply:

```bash
$ hostname -I
192.168.1.100
```

#### macOS (Terminal):

```bash
$ ifconfig en0

inet 192.168.1.100 netmask 0xffffff00 broadcast 192.168.1.255
```

Look for the `inet` line under your active network adapter (usually `en0` or `en1`).

---

### 4. Connect from Kali Linux VM

In Kali Linux terminal:

Using Netcat:

```bash
nc <host-ip> 5000
```

Or using Telnet:

```bash
telnet <host-ip> 5000
```

If Telnet is missing on Kali, install it with:

```bash
sudo apt install telnet
```

Replace `<host-ip>` with the IP found in Step 3.

---

### 5. Verify Connection on Host

You should see this on your host's console:

```
[PayrollServer] Listening on port 5000...
[PayrollServer] Client connected: /192.168.1.14
```

Now Kali Linux can send messages to the Java server, which may echo responses back.

---

## Recap of Key Points

- Bridged Adapter makes Kali VM appear as a device on your local network.
- Host and VM must be on the same subnet (similar IP range like 192.168.1.x with subnet mask 255.255.255.0).
- Kali Linux uses Netcat or Telnet to simulate attacker connecting to Java server.
- Java server listens on port 5000 for connections.

---

## Quick Summary Table

| Task                        | Command                      | Machine       |
| --------------------------- | ---------------------------- | ------------- |
| Compile Java Server         | `javac src/*.java`           | Host machine  |
| Run Java Server             | `java -cp src PayrollServer` | Host machine  |
| Find Host IP (Windows)      | `ipconfig`                   | Host machine  |
| Find Host IP (Linux)        | `ip a` or `hostname -I`      | Host machine  |
| Find Host IP (macOS)        | `ifconfig`                   | Host machine  |
| Connect with Netcat         | `nc <host-ip> 5000`          | Kali Linux VM |
| Connect with Telnet         | `telnet <host-ip> 5000`      | Kali Linux VM |
| Install Telnet (if missing) | `sudo apt install telnet`    | Kali Linux VM |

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
