package dev.voidvisual.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.voidvisual.util.Colors;

public final class ColorSetting extends Setting {
    private int rgb;
    public float h, s, v;

    public ColorSetting(String name, int rgb) { super(name); set(rgb); }

    public int rgb() { return rgb; }
    public int argb() { return rgb | 0xFF000000; }

    public void set(int c) {
        rgb = c & 0xFFFFFF;
        float r = ((rgb >> 16) & 255) / 255f, g = ((rgb >> 8) & 255) / 255f, b = (rgb & 255) / 255f;
        float max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b)), d = max - min;
        v = max;
        s = max == 0 ? 0 : d / max;
        if (d != 0) {
            float hh;
            if (max == r) hh = ((g - b) / d) % 6f;
            else if (max == g) hh = (b - r) / d + 2f;
            else hh = (r - g) / d + 4f;
            h = hh / 6f;
            if (h < 0) h += 1f;
        }
    }

    public void setHsv(float h, float s, float v) {
        this.h = h; this.s = s; this.v = v;
        rgb = Colors.hsv(h, s, v) & 0xFFFFFF;
    }

    @Override public JsonElement save() { return new JsonPrimitive(String.format("#%06X", rgb)); }
    @Override public void load(JsonElement e) {
        String t = e.getAsString();
        if (t.startsWith("#")) t = t.substring(1);
        set(Integer.parseInt(t, 16));
    }
}
