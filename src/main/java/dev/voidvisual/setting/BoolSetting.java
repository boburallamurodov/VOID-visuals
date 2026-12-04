package dev.voidvisual.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class BoolSetting extends Setting {
    private boolean v;
    public BoolSetting(String name, boolean def) { super(name); v = def; }
    public boolean on() { return v; }
    public void set(boolean b) { v = b; }
    public void toggle() { v = !v; }
    @Override public JsonElement save() { return new JsonPrimitive(v); }
    @Override public void load(JsonElement e) { v = e.getAsBoolean(); }
}
