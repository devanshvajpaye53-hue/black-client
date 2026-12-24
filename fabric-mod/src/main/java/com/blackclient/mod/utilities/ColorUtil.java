package com.blackclient.mod.utilities;

import com.blackclient.theme.BlackTheme;

/**
 * Color helpers used across HUD widgets, crosshair rendering, and menus.
 */
public final class ColorUtil {
    private ColorUtil() {
    }

    public static int parseHex(String hex, int fallback) {
        return BlackTheme.parseHexArgb(hex, fallback);
    }

    public static int withAlpha(int argb, int alpha) {
        return BlackTheme.withAlpha(argb, alpha);
    }

    public static int lerp(int a, int b, float t) {
        float k = Math.max(0f, Math.min(1f, t));
        int aa = (a >>> 24) & 0xFF;
        int ar = (a >>> 16) & 0xFF;
        int ag = (a >>> 8) & 0xFF;
        int ab = a & 0xFF;
        int ba = (b >>> 24) & 0xFF;
        int br = (b >>> 16) & 0xFF;
        int bg = (b >>> 8) & 0xFF;
        int bb = b & 0xFF;
        return (Math.round(aa + (ba - aa) * k) << 24)
                | (Math.round(ar + (br - ar) * k) << 16)
                | (Math.round(ag + (bg - ag) * k) << 8)
                | Math.round(ab + (bb - ab) * k);
    }
}
