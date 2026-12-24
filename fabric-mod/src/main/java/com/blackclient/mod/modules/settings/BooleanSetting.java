package com.blackclient.mod.modules.settings;

import com.blackclient.config.ModuleConfig;

public class BooleanSetting extends Setting<Boolean> {
    public BooleanSetting(String key, String name, String description, boolean defaultValue) {
        super(key, name, description, defaultValue);
    }

    public void toggle() {
        set(!Boolean.TRUE.equals(value));
    }

    @Override
    public void loadFrom(ModuleConfig config) {
        this.value = config.getBoolean(key, value);
    }

    @Override
    public void saveTo(ModuleConfig config) {
        config.set(key, value);
    }
}
