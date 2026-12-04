package dev.voidvisual.ui;

import dev.voidvisual.core.Module;
import dev.voidvisual.setting.*;
import dev.voidvisual.util.Anim;
import dev.voidvisual.util.Colors;
import dev.voidvisual.util.Draw;
import dev.voidvisual.util.Keys;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

public final class Widgets {
    private Widgets() {}

    public static Widget create(Setting s) {
        if (s instanceof BoolSetting b) return new Bool(b);
        if (s instanceof NumberSetting n) return new Slider(n);
        if (s instanceof ModeSetting m) return new Mode(m);
        return new Color((ColorSetting) s);
    }

    public static final class Bool extends Widget {
        private final BoolSetting s; private final Anim a;
        Bool(BoolSetting s) { this.s = s; a = new Anim(s.on() ? 1 : 0); }
        @Override public boolean shown() { return s.visible.getAsBoolean(); }
        @Override public int height() { return 16; }
        @Override public void render(DrawContext c, TextRenderer tr, int mx, int my) {
            float t = a.to(s.on() ? 1 : 0, 16);
            c.drawText(tr, s.name, x, y + 4, hover(mx, my) ? Colors.TEXT : Colors.MUTED, false);
            int pw = 18, ph = 10, px = x + w - pw, py = y + 3;
            Draw.roundRect(c, px, py, px + pw, py + ph, 5, Colors.lerp(Colors.TRACK, Colors.ACCENT, t));
            int kx = px + 1 + Math.round((pw - ph) * t);
            Draw.roundRect(c, kx, py + 1, kx + 8, py + ph - 1, 4, 0xFFF3F4F6);
        }
        @Override public boolean click(double mx, double my, int btn) {
            if (btn == 0 && hover(mx, my)) { s.toggle(); return true; }
            return false;
        }
    }

    public static final class Slider extends Widget {
        private final NumberSetting s; private final Anim a;
        Slider(NumberSetting s) { this.s = s; a = new Anim(s.norm()); }
        @Override public boolean shown() { return !s.hidden && s.visible.getAsBoolean(); }
        @Override public int height() { return 23; }
        @Override public void render(DrawContext c, TextRenderer tr, int mx, int my) {
            float n = a.to(s.norm(), 22);
            c.drawText(tr, s.name, x, y + 2, hover(mx, my) || dragging == this ? Colors.TEXT : Colors.MUTED, false);
            String v = s.text();
            c.drawText(tr, v, x + w - tr.getWidth(v), y + 2, Colors.ACCENT2, false);
            int ty = y + 15, fw = Math.max(4, Math.round(w * n));
            Draw.roundRect(c, x, ty, x + w, ty + 4, 2, Colors.TRACK);
            Draw.roundRect(c, x, ty, x + fw, ty + 4, 2, Colors.ACCENT);
            Draw.roundRect(c, x + fw - 3, ty - 1, x + fw + 3, ty + 5, 3, dragging == this ? Colors.ACCENT2 : 0xFFF3F4F6);
        }
        private void update(double mx) { s.set(s.min + Math.max(0, Math.min(1, (mx - x) / w)) * (s.max - s.min)); }
        @Override public boolean click(double mx, double my, int btn) {
            if (btn == 0 && hover(mx, my)) { dragging = this; update(mx); return true; }
            return false;
        }
        @Override public void drag(double mx, double my) { update(mx); }
    }

    public static final class Mode extends Widget {
        private final ModeSetting s;
        Mode(ModeSetting s) { this.s = s; }
        @Override public boolean shown() { return s.visible.getAsBoolean(); }
        @Override public int height() { return 16; }
        @Override public void render(DrawContext c, TextRenderer tr, int mx, int my) {
            c.drawText(tr, s.name, x, y + 4, hover(mx, my) ? Colors.TEXT : Colors.MUTED, false);
            String v = s.mode();
            c.drawText(tr, v, x + w - tr.getWidth(v), y + 4, Colors.ACCENT2, false);
        }
        @Override public boolean click(double mx, double my, int btn) {
            if (!hover(mx, my)) return false;
            if (btn == 0) s.next(); else if (btn == 1) s.prev(); else return false;
            return true;
        }
    }

