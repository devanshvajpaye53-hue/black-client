package com.blackclient.mod.modules.settings;

import com.blackclient.config.ModuleConfig;

/**
 * Base typed setting bound directly to a {@link ModuleConfig} map entry so
 * changes automatically serialize into the shared Black Client configuration.
 */
public abstract class Setting<T> {
    public final String key;
    public final String name;
    public final String description;
    protected T value;

    protected Setting(String key, String name, String description, T defaultValue) {
        this.key = key;
        this.name = name;
        this.description = description;
        this.value = defaultValue;
    }

    public T get() {
        return value;
    }

    public void set(T value) {
        this.value = value;
    }

    public abstract void loadFrom(ModuleConfig config);

    public abstract void saveTo(ModuleConfig config);
}
