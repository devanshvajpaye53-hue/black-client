package com.blackclient.launcher;

/**
 * Represents a named Fabric profile inside the Black Client Launcher.
 */
public class FabricProfileInfo {
    public String name;
    public String minecraftVersion;
    public String fabricLoaderVersion;
    public String performanceProfile;
    public int memoryMb;
    public String notes = "";

    public FabricProfileInfo() {
    }

    public FabricProfileInfo(String name, String minecraftVersion, String fabricLoaderVersion, String performanceProfile, int memoryMb) {
        this.name = name;
        this.minecraftVersion = minecraftVersion;
        this.fabricLoaderVersion = fabricLoaderVersion;
        this.performanceProfile = performanceProfile;
        this.memoryMb = memoryMb;
    }

    @Override
    public String toString() {
        return name + "  ·  MC " + minecraftVersion + " / Fabric " + fabricLoaderVersion;
    }
}
