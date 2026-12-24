package com.blackclient.config;

import java.util.List;

/**
 * Curated JVM and rendering performance presets optimized for different hardware tiers.
 */
public enum PerformanceProfile {
    LOW_END_LAPTOP(
            "Low-End Laptop",
            "Minimal RAM overhead, G1GC low-pause tuning, reduced particles & render distance.",
            2048,
            6,
            0.25,
            false,
            List.of(
                    "-XX:+UseG1GC",
                    "-XX:+UnlockExperimentalVMOptions",
                    "-XX:G1NewSizePercent=20",
                    "-XX:G1ReservePercent=20",
                    "-XX:MaxGCPauseMillis=35",
                    "-XX:G1HeapRegionSize=16M",
                    "-XX:+DisableExplicitGC",
                    "-Dfml.ignoreInvalidMinecraftCertificates=true"
            )
    ),
    ULTRA_FPS(
            "Ultra FPS",
            "Competitive PvP preset maximizing frame pacing and suppressing non-essential visuals.",
            4096,
            8,
            0.15,
            false,
            List.of(
                    "-XX:+UseG1GC",
                    "-XX:+ParallelRefProcEnabled",
                    "-XX:MaxGCPauseMillis=25",
                    "-XX:+UnlockExperimentalVMOptions",
                    "-XX:+DisableExplicitGC",
                    "-XX:G1NewSizePercent=30",
                    "-XX:G1MaxNewSizePercent=40",
                    "-XX:G1HeapRegionSize=16M",
                    "-XX:G1ReservePercent=15",
                    "-XX:InitiatingHeapOccupancyPercent=20"
            )
    ),
    BALANCED(
            "Balanced",
            "Clean blend of visual clarity and consistent frame times for daily play.",
            4096,
            12,
            0.75,
            true,
            List.of(
                    "-XX:+UseG1GC",
                    "-XX:+ParallelRefProcEnabled",
                    "-XX:MaxGCPauseMillis=50",
                    "-XX:+DisableExplicitGC"
            )
    ),
    QUALITY(
            "Quality",
            "Higher render distance and full particle effects for stronger systems.",
            6144,
            16,
            1.0,
            true,
            List.of(
                    "-XX:+UseG1GC",
                    "-XX:+ParallelRefProcEnabled",
                    "-XX:MaxGCPauseMillis=50",
                    "-XX:G1HeapRegionSize=32M",
                    "-XX:+DisableExplicitGC"
            )
    );

    public final String displayName;
    public final String description;
    public final int recommendedMemoryMb;
    public final int recommendedRenderDistance;
    public final double particleScale;
    public final boolean smoothAnimations;
    public final List<String> jvmFlags;

    PerformanceProfile(String displayName,
                       String description,
                       int recommendedMemoryMb,
                       int recommendedRenderDistance,
                       double particleScale,
                       boolean smoothAnimations,
                       List<String> jvmFlags) {
        this.displayName = displayName;
        this.description = description;
        this.recommendedMemoryMb = recommendedMemoryMb;
        this.recommendedRenderDistance = recommendedRenderDistance;
        this.particleScale = particleScale;
        this.smoothAnimations = smoothAnimations;
        this.jvmFlags = jvmFlags;
    }

    public static PerformanceProfile fromName(String name) {
        if (name == null) {
            return BALANCED;
        }
        for (PerformanceProfile profile : values()) {
            if (profile.name().equalsIgnoreCase(name) || profile.displayName.equalsIgnoreCase(name)) {
                return profile;
            }
        }
        return BALANCED;
    }
}
