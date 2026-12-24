package com.blackclient.mod.rendering;

/**
 * Lightweight frame-rate independent easing helpers for smooth UI transitions.
 */
public final class AnimationUtil {
    private AnimationUtil() {
    }

    public static float approach(float current, float target, float speed) {
        float diff = target - current;
        if (Math.abs(diff) < 0.002f) {
            return target;
        }
        return current + diff * Math.min(1f, Math.max(0f, speed));
    }

    public static float easeOutCubic(float t) {
        float clamped = Math.max(0f, Math.min(1f, t));
        float inv = 1f - clamped;
        return 1f - inv * inv * inv;
    }

    public static int lerpColor(int a, int b, float t) {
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
