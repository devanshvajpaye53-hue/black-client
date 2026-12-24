package com.blackclient.launcher;

import java.nio.file.Path;

/**
 * Represents a mod JAR discovered inside the active Minecraft mods folder.
 */
public record ModEntry(
        String id,
        String name,
        String version,
        String description,
        String authors,
        Path path,
        boolean enabled
) {}
