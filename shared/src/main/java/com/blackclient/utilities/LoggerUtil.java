package com.blackclient.utilities;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

/**
 * Lightweight logging helper that avoids heavy logging dependencies inside the shared core.
 */
public final class LoggerUtil {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static volatile Consumer<String> sink = null;

    private LoggerUtil() {
    }

    public static void setSink(Consumer<String> customSink) {
        sink = customSink;
    }

    public static void info(String component, String message) {
        log("INFO", component, message, null);
    }

    public static void warn(String component, String message) {
        log("WARN", component, message, null);
    }

    public static void error(String component, String message, Throwable error) {
        log("ERROR", component, message, error);
    }

    private static void log(String level, String component, String message, Throwable error) {
        String line = "[" + LocalTime.now().format(TIME_FMT) + "] [" + level + "] [" + component + "] " + message;
        if ("ERROR".equals(level) || "WARN".equals(level)) {
            System.err.println(line);
        } else {
            System.out.println(line);
        }
        if (error != null) {
            error.printStackTrace(System.err);
        }
        Consumer<String> currentSink = sink;
        if (currentSink != null) {
            currentSink.accept(line);
        }
    }
}
