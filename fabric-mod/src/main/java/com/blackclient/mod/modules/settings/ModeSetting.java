package com.blackclient.mod.modules.settings;

import com.blackclient.config.ModuleConfig;

import java.util.List;

public class ModeSetting extends Setting<String> {
    public final List<String> modes;

    public ModeSetting(String key, String name, String description, String defaultMode, List<String> modes) {
        super(key, name, description, defaultMode);
        this.modes = modes;
    }

    public void cycle() {
        if (modes.isEmpty()) return;
        int idx = modes.indexOf(value);
        value = modes.get((idx + 1) % modes.size());
    }

    @Override
    public void loadFrom(ModuleConfig config) {
        String loaded = config.getString(key, value);
        if (modes.contains(loaded)) {
            this.value = loaded;
        }
    }

    @Override
    public void saveTo(ModuleConfig config) {
        config.set(key, value);
    }
}
