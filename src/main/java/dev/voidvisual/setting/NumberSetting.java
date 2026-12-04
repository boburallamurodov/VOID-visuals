package dev.voidvisual.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class NumberSetting extends Setting {
    public final double min, max, step;
    private final int decimals;
    private double v;
    private double lastText = Double.NaN;
    private String text = "";

    public NumberSetting(String name, double def, double min, double max, double step) {
        super(name);
        this.min = min; this.max = max; this.step = step;
        this.decimals = step >= 1 ? 0 : step >= 0.1 ? 1 : step >= 0.01 ? 2 : 3;
        this.v = def;
    }

    public double d() { return v; }
    public float f() { return (float) v; }
    public int i() { return (int) Math.round(v); }

    public void set(double nv) {
        nv = Math.max(min, Math.min(max, nv));
        nv = Math.round((nv - min) / step) * step + min;
        nv = Math.round(nv * 1000.0) / 1000.0;
        v = Math.max(min, Math.min(max, nv));
    }

    public float norm() { return (float) ((v - min) / (max - min)); }

    public String text() {
        if (v != lastText) {
            lastText = v;
            if (decimals == 0) text = Integer.toString((int) Math.round(v));
            else {
                double p = Math.pow(10, decimals);
                text = Double.toString(Math.round(v * p) / p);
            }
        }
        return text;
    }

    @Override public JsonElement save() { return new JsonPrimitive(v); }
    @Override public void load(JsonElement e) { set(e.getAsDouble()); }
}
