package dev.voidvisual.core;

import dev.voidvisual.setting.Setting;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public abstract class Module {
    protected static final MinecraftClient mc = MinecraftClient.getInstance();

    public final String name, description;
    public final Category category;
    public final List<Setting> settings = new ArrayList<>();
    public final List<String> actionNames = new ArrayList<>();
    public final List<Runnable> actions = new ArrayList<>();
    public int key = -1;
    public boolean enabled;
    public boolean persistEnabled = true;
    public boolean wasDown;

    protected Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    public void setEnabled(boolean v) {
        if (v == enabled) return;
        enabled = v;
        if (v) onEnable(); else onDisable();
    }

    public void toggle() { setEnabled(!enabled); }

    protected void onEnable() {}
    protected void onDisable() {}

    protected <T extends Setting> T add(T s) { settings.add(s); return s; }

    protected void action(String label, Runnable r) { actionNames.add(label); actions.add(r); }

    /** Subscribes a handler that only runs while the module is enabled. */
    protected <E> void listen(Class<E> type, Consumer<E> handler) {
        Events.BUS.subscribe(type, e -> { if (enabled) handler.accept(e); });
    }
}
