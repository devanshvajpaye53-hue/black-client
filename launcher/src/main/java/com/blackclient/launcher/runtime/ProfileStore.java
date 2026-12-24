package com.blackclient.launcher.runtime;

import com.blackclient.launcher.FabricProfileInfo;
import com.blackclient.utilities.BrandInfo;
import com.blackclient.utilities.FileUtil;
import com.blackclient.utilities.JsonUtil;
import com.blackclient.utilities.LoggerUtil;
import com.blackclient.utilities.PlatformUtil;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages persisted Fabric launcher profiles in {@code ~/.blackclient/profiles.json}.
 */
public class ProfileStore {
    private static final Type LIST_TYPE = new TypeToken<List<FabricProfileInfo>>() {}.getType();
    private final Path filePath;
    private List<FabricProfileInfo> profiles = new ArrayList<>();

    public ProfileStore() {
        this(PlatformUtil.blackClientDir().resolve("profiles.json"));
    }

    public ProfileStore(Path filePath) {
        this.filePath = filePath;
    }

    public void load() {
        try {
            if (!Files.exists(filePath)) {
                seedDefaults();
                save();
                return;
            }
            List<FabricProfileInfo> loaded = JsonUtil.fromJson(FileUtil.readString(filePath), LIST_TYPE);
            if (loaded == null || loaded.isEmpty()) {
                seedDefaults();
                save();
            } else {
                profiles = new ArrayList<>(loaded);
            }
        } catch (Exception ex) {
            LoggerUtil.error("Profiles", "Failed to load profiles, restoring defaults", ex);
            seedDefaults();
            save();
        }
    }

    private void seedDefaults() {
        profiles = new ArrayList<>();
        profiles.add(new FabricProfileInfo(
                "Default 1.21.11",
                BrandInfo.TARGET_MC_VERSION,
                BrandInfo.TARGET_LOADER_VERSION,
                "BALANCED",
                4096
        ));
        profiles.add(new FabricProfileInfo(
                "Competitive PvP",
                BrandInfo.TARGET_MC_VERSION,
                BrandInfo.TARGET_LOADER_VERSION,
                "ULTRA_FPS",
                4096
        ));
        profiles.add(new FabricProfileInfo(
                "Low-End Laptop",
                BrandInfo.TARGET_MC_VERSION,
                BrandInfo.TARGET_LOADER_VERSION,
                "LOW_END_LAPTOP",
                2048
        ));
    }

    public void save() {
        try {
            FileUtil.writeStringAtomic(filePath, JsonUtil.toJson(profiles));
        } catch (Exception ex) {
            LoggerUtil.error("Profiles", "Failed to save profiles", ex);
        }
    }

    public List<FabricProfileInfo> all() {
        return List.copyOf(profiles);
    }

    public void addOrReplace(FabricProfileInfo profile) {
        profiles.removeIf(p -> p.name.equalsIgnoreCase(profile.name));
        profiles.add(profile);
        save();
    }

    public void remove(String name) {
        if (profiles.size() <= 1) {
            return; // Keep at least one usable profile
        }
        profiles.removeIf(p -> p.name.equalsIgnoreCase(name));
        save();
    }
}