    public static final class Color extends Widget {
        private static final int PH = 60;
        private final ColorSetting s; private final Anim open = new Anim(0);
        private boolean expanded; private int mode; // 1 = SV box, 2 = hue bar
        Color(ColorSetting s) { this.s = s; }
        @Override public boolean shown() { return s.visible.getAsBoolean(); }
        @Override public int height() { return 16 + Math.round(PH * open.v); }
        private int svW() { return w - 16; }
        private int svY() { return y + 18; }
        @Override public void render(DrawContext c, TextRenderer tr, int mx, int my) {
            open.to(expanded ? 1 : 0, 16);
            c.drawText(tr, s.name, x, y + 4, Colors.MUTED, false);
            Draw.roundRect(c, x + w - 22, y + 3, x + w, y + 13, 3, Colors.BORDER);
            Draw.roundRect(c, x + w - 21, y + 4, x + w - 1, y + 12, 2, s.argb());
            if (open.v < 0.05f) return;
            c.enableScissor(x, y + 16, x + w, y + height());
            int sx = x, sy = svY(), sw = svW(), sh = 52;
            int cols = sw / 4;
            for (int i = 0; i < cols; i++)
                c.fillGradient(sx + i * 4, sy, sx + i * 4 + 4, sy + sh, Colors.hsv(s.h, (i + 0.5f) / cols, 1f), 0xFF000000);
            int hx = x + w - 11;
            for (int i = 0; i < 13; i++) c.fill(hx, sy + i * 4, hx + 10, sy + i * 4 + 4, Colors.hsv((i + 0.5f) / 13f, 1f, 1f));
            int mxp = sx + Math.round(s.s * (cols * 4 - 1)), myp = sy + Math.round((1 - s.v) * (sh - 1));
            Draw.outline(c, mxp - 2, myp - 2, mxp + 3, myp + 3, 0xFFFFFFFF);
            int hy = sy + Math.round(s.h * (sh - 1));
            c.fill(hx - 1, hy, hx + 11, hy + 1, 0xFFFFFFFF);
            c.disableScissor();
        }
        private void update(double mx, double my) {
            int sy = svY(), sh = 52;
            if (mode == 1) {
                float sat = (float) Math.max(0, Math.min(1, (mx - x) / (svW() / 4 * 4)));
                float val = 1f - (float) Math.max(0, Math.min(1, (my - sy) / sh));
                s.setHsv(s.h, sat, val);
            } else if (mode == 2) {
                s.setHsv((float) Math.max(0, Math.min(0.999, (my - sy) / sh)), s.s, s.v);
            }
        }
        @Override public boolean click(double mx, double my, int btn) {
            if (btn != 0 || !hover(mx, my)) return false;
            if (my < y + 16) { expanded = !expanded; return true; }
            if (open.v < 0.8f) return true;
            mode = mx < x + svW() ? 1 : mx >= x + w - 11 ? 2 : 0;
            if (mode != 0) { dragging = this; update(mx, my); }
            return true;
        }
        @Override public void drag(double mx, double my) { update(mx, my); }
    }

    public static final class Bind extends Widget {
        public final Module m; public boolean listening;
        private int cachedKey = -2; private String cache = "";
        Bind(Module m) { this.m = m; }
        @Override public int height() { return 16; }
        @Override public void render(DrawContext c, TextRenderer tr, int mx, int my) {
            if (cachedKey != m.key) { cachedKey = m.key; cache = Keys.name(m.key); }
            c.drawText(tr, "Keybind", x, y + 4, hover(mx, my) ? Colors.TEXT : Colors.MUTED, false);
            String v = listening ? "press a key..." : cache;
            int tw = tr.getWidth(v);
            Draw.roundRect(c, x + w - tw - 8, y + 2, x + w, y + 14, 3, listening ? Colors.ACCENT : Colors.PANEL_HI);
            c.drawText(tr, v, x + w - tw - 4, y + 4, Colors.TEXT, false);
        }
        @Override public boolean click(double mx, double my, int btn) {
            if (btn == 0 && hover(mx, my)) {
                listening = true;
                ClickGuiScreen.INSTANCE.binding = this;
                return true;
            }
            return false;
        }
    }

    public static final class Button extends Widget {
        private final String label; private final Runnable r;
        Button(String label, Runnable r) { this.label = label; this.r = r; }
        @Override public int height() { return 20; }
        @Override public void render(DrawContext c, TextRenderer tr, int mx, int my) {
            Draw.roundRect(c, x, y + 2, x + w, y + 18, 4, hover(mx, my) ? Colors.ACCENT : Colors.PANEL_HI);
            c.drawText(tr, label, x + (w - tr.getWidth(label)) / 2, y + 6, Colors.TEXT, false);
        }
        @Override public boolean click(double mx, double my, int btn) {
            if (btn == 0 && hover(mx, my)) { r.run(); return true; }
            return false;
        }
    }
}
