package com.blackclient.launcher;

/**
 * Metadata for a selectable Minecraft version entry.
 */
public record GameVersionInfo(String id, String type, String url, String releaseTime) {
    public boolean isRelease() {
        return "release".equalsIgnoreCase(type);
    }

    @Override
    public String toString() {
        return id + (isRelease() ? "" : " (" + type + ")");
    }
}
