package dev.voidvisual.core;

import com.google.gson.*;
import dev.voidvisual.VoidVisual;
import dev.voidvisual.setting.Setting;
import dev.voidvisual.ui.ClickGuiScreen;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private ConfigManager() {}

    public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static Path dir;
    public static JsonObject gui = new JsonObject();

    public static void init() {
        dir = FabricLoader.getInstance().getConfigDir().resolve("voidvisual");
        try { Files.createDirectories(dir.resolve("waypoints")); } catch (IOException e) { VoidVisual.LOG.error("config dir", e); }
    }

    public static void load() {
        Path f = dir.resolve("config.json");
        if (!Files.exists(f)) return;
        try (Reader r = Files.newBufferedReader(f)) {
            JsonObject root = JsonParser.parseReader(r).getAsJsonObject();
            if (root.has("gui")) gui = root.getAsJsonObject("gui");
            JsonObject mods = root.has("modules") ? root.getAsJsonObject("modules") : new JsonObject();
            for (Module m : ModuleManager.ALL) {
                if (!mods.has(m.name)) continue;
                JsonObject o = mods.getAsJsonObject(m.name);
                if (o.has("key")) m.key = o.get("key").getAsInt();
                if (o.has("settings")) {
                    JsonObject so = o.getAsJsonObject("settings");
                    for (Setting s : m.settings) {
                        JsonElement e = so.get(s.name);
                        if (e == null) continue;
                        try { s.load(e); } catch (Exception ex) { VoidVisual.LOG.warn("bad setting {}.{}", m.name, s.name); }
                    }
                }
                if (m.persistEnabled && o.has("enabled") && o.get("enabled").getAsBoolean()) m.enabled = true; // onEnable hooks run lazily via tick
            }
        } catch (Exception e) {
            VoidVisual.LOG.error("config load failed", e);
        }
    }

    public static void save() {
        if (dir == null) return;
        JsonObject root = new JsonObject(), mods = new JsonObject();
        for (Module m : ModuleManager.ALL) {
            JsonObject o = new JsonObject(), so = new JsonObject();
            o.addProperty("enabled", m.persistEnabled && m.enabled);
            o.addProperty("key", m.key);
            for (Setting s : m.settings) so.add(s.name, s.save());
            o.add("settings", so);
            mods.add(m.name, o);
        }
        if (ClickGuiScreen.INSTANCE != null) ClickGuiScreen.INSTANCE.writeState(gui);
        root.add("gui", gui);
        root.add("modules", mods);
        try (Writer w = Files.newBufferedWriter(dir.resolve("config.json"))) {
            GSON.toJson(root, w);
        } catch (IOException e) {
            VoidVisual.LOG.error("config save failed", e);
        }
    }
}
