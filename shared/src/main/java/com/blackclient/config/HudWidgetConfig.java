package com.blackclient.config;

/**
 * Serialized position and scale for a draggable HUD widget.
 * Coordinates are stored relative to screen space (0.0 - 1.0 normalized anchors
 * or clamped pixel offsets) so layouts survive window resizing.
 */
public class HudWidgetConfig {
    public double xRatio = 0.02;
    public double yRatio = 0.02;
    public double scale = 1.0;
    public boolean showBackground = true;
    public boolean showBorder = true;

    public HudWidgetConfig() {
    }

    public HudWidgetConfig(double xRatio, double yRatio, double scale) {
        this.xRatio = xRatio;
        this.yRatio = yRatio;
        this.scale = scale;
    }
}
