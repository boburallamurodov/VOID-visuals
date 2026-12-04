package dev.voidvisual.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class ModeSetting extends Setting {
    public final String[] modes;
    public int index;

    public ModeSetting(String name, String def, String... modes) {
        super(name);
        this.modes = modes;
        for (int i = 0; i < modes.length; i++) if (modes[i].equals(def)) index = i;
    }

    public String mode() { return modes[index]; }
    public void next() { index = (index + 1) % modes.length; }
    public void prev() { index = (index + modes.length - 1) % modes.length; }

    @Override public JsonElement save() { return new JsonPrimitive(modes[index]); }
    @Override public void load(JsonElement e) {
        String s = e.getAsString();
        for (int i = 0; i < modes.length; i++) if (modes[i].equals(s)) index = i;
    }
}
