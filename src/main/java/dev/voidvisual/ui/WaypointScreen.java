package dev.voidvisual.ui;

import dev.voidvisual.core.ModuleManager;
import dev.voidvisual.modules.hud.Waypoint;
import dev.voidvisual.modules.hud.WaypointStore;
import dev.voidvisual.util.Colors;
import dev.voidvisual.util.Draw;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Waypoint manager: add, edit, delete, toggle. Everything is saved per world/server+dimension. */
public final class WaypointScreen extends Screen {
    private static final int W = 380, ROW = 22;
    private static final int[] PRESETS = {0x8B5CF6, 0x22D3EE, 0xEF4444, 0xF97316, 0xFACC15, 0x22C55E, 0xEC4899, 0x3B82F6, 0xE5E7EB, 0x14B8A6};

    private final Screen parent;
    private final WaypointStore store = ModuleManager.waypoints.store;
    private final TextBox name = new TextBox("Name", false, 24), bx = new TextBox("X", true, 9),
            by = new TextBox("Y (optional)", true, 6), bz = new TextBox("Z", true, 9);
    private final TextBox[] boxes = {name, bx, by, bz};
    private int color = PRESETS[0];
    private Waypoint editing;
    private String error = "";
    private float scroll;
    private int x0;

    public WaypointScreen(Screen parent) { super(Text.literal("Waypoints")); this.parent = parent; }

    @Override protected void init() {
        x0 = (width - W) / 2;
        if (client.player != null && bx.text.isEmpty() && bz.text.isEmpty()) {
            bx.text = Integer.toString((int) Math.floor(client.player.getX()));
            bz.text = Integer.toString((int) Math.floor(client.player.getZ()));
        }
    }

    @Override public boolean shouldPause() { return false; }
    @Override public void renderBackground(DrawContext c, int mx, int my, float d) { c.fill(0, 0, width, height, 0x99050608); }
    @Override public void close() { store.save(); client.setScreen(parent); }

    private int top() { return Math.max(10, (height - 320) / 2); }
    private int listTop() { return top() + 98; }
    private int listH() { return Math.min(210, height - listTop() - 14); }
    private int rowY(int i) { return listTop() - Math.round(scroll) + i * ROW; }

    private void layout() {
        int y = top() + 30, x = x0 + 10;
        name.set(x, y, 124); bx.set(x + 132, y, 70); by.set(x + 210, y, 62); bz.set(x + 280, y, 80);
    }

    @Override public void render(DrawContext c, int mx, int my, float delta) {
        renderBackground(c, mx, my, delta);
        layout();
        int t = top(), h = listTop() + listH() - t + 8;
        Draw.shadow(c, x0, t, x0 + W, t + h, 8);
        Draw.roundRect(c, x0, t, x0 + W, t + h, 8, Colors.PANEL);
        Draw.roundGradient(c, x0, t, x0 + W, t + 24, 8, 0xFF222740, 0xFF1A1E2D, Draw.TL | Draw.TR);
        Draw.hGradient(c, x0 + 8, t + 22, x0 + W - 8, t + 23, Colors.ACCENT, Colors.ACCENT2);
        c.drawText(textRenderer, editing != null ? "Edit waypoint" : "Waypoints", x0 + 10, t + 8, Colors.TEXT, false);
        String cl = "Esc: back";
        c.drawText(textRenderer, cl, x0 + W - 10 - textRenderer.getWidth(cl), t + 8, Colors.MUTED, false);

        for (TextBox b : boxes) b.render(c, textRenderer);

        int sy = t + 56;
        for (int i = 0; i < PRESETS.length; i++) {
            int sx = x0 + 10 + i * 20;
            Draw.roundRect(c, sx, sy, sx + 16, sy + 16, 4, PRESETS[i] == color ? 0xFFFFFFFF : Colors.BORDER);
            Draw.roundRect(c, sx + 1, sy + 1, sx + 15, sy + 15, 3, PRESETS[i] | 0xFF000000);
        }
        int bxp = x0 + W - 10 - 96;
        button(c, bxp, sy - 1, 96, 18, editing != null ? "Save changes" : "Add waypoint", mx, my, true);
        if (editing != null) button(c, bxp - 62, sy - 1, 56, 18, "Cancel", mx, my, false);
        if (!error.isEmpty()) c.drawText(textRenderer, error, x0 + 10, sy + 22, Colors.DANGER, false);
        else c.drawText(textRenderer, "Prefilled with your position. Y is optional.", x0 + 10, sy + 22, Colors.MUTED, false);

        int lt = listTop(), lh = listH();
        int max = Math.max(0, store.list.size() * ROW - lh);
        scroll = Math.max(0, Math.min(max, scroll));
        c.enableScissor(x0, lt, x0 + W, lt + lh);
        if (store.list.isEmpty()) c.drawText(textRenderer, "No waypoints in this world/dimension yet.", x0 + 10, lt + 6, Colors.MUTED, false);
        for (int i = 0; i < store.list.size(); i++) {
            Waypoint w = store.list.get(i);
            int ry = rowY(i);
            if (ry + ROW < lt || ry > lt + lh) continue;
            boolean hov = mx >= x0 && mx < x0 + W && my >= ry && my < ry + ROW;
            if (hov) Draw.roundRect(c, x0 + 6, ry, x0 + W - 6, ry + ROW - 2, 4, Colors.PANEL_HI);
            Draw.roundRect(c, x0 + 12, ry + 5, x0 + 22, ry + 15, 3, (w.enabled ? w.color : 0x444444) | 0xFF000000);
            c.drawText(textRenderer, w.name, x0 + 28, ry + 5, w.enabled ? Colors.TEXT : Colors.MUTED, false);
            c.drawText(textRenderer, w.coords(), x0 + 150, ry + 5, Colors.MUTED, false);
            small(c, x0 + W - 12 - 28, ry + 2, "Del", mx, my, Colors.DANGER);
            small(c, x0 + W - 12 - 60, ry + 2, "Edit", mx, my, Colors.ACCENT2);
            small(c, x0 + W - 12 - 92, ry + 2, w.enabled ? "On" : "Off", mx, my, w.enabled ? Colors.OK : Colors.MUTED);
        }
        c.disableScissor();
    }

