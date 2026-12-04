package dev.voidvisual.ui;

import com.google.gson.JsonObject;
import dev.voidvisual.core.Category;
import dev.voidvisual.core.Module;
import dev.voidvisual.core.ModuleManager;
import dev.voidvisual.util.Anim;
import dev.voidvisual.util.Colors;
import dev.voidvisual.util.Draw;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

final class Panel {
    static final int W = 126, HEADER = 22;

    final Category cat;
    final List<ModuleButton> buttons = new ArrayList<>();
    int x = -1, y = 40;
    boolean open = true, hidden, dragging, placed;
    private final Anim openA = new Anim(1);
    private float scroll;
    private int dx, dy, bodyTop, bodyH, lastEnabled = -1;
    private String badge = "";

    Panel(Category cat) {
        this.cat = cat;
        for (Module m : ModuleManager.ALL) if (m.category == cat) buttons.add(new ModuleButton(m));
    }

    void loadState(JsonObject g) {
        if (!g.has(cat.name())) return;
        JsonObject o = g.getAsJsonObject(cat.name());
        x = o.get("x").getAsInt(); y = o.get("y").getAsInt(); open = o.get("open").getAsBoolean();
        placed = true;
    }

    void saveState(JsonObject g) {
        JsonObject o = new JsonObject();
        o.addProperty("x", x); o.addProperty("y", y); o.addProperty("open", open);
        g.add(cat.name(), o);
    }

    void render(DrawContext c, TextRenderer tr, int mx, int my, String q, int screenH) {
        int visible = 0, content = 0, en = 0;
        for (int i = 0; i < buttons.size(); i++) {
            ModuleButton b = buttons.get(i);
            if (b.m.enabled) en++;
            if (b.matches(q)) { visible++; content += b.height(); }
        }
        hidden = visible == 0;
        if (hidden) return;
        float oa = openA.to(open || !q.isEmpty() ? 1 : 0, 14);
        int full = Math.min(content, Math.max(80, screenH - y - HEADER - 14));
        bodyH = Math.round(full * oa);
        scroll = Math.max(0, Math.min(Math.max(0, content - full), scroll));
        int x2 = x + W, y2 = y + HEADER + bodyH + (bodyH > 0 ? 4 : 0);

        Draw.shadow(c, x, y, x2, y2, 6);
        Draw.roundRect(c, x, y, x2, y2, 6, Colors.PANEL);
        Draw.roundGradient(c, x, y, x2, y + HEADER, 6, 0xFF222740, 0xFF1A1E2D, bodyH > 0 ? Draw.TL | Draw.TR : Draw.ALL);
        Draw.hGradient(c, x + 6, y + HEADER - 2, x2 - 6, y + HEADER - 1, Colors.ACCENT, Colors.ACCENT2);
        c.drawText(tr, cat.label, x + 8, y + 7, Colors.TEXT, false);
        if (en != lastEnabled) { lastEnabled = en; badge = en + "/" + buttons.size(); }
        c.drawText(tr, badge, x2 - 8 - tr.getWidth(badge), y + 7, Colors.MUTED, false);

        bodyTop = y + HEADER;
        if (bodyH > 0) {
            boolean in = mx >= x && mx < x2 && my >= bodyTop && my < bodyTop + bodyH;
            int mmy = in ? my : -9999;
            c.enableScissor(x, bodyTop, x2, bodyTop + bodyH);
            int yy = bodyTop - Math.round(scroll);
            for (int i = 0; i < buttons.size(); i++) {
                ModuleButton b = buttons.get(i);
                if (b.matches(q)) yy += b.render(c, tr, x, yy, W, mx, mmy);
            }
            c.disableScissor();
            if (content > full) {
                int th = Math.max(12, full * full / content);
                int ty = bodyTop + Math.round((full - th) * (scroll / (content - full)));
                Draw.roundRect(c, x2 - 3, ty, x2 - 1, ty + th, 1, Colors.alpha(Colors.ACCENT, 0.7f));
            }
        }
    }

    boolean overHeader(double mx, double my) { return !hidden && mx >= x && mx < x + W && my >= y && my < y + HEADER; }
    boolean overBody(double mx, double my) { return !hidden && mx >= x && mx < x + W && my >= bodyTop && my < bodyTop + bodyH; }

    boolean click(double mx, double my, int btn, String q) {
        if (hidden) return false;
        if (overHeader(mx, my)) {
            if (btn == 0) { dragging = true; dx = (int) mx - x; dy = (int) my - y; }
            else if (btn == 1) open = !open;
            return true;
        }
        if (overBody(mx, my)) {
            for (int i = 0; i < buttons.size(); i++) {
                ModuleButton b = buttons.get(i);
                if (b.matches(q) && b.click(mx, my, btn)) return true;
            }
            return true;
        }
        return false;
    }

    void drag(double mx, double my) { if (dragging) { x = Math.max(0, (int) mx - dx); y = Math.max(0, (int) my - dy); } }
    void scroll(double amount) { scroll -= amount * 16; }
}
