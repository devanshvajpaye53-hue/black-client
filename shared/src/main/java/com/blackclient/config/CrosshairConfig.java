package com.blackclient.config;

/**
 * Shared configuration for Black Client's custom crosshair editor.
 */
public class CrosshairConfig {
    public enum Style {
        CROSS,
        DOT,
        CIRCLE,
        T_SHAPE,
        CROSS_DOT
    }

    public String style = Style.CROSS.name();
    public double size = 5.0;
    public double gap = 3.0;
    public double thickness = 1.5;
    public boolean outline = true;
    public double outlineThickness = 1.0;
    public String colorHex = "#ECEAE6";
    public String targetColorHex = "#C76B4C";
    public boolean dynamicGap = false;
    public boolean highlightTarget = true;

    public Style resolvedStyle() {
        try {
            return Style.valueOf(style);
        } catch (Exception ignored) {
            return Style.CROSS;
        }
    }
}
