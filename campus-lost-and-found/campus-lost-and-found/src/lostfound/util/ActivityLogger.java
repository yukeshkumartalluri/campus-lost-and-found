package lostfound.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Appends every important action (login, report, claim, approval) to
 * data/activity_log.txt. Singleton so the whole app shares one logger.
 */
public final class ActivityLogger {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static ActivityLogger instance;

    private final File logFile;

    private ActivityLogger(File logFile) {
        this.logFile = logFile;
    }

    public static synchronized void init(File logFile) {
        instance = new ActivityLogger(logFile);
    }

    public static synchronized ActivityLogger get() {
        if (instance == null) {
            instance = new ActivityLogger(new File("data", "activity_log.txt"));
        }
        return instance;
    }

    /** Appends one line. Logging must never crash the app, so errors are only printed. */
    public synchronized void log(String user, String action) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(logFile, true))) {
            pw.printf("[%s] %-20s %s%n", LocalDateTime.now().format(FMT), user, action);
        } catch (IOException e) {
            System.err.println("Could not write log: " + e.getMessage());
        }
    }

    /** Reads the last {@code max} lines of the log for the admin screen. */
    public synchronized List<String> readLast(int max) {
        List<String> all = new ArrayList<>();
        if (!logFile.exists()) {
            return all;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(logFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                all.add(line);
            }
        } catch (IOException e) {
            all.add("Could not read log: " + e.getMessage());
        }
        int from = Math.max(0, all.size() - max);
        return new ArrayList<>(all.subList(from, all.size()));
    }
}
