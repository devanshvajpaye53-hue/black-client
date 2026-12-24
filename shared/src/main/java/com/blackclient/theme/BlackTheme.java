package com.blackclient.theme;

/**
 * Resolved ARGB palette derived from a {@link ThemePreset} and an optional user accent override.
 * Works identically in Swing (launcher) and Minecraft GuiGraphics (Fabric mod).
 */
public final class BlackTheme {
    private final ThemePreset preset;
    private final int background;
    private final int surface;
    private final int card;
    private final int secondary;
    private final int border;
    private final int accent;
    private final int accentHover;
    private final int textPrimary;
    private final int textMuted;
    private final int success;
    private final int warning;
    private final int danger;

    public BlackTheme(ThemePreset preset, String accentOverrideHex) {
        this.preset = preset != null ? preset : ThemePreset.OBSIDIAN;
        this.background = parseHexArgb(this.preset.backgroundHex, 0xFF0D0D0F);
        this.surface = parseHexArgb(this.preset.surfaceHex, 0xFF141418);
        this.card = parseHexArgb(this.preset.cardHex, 0xFF1B1B20);
        this.secondary = parseHexArgb(this.preset.secondaryHex, 0xFF221C19);
        this.border = parseHexArgb(this.preset.borderHex, 0xFF2E2E35);
        int baseAccent = parseHexArgb(this.preset.accentHex, 0xFF6B4C35);
        if (accentOverrideHex != null && !accentOverrideHex.isBlank()) {
            this.accent = parseHexArgb(accentOverrideHex, baseAccent);
            this.accentHover = brighten(this.accent, 0.16f);
        } else {
            this.accent = baseAccent;
            this.accentHover = parseHexArgb(this.preset.accentHoverHex, brighten(baseAccent, 0.16f));
        }
        this.textPrimary = parseHexArgb(this.preset.textPrimaryHex, 0xFFECEAE6);
        this.textMuted = parseHexArgb(this.preset.textMutedHex, 0xFF9A9791);
        this.success = 0xFF5FA36F;
        this.warning = 0xFFC79A52;
        this.danger = 0xFFB85450;
    }

    public ThemePreset preset() {
        return preset;
    }

    public int background() {
        return background;
    }

    public int surface() {
        return surface;
    }

    public int card() {
        return card;
    }

    public int secondary() {
        return secondary;
    }

    public int border() {
        return border;
    }

    public int accent() {
        return accent;
    }

    public int accentHover() {
        return accentHover;
    }

    public int textPrimary() {
        return textPrimary;
    }

    public int textMuted() {
        return textMuted;
    }

    public int success() {
        return success;
    }

    public int warning() {
        return warning;
    }

    public int danger() {
        return danger;
    }

    public static int withAlpha(int argb, int alpha) {
        int clamped = Math.max(0, Math.min(255, alpha));
        return (clamped << 24) | (argb & 0x00FFFFFF);
    }

    public static int brighten(int argb, float amount) {
        int a = (argb >>> 24) & 0xFF;
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        r = Math.min(255, Math.round(r + (255 - r) * amount));
        g = Math.min(255, Math.round(g + (255 - g) * amount));
        b = Math.min(255, Math.round(b + (255 - b) * amount));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static int parseHexArgb(String hex, int fallback) {
        if (hex == null || hex.isBlank()) {
            return fallback;
        }
        String clean = hex.trim();
        if (clean.startsWith("#")) {
            clean = clean.substring(1);
        } else if (clean.startsWith("0x") || clean.startsWith("0X")) {
            clean = clean.substring(2);
        }
        try {
            if (clean.length() == 6) {
                return 0xFF000000 | Integer.parseUnsignedInt(clean, 16);
            }
            if (clean.length() == 8) {
                return Integer.parseUnsignedInt(clean, 16);
            }
        } catch (NumberFormatException ignored) {
            return fallback;
        }
        return fallback;
    }

    public static String toHexRgb(int argb) {
        return String.format("#%06X", argb & 0x00FFFFFF);
    }
}
