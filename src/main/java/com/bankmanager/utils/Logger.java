package com.bankmanager.utils;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Logger {
    private static final String LOG_DIR = "logs";
    private static final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    static {
        new File(LOG_DIR).mkdirs();
    }

    public static void info(String message) {
        log("INFO", message, "app.log");
        System.out.println("[INFO] " + message);
    }

    public static void error(String message, Exception e) {
        log("ERROR", message + " - " + e.getMessage(), "errors.log");
        System.err.println("[ERROR] " + message);
        e.printStackTrace();
    }

    public static void transaction(String message) {
        log("TRANSACTION", message, "transactions.log");
    }

    public static void audit(String message) {
        log("AUDIT", message, "audit.log");
    }

    private static void log(String level, String message, String filename) {
        try (FileWriter fw = new FileWriter(LOG_DIR + "/" + filename, true);
             BufferedWriter bw = new BufferedWriter(fw)) {

            String logEntry = String.format("[%s] %s - %s%n",
                    formatter.format(LocalDateTime.now()), level, message);
            bw.write(logEntry);

        } catch (IOException e) {
            System.err.println("Ошибка логирования: " + e.getMessage());
        }
    }
}
