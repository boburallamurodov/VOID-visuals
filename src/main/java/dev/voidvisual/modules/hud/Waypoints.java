package dev.voidvisual.modules.hud;

import dev.voidvisual.core.Category;
import dev.voidvisual.core.Events;
import dev.voidvisual.core.Module;
import dev.voidvisual.setting.BoolSetting;
import dev.voidvisual.setting.NumberSetting;
import dev.voidvisual.ui.WaypointScreen;
import dev.voidvisual.util.Colors;
import dev.voidvisual.util.Draw;
import dev.voidvisual.util.Projector;
import net.minecraft.client.gui.DrawContext;

public final class Waypoints extends Module {
    public final WaypointStore store = new WaypointStore();

    private final BoolSetting beam = add(new BoolSetting("Beam", true));
    private final BoolSetting icon = add(new BoolSetting("Icon", true));
    private final BoolSetting showName = add(new BoolSetting("Name", true));
    private final BoolSetting showDist = add(new BoolSetting("Distance", true));
    private final BoolSetting arrows = add(new BoolSetting("Edge arrows", true));
    private final NumberSetting maxDist = add(new NumberSetting("Max distance (0 = off)", 0, 0, 20000, 50));
    private final NumberSetting opacity = add(new NumberSetting("Opacity %", 100, 20, 100, 5));
    private static final double[] BEAM_H = {256, 64, 16};

    public Waypoints() {
        super("Waypoints", "In-world markers with distance and off-screen arrows.", Category.HUD);
        action("Open manager", () -> mc.setScreen(new WaypointScreen(null)));
        // Waypoints are tracked even while the module is off so the manager always has data.
        Events.BUS.subscribe(Events.Tick.class, e -> { if (mc.world == null && store.list.isEmpty()) return; store.sync(mc); });
        listen(Events.Hud.class, e -> draw(e.ctx));
    }

    private void draw(DrawContext c) {
        if (!Projector.ready || store.list.isEmpty()) return;
        float a = opacity.f() / 100f;
        double md = maxDist.d();
        for (int i = 0; i < store.list.size(); i++) {
            Waypoint w = store.list.get(i);
            if (!w.enabled) continue;
            double wy = w.hasY ? w.y : Projector.camY;
            double dx = w.x - Projector.camX, dy = w.hasY ? w.y - Projector.camY : 0, dz = w.z - Projector.camZ;
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (md > 0 && dist > md) continue;
            int col = Colors.alpha(w.color | 0xFF000000, a);
            boolean front = Projector.project(w.x, wy, w.z);
            if (front && Projector.sx >= 0 && Projector.sx < Projector.sw && Projector.sy >= 0 && Projector.sy < Projector.sh) {
                drawMarker(c, w, (int) Projector.sx, (int) Projector.sy, (int) dist, col, a);
            } else if (arrows.on()) {
                drawArrow(c, w, (int) dist, col, a);
            }
        }
    }

    private void drawMarker(DrawContext c, Waypoint w, int x, int y, int dist, int col, float a) {
        if (beam.on() && w.hasY) {
            for (double h : BEAM_H) {
                if (Projector.project(w.x, w.y + h, w.z)) {
                    int top = Math.max(0, (int) Projector.sy);
                    if (top < y) c.fillGradient(x - 1, top, x + 1, y, Colors.alpha(col, 0f), Colors.alpha(col, 0.65f));
                    break;
                }
            }
        }
        int ty = y;
        if (icon.on()) {
            int dark = Colors.alpha(0xFF000000, 0.55f * a);
            Draw.triangle(c, x, y - 7, x - 6, y, x + 6, y, dark);
            Draw.triangle(c, x - 6, y, x + 6, y, x, y + 7, dark);
            Draw.triangle(c, x, y - 5, x - 4, y, x + 4, y, col);
            Draw.triangle(c, x - 4, y, x + 4, y, x, y + 5, col);
            ty = y + 10;
        }
        String s = w.label(dist, showName.on(), showDist.on());
        if (!s.isEmpty()) c.drawText(mc.textRenderer, s, x - mc.textRenderer.getWidth(s) / 2, ty, Colors.alpha(Colors.TEXT, a), true);
    }

    private void drawArrow(DrawContext c, Waypoint w, int dist, int col, float a) {
        double dx = Projector.xc, dy = -Projector.yc;
        double len = Math.sqrt(dx * dx + dy * dy);
        if (len < 1e-4) { dx = 0; dy = 1; len = 1; }
        dx /= len; dy /= len;
        int m = 20, hw = Projector.sw / 2 - m, hh = Projector.sh / 2 - m;
        double tx = Math.abs(dx) > 1e-6 ? hw / Math.abs(dx) : Double.MAX_VALUE;
        double ty = Math.abs(dy) > 1e-6 ? hh / Math.abs(dy) : Double.MAX_VALUE;
        double t = Math.min(tx, ty);
        float px = (float) (Projector.sw / 2 + dx * t), py = (float) (Projector.sh / 2 + dy * t);
        float nx = (float) dx, ny = (float) dy, qx = -ny, qy = nx;
        float bx = px - nx * 3, by = py - ny * 3;
        int dark = Colors.alpha(0xFF000000, 0.55f * a);
        Draw.triangle(c, px + nx * 9, py + ny * 9, bx + qx * 7, by + qy * 7, bx - qx * 7, by - qy * 7, dark);
        Draw.triangle(c, px + nx * 7, py + ny * 7, bx + qx * 5, by + qy * 5, bx - qx * 5, by - qy * 5, col);
        String s = w.label(dist, false, true);
        int sw = mc.textRenderer.getWidth(s);
        int sx = Math.max(2, Math.min(Projector.sw - sw - 2, (int) px - sw / 2));
        int sy = py < Projector.sh / 2f ? (int) py + 12 : (int) py - 20;
        c.drawText(mc.textRenderer, s, sx, sy, Colors.alpha(Colors.TEXT, a), true);
    }
}
