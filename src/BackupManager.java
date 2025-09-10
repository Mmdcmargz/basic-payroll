import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BackupManager {
    private static final String BACKUP_DIR = "backup";

    public static void backupEmployees() {
        try {
            Path dir = Paths.get(BACKUP_DIR);
            if (!Files.exists(dir)) Files.createDirectories(dir);

            String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            Path src = Paths.get("employees.csv");
            Path dst = dir.resolve("employees_backup_" + stamp + ".csv");

            if (Files.exists(src)) {
                Files.copy(src, dst, StandardCopyOption.REPLACE_EXISTING);
                AuditLogger.log("SYSTEM", "BACKUP_CREATED " + dst.getFileName());
                System.out.println("[BackupManager] Backup created: " + dst.toString());
            } else {
                System.out.println("[BackupManager] employees.csv not found, nothing to backup.");
            }
        } catch (IOException e) {
            System.err.println("[BackupManager] Backup failed: " + e.getMessage());
            AuditLogger.log("SYSTEM", "BACKUP_FAILED " + e.getMessage());
        }
    }
}
