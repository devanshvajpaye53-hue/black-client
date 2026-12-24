package com.blackclient.config;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Serialized state for a single in-game client module.
 */
public class ModuleConfig {
    public boolean enabled = false;
    public int keybind = -1; // GLFW key code, -1 if unbound
    public Map<String, Object> settings = new LinkedHashMap<>();

    public ModuleConfig() {
    }

    public ModuleConfig(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean getBoolean(String key, boolean fallback) {
        Object val = settings.get(key);
        if (val instanceof Boolean b) {
            return b;
        }
        return fallback;
    }

    public double getDouble(String key, double fallback) {
        Object val = settings.get(key);
        if (val instanceof Number n) {
            return n.doubleValue();
        }
        return fallback;
    }

    public String getString(String key, String fallback) {
        Object val = settings.get(key);
        if (val != null) {
            return val.toString();
        }
        return fallback;
    }

    public void set(String key, Object value) {
        settings.put(key, value);
    }
}
