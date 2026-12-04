package dev.voidvisual.setting;

import com.google.gson.JsonElement;

import java.util.function.BooleanSupplier;

public abstract class Setting {
    public final String name;
    public BooleanSupplier visible = () -> true;
    public boolean hidden;

    protected Setting(String name) { this.name = name; }

    public abstract JsonElement save();
    public abstract void load(JsonElement e);
}
