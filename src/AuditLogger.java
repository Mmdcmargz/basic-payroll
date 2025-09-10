import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AuditLogger {
    private static final String LOG_FILE = "audit.log";
    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** 
     * Generic log entry
     * Example: AuditLogger.log("System started");
     */
    public static synchronized void log(String message) {
        String ts = LocalDateTime.now().format(F);
        String entry = String.format("[%s] %s", ts, message);
        write(entry);
    }

    /**
     * Structured log entry with username + action.
     * Example: AuditLogger.log("admin", "LOGIN_SUCCESS");
     */
    public static synchronized void log(String username, String action) {
        String ts = LocalDateTime.now().format(F);
        String entry = String.format("[%s] User=%s Action=%s", ts, username, action);
        write(entry);
    }

    // Internal writer
    private static void write(String entry) {
        // print to console for immediate feedback (optional)
        System.out.println(entry);

        // append to file
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(LOG_FILE, true))) {
            bw.write(entry);
            bw.newLine();
        } catch (IOException e) {
            System.err.println("[AuditLogger] Failed to write log: " + e.getMessage());
        }
    }
}
