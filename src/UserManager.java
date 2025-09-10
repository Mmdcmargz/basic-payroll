import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.*;

/**
 * UserManager handles authentication and user storage.
 * Stores salted & hashed passwords in users.csv
 */
public class UserManager {

    private static final String USER_FILE = "users.csv";

    public static class User {
        public String username;
        public String role;

        public User(String username, String role) {
            this.username = username;
            this.role = role;
        }
    }

    public UserManager() {
        ensureUsersFile();
    }

    // --- Ensure users.csv exists with defaults ---
    private void ensureUsersFile() {
        Path p = Paths.get(USER_FILE);
        if (!Files.exists(p)) {
            try {
                List<String> lines = new ArrayList<>();
                lines.add("username,hashedPassword,salt,role");

                // Default admin
                String adminUser = "admin";
                String adminPass = "admin123";
                String adminSalt = generateSalt();
                String adminHash = hashPassword(adminPass, adminSalt);
                lines.add(String.join(",", adminUser, adminHash, adminSalt, "ADMIN"));

                // Default employee
                String empUser = "employee";
                String empPass = "employee123";
                String empSalt = generateSalt();
                String empHash = hashPassword(empPass, empSalt);
                lines.add(String.join(",", empUser, empHash, empSalt, "EMPLOYEE"));

                Files.write(p, lines);
                System.out.println("[UserManager] Created users.csv with default accounts (admin/admin123, employee/employee123)");
                AuditLogger.log("SYSTEM", "DEFAULT_USERS_CREATED");
            } catch (IOException e) {
                System.err.println("[UserManager] Error creating users.csv: " + e.getMessage());
            }
        }
    }

    // --- Authentication ---
    public static User authenticate(String username, String password) {
        Path p = Paths.get(USER_FILE);
        if (!Files.exists(p)) {
            System.err.println("[UserManager] users.csv not found.");
            return null;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(USER_FILE))) {
            String line;
            boolean firstLine = true;
            while ((line = br.readLine()) != null) {
                if (firstLine) { firstLine = false; continue; } // skip header

                String[] parts = line.split(",");
                if (parts.length != 4) continue;

                String storedUser = parts[0];
                String storedHash = parts[1];
                String storedSalt = parts[2];
                String role = parts[3];

                if (storedUser.equals(username)) {
                    String checkHash = hashPassword(password, storedSalt);
                    if (storedHash.equals(checkHash)) {
                        AuditLogger.log(username, "LOGIN_SUCCESS");
                        return new User(username, role);
                    } else {
                        AuditLogger.log(username, "LOGIN_FAIL_WRONG_PASSWORD");
                        return null;
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("[UserManager] Error reading users.csv: " + e.getMessage());
        }

        AuditLogger.log(username, "LOGIN_FAIL_NO_USER");
        return null;
    }

    // --- Password hashing ---
    public static String hashPassword(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt.getBytes());
            byte[] hashed = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashed) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("Hashing error", e);
        }
    }

    // --- Salt generator ---
    private static String generateSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        StringBuilder sb = new StringBuilder();
        for (byte b : salt) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
