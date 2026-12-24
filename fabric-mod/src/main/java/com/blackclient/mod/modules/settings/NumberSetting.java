package com.blackclient.mod.modules.settings;

import com.blackclient.config.ModuleConfig;

public class NumberSetting extends Setting<Double> {
    public final double min;
    public final double max;
    public final double step;

    public NumberSetting(String key, String name, String description, double defaultValue, double min, double max, double step) {
        super(key, name, description, defaultValue);
        this.min = min;
        this.max = max;
        this.step = step;
    }

    @Override
    public void set(Double value) {
        double clamped = Math.max(min, Math.min(max, value));
        if (step > 0) {
            clamped = Math.round(clamped / step) * step;
        }
        this.value = clamped;
    }

    public float normalized() {
        if (max <= min) return 0f;
        return (float) ((value - min) / (max - min));
    }

    public void setNormalized(float ratio) {
        set(min + (max - min) * Math.max(0f, Math.min(1f, ratio)));
    }

    public int intValue() {
        return (int) Math.round(value);
    }

    @Override
    public void loadFrom(ModuleConfig config) {
        set(config.getDouble(key, value));
    }

    @Override
    public void saveTo(ModuleConfig config) {
        config.set(key, value);
    }
}
