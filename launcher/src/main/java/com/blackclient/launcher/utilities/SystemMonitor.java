package com.blackclient.launcher.utilities;

import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;
import java.nio.file.FileStore;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Live hardware and JVM telemetry for the launcher Home dashboard and Performance panel.
 */
public final class SystemMonitor {
    public record Snapshot(
            int cpuCores,
            double systemLoadPercent,
            long totalPhysicalMb,
            long freePhysicalMb,
            long jvmUsedMb,
            long jvmMaxMb,
            long freeDiskGb,
            String javaVersion,
            String osName
    ) {
        public double memoryUsedPercent() {
            if (totalPhysicalMb <= 0) {
                return 0.0;
            }
            return ((totalPhysicalMb - freePhysicalMb) * 100.0) / totalPhysicalMb;
        }
    }

    private SystemMonitor() {
    }

    public static Snapshot sample(Path gameDir) {
        OperatingSystemMXBean os = ManagementFactory.getOperatingSystemMXBean();
        int cores = os.getAvailableProcessors();
        double loadPct = -1.0;
        long totalPhysMb = 0L;
        long freePhysMb = 0L;

        if (os instanceof com.sun.management.OperatingSystemMXBean sunOs) {
            double cpuLoad = sunOs.getCpuLoad();
            if (cpuLoad >= 0.0) {
                loadPct = cpuLoad * 100.0;
            }
            totalPhysMb = sunOs.getTotalMemorySize() / (1024L * 1024L);
            freePhysMb = sunOs.getFreeMemorySize() / (1024L * 1024L);
        }

        Runtime rt = Runtime.getRuntime();
        long jvmUsed = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
        long jvmMax = rt.maxMemory() / (1024L * 1024L);

        long freeDiskGb = 0L;
        try {
            Path target = gameDir != null && Files.exists(gameDir) ? gameDir : Path.of(System.getProperty("user.home", "."));
            FileStore store = Files.getFileStore(target);
            freeDiskGb = store.getUsableSpace() / (1024L * 1024L * 1024L);
        } catch (Exception ignored) {
        }

        return new Snapshot(
                cores,
                loadPct,
                totalPhysMb,
                freePhysMb,
                jvmUsed,
                jvmMax,
                freeDiskGb,
                System.getProperty("java.version", "21"),
                System.getProperty("os.name", "Unknown") + " " + System.getProperty("os.arch", "")
        );
    }

    public static int recommendedMaxMemoryMb() {
        OperatingSystemMXBean os = ManagementFactory.getOperatingSystemMXBean();
        if (os instanceof com.sun.management.OperatingSystemMXBean sunOs) {
            long totalMb = sunOs.getTotalMemorySize() / (1024L * 1024L);
            if (totalMb >= 16000) {
                return 8192;
            }
            if (totalMb >= 8000) {
                return 4096;
            }
            if (totalMb >= 4000) {
                return 2560;
            }
        }
        return 4096;
    }
}
