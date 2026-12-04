package dev.voidvisual.util;

import net.minecraft.client.gui.DrawContext;

/** DrawContext helpers built only from fills so everything batches into the GUI render pass. */
public final class Draw {
    private Draw() {}

    public static final int TL = 1, TR = 2, BL = 4, BR = 8, ALL = 15;
    private static final int[][] INSET = new int[10][];
    static {
        for (int r = 1; r < 10; r++) {
            INSET[r] = new int[r];
            for (int i = 0; i < r; i++) {
                double dy = r - i - 0.5;
                INSET[r][i] = r - (int) Math.round(Math.sqrt(r * r - dy * dy));
            }
        }
    }

    public static void roundRect(DrawContext c, int x1, int y1, int x2, int y2, int r, int color, int mask) {
        r = Math.min(Math.min(r, 9), Math.min(x2 - x1, y2 - y1) / 2);
        if (r <= 0 || mask == 0) { c.fill(x1, y1, x2, y2, color); return; }
        c.fill(x1, y1 + r, x2, y2 - r, color);
        int[] in = INSET[r];
        for (int i = 0; i < r; i++) {
            int lt = (mask & TL) != 0 ? in[i] : 0, rt = (mask & TR) != 0 ? in[i] : 0;
            int lb = (mask & BL) != 0 ? in[i] : 0, rb = (mask & BR) != 0 ? in[i] : 0;
            c.fill(x1 + lt, y1 + i, x2 - rt, y1 + i + 1, color);
            c.fill(x1 + lb, y2 - i - 1, x2 - rb, y2 - i, color);
        }
    }

    public static void roundRect(DrawContext c, int x1, int y1, int x2, int y2, int r, int color) {
        roundRect(c, x1, y1, x2, y2, r, color, ALL);
    }

    public static void roundGradient(DrawContext c, int x1, int y1, int x2, int y2, int r, int top, int bottom, int mask) {
        int h = y2 - y1;
        r = Math.min(Math.min(r, 9), Math.min(x2 - x1, h) / 2);
        if (r <= 0 || mask == 0) { c.fillGradient(x1, y1, x2, y2, top, bottom); return; }
        c.fillGradient(x1, y1 + r, x2, y2 - r, Colors.lerp(top, bottom, (float) r / h), Colors.lerp(top, bottom, (float) (h - r) / h));
        int[] in = INSET[r];
        for (int i = 0; i < r; i++) {
            int lt = (mask & TL) != 0 ? in[i] : 0, rt = (mask & TR) != 0 ? in[i] : 0;
            int lb = (mask & BL) != 0 ? in[i] : 0, rb = (mask & BR) != 0 ? in[i] : 0;
            c.fill(x1 + lt, y1 + i, x2 - rt, y1 + i + 1, Colors.lerp(top, bottom, (i + 0.5f) / h));
            c.fill(x1 + lb, y2 - i - 1, x2 - rb, y2 - i, Colors.lerp(top, bottom, (h - i - 0.5f) / h));
        }
    }

    /** Soft shadow: three stacked low-alpha rounded rects. */
    public static void shadow(DrawContext c, int x1, int y1, int x2, int y2, int r) {
        for (int k = 3; k >= 1; k--) roundRect(c, x1 - k, y1 - k + 2, x2 + k, y2 + k + 2, Math.min(9, r + k), 0x14000000, ALL);
    }

    public static void rect(DrawContext c, int x1, int y1, int x2, int y2, int color) {
        if (x2 > x1 && y2 > y1) c.fill(x1, y1, x2, y2, color);
    }

    public static void outline(DrawContext c, int x1, int y1, int x2, int y2, int color) {
        c.fill(x1, y1, x2, y1 + 1, color);
        c.fill(x1, y2 - 1, x2, y2, color);
        c.fill(x1, y1 + 1, x1 + 1, y2 - 1, color);
        c.fill(x2 - 1, y1 + 1, x2, y2 - 1, color);
    }

    public static void hGradient(DrawContext c, int x1, int y1, int x2, int y2, int c1, int c2) {
        int w = x2 - x1;
        for (int x = x1; x < x2; x += 6) c.fill(x, y1, Math.min(x + 6, x2), y2, Colors.lerp(c1, c2, (x - x1) / (float) w));
    }

    /** 1px line built from horizontal/vertical runs (cost = minor-axis length). */
    public static void line(DrawContext c, int x0, int y0, int x1, int y1, int color) {
        int dx = Math.abs(x1 - x0), dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1;
        if (dx >= dy) {
            if (dy == 0) { c.fill(Math.min(x0, x1), y0, Math.max(x0, x1) + 1, y0 + 1, color); return; }
            for (int r = 0; r <= dy; r++) {
                int a = (int) Math.round(Math.max(0, (r - 0.5) * dx / dy)), b = (int) Math.round(Math.min(dx, (r + 0.5) * dx / dy));
                int xa = x0 + sx * a, xb = x0 + sx * b;
                int yy = y0 + sy * r;
                c.fill(Math.min(xa, xb), yy, Math.max(xa, xb) + 1, yy + 1, color);
            }
        } else {
            if (dx == 0) { c.fill(x0, Math.min(y0, y1), x0 + 1, Math.max(y0, y1) + 1, color); return; }
            for (int r = 0; r <= dx; r++) {
                int a = (int) Math.round(Math.max(0, (r - 0.5) * dy / dx)), b = (int) Math.round(Math.min(dy, (r + 0.5) * dy / dx));
                int ya = y0 + sy * a, yb = y0 + sy * b;
                int xx = x0 + sx * r;
                c.fill(xx, Math.min(ya, yb), xx + 1, Math.max(ya, yb) + 1, color);
            }
        }
    }

    private static float lo, hi;
    private static void edge(float ax, float ay, float bx, float by, float yc) {
        if ((yc < ay) == (yc < by)) return;
        float x = ax + (yc - ay) * (bx - ax) / (by - ay);
        if (x < lo) lo = x;
        if (x > hi) hi = x;
    }

    public static void triangle(DrawContext c, float x1, float y1, float x2, float y2, float x3, float y3, int color) {
        int minY = (int) Math.floor(Math.min(y1, Math.min(y2, y3))), maxY = (int) Math.ceil(Math.max(y1, Math.max(y2, y3)));
        for (int y = minY; y < maxY; y++) {
            float yc = y + 0.5f;
            lo = Float.MAX_VALUE; hi = -Float.MAX_VALUE;
            edge(x1, y1, x2, y2, yc); edge(x2, y2, x3, y3, yc); edge(x3, y3, x1, y1, yc);
            if (hi >= lo) {
                int a = Math.round(lo), b = Math.round(hi);
                c.fill(a, y, Math.max(b, a + 1), y + 1, color);
            }
        }
    }
}