    private void button(DrawContext c, int x, int y, int w, int h, String s, int mx, int my, boolean primary) {
        boolean hov = mx >= x && mx < x + w && my >= y && my < y + h;
        Draw.roundRect(c, x, y, x + w, y + h, 4, hov ? Colors.ACCENT2 : primary ? Colors.ACCENT : Colors.PANEL_HI);
        c.drawText(textRenderer, s, x + (w - textRenderer.getWidth(s)) / 2, y + 5, Colors.TEXT, false);
    }

    private void small(DrawContext c, int x, int y, String s, int mx, int my, int col) {
        boolean hov = mx >= x && mx < x + 28 && my >= y && my < y + 16;
        Draw.roundRect(c, x, y, x + 28, y + 16, 3, hov ? Colors.alpha(col, 0.35f) : Colors.PANEL_LO);
        c.drawText(textRenderer, s, x + (28 - textRenderer.getWidth(s)) / 2, y + 4, col, false);
    }

    private boolean in(double mx, double my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }

    @Override public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        if (click.button() != 0) return false;
        boolean hitBox = false;
        for (TextBox b : boxes) hitBox |= b.click(mx, my);
        if (hitBox) return true;
        int sy = top() + 56;
        for (int i = 0; i < PRESETS.length; i++) if (in(mx, my, x0 + 10 + i * 20, sy, 16, 16)) { color = PRESETS[i]; return true; }
        int bxp = x0 + W - 10 - 96;
        if (in(mx, my, bxp, sy - 1, 96, 18)) { submit(); return true; }
        if (editing != null && in(mx, my, bxp - 62, sy - 1, 56, 18)) { clearForm(); return true; }
        int lt = listTop();
        if (my >= lt && my < lt + listH()) {
            for (int i = 0; i < store.list.size(); i++) {
                int ry = rowY(i);
                if (my < ry || my >= ry + ROW) continue;
                Waypoint w = store.list.get(i);
                if (in(mx, my, x0 + W - 40, ry + 2, 28, 16)) { store.list.remove(i); if (editing == w) clearForm(); store.save(); }
                else if (in(mx, my, x0 + W - 72, ry + 2, 28, 16)) beginEdit(w);
                else if (in(mx, my, x0 + W - 104, ry + 2, 28, 16)) { w.enabled = !w.enabled; store.save(); }
                return true;
            }
        }
        return false;
    }

    private void beginEdit(Waypoint w) {
        editing = w;
        name.text = w.name;
        bx.text = Long.toString((long) Math.floor(w.x));
        by.text = w.hasY ? Long.toString((long) Math.floor(w.y)) : "";
        bz.text = Long.toString((long) Math.floor(w.z));
        color = w.color;
        error = "";
    }

    private void clearForm() {
        editing = null; name.text = ""; by.text = ""; error = "";
        if (client.player != null) {
            bx.text = Integer.toString((int) Math.floor(client.player.getX()));
            bz.text = Integer.toString((int) Math.floor(client.player.getZ()));
        }
    }

    private void submit() {
        double x, z, y = 0;
        boolean hasY = !by.text.isEmpty();
        try {
            x = Double.parseDouble(bx.text);
            z = Double.parseDouble(bz.text);
            if (hasY) y = Double.parseDouble(by.text);
        } catch (NumberFormatException e) { error = "X and Z are required numbers (Y optional)."; return; }
        String n = name.text.isBlank() ? "Waypoint " + (store.list.size() + 1) : name.text.trim();
        if (editing != null) {
            editing.name = n; editing.x = x; editing.z = z; editing.hasY = hasY; editing.y = y; editing.color = color;
            editing.invalidate();
        } else {
            store.list.add(new Waypoint(n, x, hasY, y, z, color));
        }
        store.save();
        clearForm();
    }

    @Override public boolean mouseScrolled(double mx, double my, double h, double v) { scroll -= v * 16; return true; }

    @Override public boolean keyPressed(KeyInput input) {
        int key = input.key();
        TextBox f = null;
        int fi = -1;
        for (int i = 0; i < boxes.length; i++) if (boxes[i].focused) { f = boxes[i]; fi = i; }
        if (f != null) {
            if (key == GLFW.GLFW_KEY_BACKSPACE) { f.back(); return true; }
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) { submit(); return true; }
            if (key == GLFW.GLFW_KEY_TAB) { f.focused = false; boxes[(fi + 1) % boxes.length].focused = true; return true; }
            if (key == GLFW.GLFW_KEY_V && (input.modifiers() & GLFW.GLFW_MOD_CONTROL) != 0) {
                f.paste(GLFW.glfwGetClipboardString(client.getWindow().getHandle()));
                return true;
            }
            if (key == GLFW.GLFW_KEY_ESCAPE) { f.focused = false; return true; }
        }
        return super.keyPressed(input);
    }

    @Override public boolean charTyped(CharInput input) {
        for (TextBox b : boxes) if (b.focused) { b.type(input.codepoint()); return true; }
        return false;
    }
}
