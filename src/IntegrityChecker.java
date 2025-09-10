import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;

public class IntegrityChecker {
    private static final String HASH_FILE = "employees.hash";

    public static void generateHash(String filename) {
        try {
            String h = computeHash(filename);
            if (h == null) return;
            Files.write(Paths.get(HASH_FILE), h.getBytes());
            AuditLogger.log("SYSTEM", "HASH_GENERATED");
        } catch (Exception e) {
            System.err.println("[IntegrityChecker] Error generating hash: " + e.getMessage());
        }
    }

    public static boolean verifyHash(String filename) {
        try {
            String current = computeHash(filename);
            if (current == null) return true; // nothing to check
            Path p = Paths.get(HASH_FILE);
            if (!Files.exists(p)) return true; // no baseline
            String saved = new String(Files.readAllBytes(p)).trim();
            return saved.equals(current);
        } catch (Exception e) {
            System.err.println("[IntegrityChecker] Error verifying hash: " + e.getMessage());
            return false;
        }
    }

    private static String computeHash(String filename) throws Exception {
        Path p = Paths.get(filename);
        if (!Files.exists(p)) return null;
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        try (InputStream is = Files.newInputStream(p)) {
            byte[] buf = new byte[4096];
            int r;
            while ((r = is.read(buf)) != -1) {
                md.update(buf, 0, r);
            }
        }
        byte[] digest = md.digest();
        StringBuilder sb = new StringBuilder();
        for (byte b : digest) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
