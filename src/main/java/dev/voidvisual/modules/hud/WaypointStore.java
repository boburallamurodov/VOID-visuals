package dev.voidvisual.modules.hud;

import com.google.gson.*;
import dev.voidvisual.VoidVisual;
import dev.voidvisual.core.ConfigManager;
import net.minecraft.client.MinecraftClient;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Waypoints are stored per server (or singleplayer world) and dimension. */
public final class WaypointStore {
    public final List<Waypoint> list = new ArrayList<>();
    private String key;

    public String currentKey(MinecraftClient mc) {
        if (mc.world == null) return null;
        String srv = mc.getCurrentServerEntry() != null ? mc.getCurrentServerEntry().address
                : mc.getServer() != null ? "sp_" + mc.getServer().getSaveProperties().getLevelName() : "unknown";
        String dim = mc.world.getRegistryKey().getValue().getPath();
        return (srv + "__" + dim).replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    public void sync(MinecraftClient mc) {
        String k = currentKey(mc);
        if (java.util.Objects.equals(k, key)) return;
        if (key != null) save();
        list.clear();
        key = k;
        if (k != null) load();
    }

    private Path file() { return ConfigManager.dir.resolve("waypoints").resolve(key + ".json"); }

    private void load() {
        Path f = file();
        if (!Files.exists(f)) return;
        try (Reader r = Files.newBufferedReader(f)) {
            for (JsonElement e : JsonParser.parseReader(r).getAsJsonArray()) {
                JsonObject o = e.getAsJsonObject();
                boolean hasY = o.has("hasY") && o.get("hasY").getAsBoolean();
                Waypoint w = new Waypoint(o.get("name").getAsString(), o.get("x").getAsDouble(), hasY,
                        hasY ? o.get("y").getAsDouble() : 0, o.get("z").getAsDouble(), o.get("color").getAsInt());
                w.enabled = !o.has("enabled") || o.get("enabled").getAsBoolean();
                list.add(w);
            }
        } catch (Exception ex) {
            VoidVisual.LOG.error("waypoint load failed", ex);
        }
    }

    public void save() {
        if (key == null) return;
        JsonArray a = new JsonArray();
        for (Waypoint w : list) {
            JsonObject o = new JsonObject();
            o.addProperty("name", w.name); o.addProperty("x", w.x); o.addProperty("hasY", w.hasY);
            o.addProperty("y", w.y); o.addProperty("z", w.z); o.addProperty("color", w.color); o.addProperty("enabled", w.enabled);
            a.add(o);
        }
        try (Writer w = Files.newBufferedWriter(file())) {
            ConfigManager.GSON.toJson(a, w);
        } catch (Exception ex) {
            VoidVisual.LOG.error("waypoint save failed", ex);
        }
    }
}
