package dev.voidvisual.util;

public final class Colors {
    private Colors() {}

    public static final int BG = 0xFF0F1117, PANEL = 0xFF171A23, PANEL_HI = 0xFF1F2330, PANEL_LO = 0xFF12151D,
            BORDER = 0xFF262B3A, ACCENT = 0xFF8B5CF6, ACCENT2 = 0xFF22D3EE, TEXT = 0xFFE5E7EB, MUTED = 0xFF9CA3AF,
            DANGER = 0xFFEF4444, OK = 0xFF22C55E, TRACK = 0xFF2B3040;

    /** 0..100 percent -> red/yellow/green. */
    public static final int[] DURABILITY = new int[101];
    static {
        for (int i = 0; i <= 100; i++) {
            DURABILITY[i] = i < 50 ? lerp(0xFFEF4444, 0xFFFACC15, i / 50f) : lerp(0xFFFACC15, 0xFF22C55E, (i - 50) / 50f);
        }
    }

    public static int lerp(int a, int b, float t) {
        if (t <= 0) return a;
        if (t >= 1) return b;
        int a0 = a >>> 24, r0 = (a >> 16) & 255, g0 = (a >> 8) & 255, b0 = a & 255;
        int a1 = b >>> 24, r1 = (b >> 16) & 255, g1 = (b >> 8) & 255, b1 = b & 255;
        return ((int) (a0 + (a1 - a0) * t) << 24) | ((int) (r0 + (r1 - r0) * t) << 16)
                | ((int) (g0 + (g1 - g0) * t) << 8) | (int) (b0 + (b1 - b0) * t);
    }

    public static int alpha(int argb, float f) {
        int al = Math.max(0, Math.min(255, (int) ((argb >>> 24) * f)));
        return (al << 24) | (argb & 0xFFFFFF);
    }

    public static int hsv(float h, float s, float v) {
        float hh = (h - (float) Math.floor(h)) * 6f;
        int i = (int) hh;
        float f = hh - i, p = v * (1 - s), q = v * (1 - s * f), t = v * (1 - s * (1 - f));
        float r, g, b;
        switch (i % 6) {
            case 0 -> { r = v; g = t; b = p; }
            case 1 -> { r = q; g = v; b = p; }
            case 2 -> { r = p; g = v; b = t; }
            case 3 -> { r = p; g = q; b = v; }
            case 4 -> { r = t; g = p; b = v; }
            default -> { r = v; g = p; b = q; }
        }
        return 0xFF000000 | ((int) (r * 255 + 0.5f) << 16) | ((int) (g * 255 + 0.5f) << 8) | (int) (b * 255 + 0.5f);
    }
}
