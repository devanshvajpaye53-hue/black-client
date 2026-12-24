package com.blackclient.utilities;

import java.nio.file.Path;
import java.util.Locale;

/**
 * Cross-platform OS detection and standard directory resolution for Minecraft and Black Client.
 */
public final class PlatformUtil {
    public enum OsType {
        WINDOWS, MACOS, LINUX
    }

    private PlatformUtil() {
    }

    public static OsType currentOs() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (os.contains("win")) {
            return OsType.WINDOWS;
        }
        if (os.contains("mac") || os.contains("darwin")) {
            return OsType.MACOS;
        }
        return OsType.LINUX;
    }

    public static String mojangOsName() {
        return switch (currentOs()) {
            case WINDOWS -> "windows";
            case MACOS -> "osx";
            case LINUX -> "linux";
        };
    }

    public static String currentArch() {
        String arch = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT);
        if (arch.contains("aarch64") || arch.contains("arm64")) {
            return "arm64";
        }
        if (arch.contains("64")) {
            return "x64";
        }
        return "x86";
    }

    public static Path userHome() {
        return Path.of(System.getProperty("user.home", "."));
    }

    /**
     * Returns the shared Black Client data directory (~/.blackclient).
     */
    public static Path blackClientDir() {
        return userHome().resolve(BrandInfo.CONFIG_DIR_NAME);
    }

    /**
     * Returns the default Minecraft directory for the current operating system.
     */
    public static Path defaultMinecraftDir() {
        return switch (currentOs()) {
            case WINDOWS -> {
                String appData = System.getenv("APPDATA");
                yield appData != null ? Path.of(appData, ".minecraft") : userHome().resolve(".minecraft");
            }
            case MACOS -> userHome().resolve("Library").resolve("Application Support").resolve("minecraft");
            case LINUX -> userHome().resolve(".minecraft");
        };
    }

    /**
     * Returns the current Java executable path.
     */
    public static String currentJavaExecutable() {
        String javaHome = System.getProperty("java.home");
        String exe = currentOs() == OsType.WINDOWS ? "java.exe" : "java";
        if (javaHome != null && !javaHome.isBlank()) {
            return Path.of(javaHome, "bin", exe).toString();
        }
        return exe;
    }
}
