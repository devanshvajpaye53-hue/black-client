package com.blackclient.mod.modules;

import com.blackclient.config.ModuleConfig;
import com.blackclient.mod.modules.settings.Setting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Base class for every Black Client feature module.
 */
public abstract class Module {
    public final String id;
    public final String name;
    public final String description;
    public final ModuleCategory category;

    private boolean enabled;
    private int keybind = -1;
    private final List<Setting<?>> settings = new ArrayList<>();

    protected Module(String id, String name, String description, ModuleCategory category, boolean defaultEnabled) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.enabled = defaultEnabled;
    }

    protected <S extends Setting<?>> S addSetting(S setting) {
        settings.add(setting);
        return setting;
    }

    public List<Setting<?>> settings() {
        return Collections.unmodifiableList(settings);
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        if (enabled) {
            onEnable();
        } else {
            onDisable();
        }
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public int keybind() {
        return keybind;
    }

    public void setKeybind(int keybind) {
        this.keybind = keybind;
    }

    public void loadConfig(ModuleConfig cfg) {
        this.enabled = cfg.enabled;
        this.keybind = cfg.keybind;
        for (Setting<?> s : settings) {
            s.loadFrom(cfg);
        }
    }

    public void saveConfig(ModuleConfig cfg) {
        cfg.enabled = this.enabled;
        cfg.keybind = this.keybind;
        for (Setting<?> s : settings) {
            s.saveTo(cfg);
        }
    }

    protected void onEnable() {
    }

    protected void onDisable() {
    }

    public void onClientTick() {
    }
}
