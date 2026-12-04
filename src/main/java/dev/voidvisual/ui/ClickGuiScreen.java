package dev.voidvisual.ui;

import com.google.gson.JsonObject;
import dev.voidvisual.core.Category;
import dev.voidvisual.core.ConfigManager;
import dev.voidvisual.util.Anim;
import dev.voidvisual.util.Colors;
import dev.voidvisual.util.Draw;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.joml.Matrix3x2fStack;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public final class ClickGuiScreen extends Screen {
    public static ClickGuiScreen INSTANCE;
    public Widgets.Bind binding;

    private final List<Panel> panels = new ArrayList<>();
    private final Anim open = new Anim(0);
    private String query = "", ql = "";
    private boolean closing, placed;

    public static void open() {
        if (INSTANCE == null) INSTANCE = new ClickGuiScreen();
        INSTANCE.closing = false;
        INSTANCE.open.v = 0;
        MinecraftClient.getInstance().setScreen(INSTANCE);
    }

    private ClickGuiScreen() {
        super(Text.literal("Void Visual"));
        for (Category c : Category.values()) {
            Panel p = new Panel(c);
            if (!p.buttons.isEmpty()) panels.add(p);
        }
    }

    public void writeState(JsonObject g) { for (Panel p : panels) if (p.x >= 0) p.saveState(g); }

    @Override protected void init() {
        if (placed) return;
        placed = true;
        int col = 0, x = 12;
        for (Panel p : panels) {
            p.loadState(ConfigManager.gui);
            if (!p.placed) {
                if (x + Panel.W > width - 8 && col > 0) { x = 12; col = 0; }
                p.x = x; p.y = 40;
                x += Panel.W + 10; col++;
            }
        }
    }

    @Override public boolean shouldPause() { return false; }
    @Override public void renderBackground(DrawContext c, int mx, int my, float delta) {}

    @Override public void close() {
        if (closing) return;
        closing = true;
        ConfigManager.save();
    }

    @Override public void tick() { if (closing && open.v <= 0.02f) { closing = false; client.setScreen(null); } }

    private float offset() { return (1f - Anim.outCubic(open.v)) * -14f; }

    // top bar geometry
    private int sbX() { return width / 2 - 100; }
    private boolean over(double mx, double my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }

    @Override public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        Anim.frame();
        open.to(closing ? 0 : 1, 14);
        c.fill(0, 0, width, height, (int) (150 * open.v) << 24 | 0x05060A);
        Matrix3x2fStack m = c.getMatrices();
        float off = offset();
        m.pushMatrix();
        m.translate(0, off);
        int my = Math.round(mouseY - off);
        ModuleButton.hovered = null;

        // search + shortcuts
        int sx = sbX();
        Draw.shadow(c, sx, 8, sx + 200, 28, 5);
        Draw.roundRect(c, sx, 8, sx + 200, 28, 5, Colors.PANEL);
        Draw.outline(c, sx + 1, 9, sx + 199, 27, Colors.alpha(Colors.ACCENT, 0.35f));
        boolean caret = (System.currentTimeMillis() / 500) % 2 == 0;
        if (query.isEmpty()) c.drawText(textRenderer, "Type to search modules...", sx + 8, 14, Colors.MUTED, false);
        else c.drawText(textRenderer, query + (caret ? "_" : ""), sx + 8, 14, Colors.TEXT, false);
        topButton(c, sx - 86, "HUD editor", mouseX, my);
        topButton(c, sx + 206, "Waypoints", mouseX, my);

        for (Panel p : panels) p.render(c, textRenderer, mouseX, my, ql, height);

        ModuleButton hb = ModuleButton.hovered;
        if (hb != null) {
            String d = hb.m.description;
            int tw = textRenderer.getWidth(d), tx = Math.min(mouseX + 10, width - tw - 14), ty = my + 14;
            Draw.shadow(c, tx, ty, tx + tw + 10, ty + 16, 4);
            Draw.roundRect(c, tx, ty, tx + tw + 10, ty + 16, 4, Colors.PANEL_HI);
            c.drawText(textRenderer, d, tx + 5, ty + 4, Colors.TEXT, false);
        }
        m.popMatrix();
    }

    private void topButton(DrawContext c, int x, String label, int mx, int my) {
        boolean h = over(mx, my, x, 8, 80, 20);
        Draw.roundRect(c, x, 8, x + 80, 28, 5, h ? Colors.ACCENT : Colors.PANEL);
        c.drawText(textRenderer, label, x + (80 - textRenderer.getWidth(label)) / 2, 14, Colors.TEXT, false);
    }

    @Override public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y() - offset();
        int btn = click.button();
        if (btn == 0 && over(mx, my, sbX() - 86, 8, 80, 20)) { ConfigManager.save(); client.setScreen(new HudEditScreen()); return true; }
        if (btn == 0 && over(mx, my, sbX() + 206, 8, 80, 20)) { client.setScreen(new WaypointScreen(this)); return true; }
        for (int i = panels.size() - 1; i >= 0; i--) {
            Panel p = panels.get(i);
            if (p.click(mx, my, btn, ql)) {
                if (p.overHeader(mx, my)) { panels.remove(i); panels.add(p); }
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override public boolean mouseDragged(Click click, double dx, double dy) {
        double mx = click.x(), my = click.y() - offset();
        if (Widget.dragging != null) { Widget.dragging.drag(mx, my); return true; }
        for (Panel p : panels) if (p.dragging) { p.drag(mx, my); return true; }
        return false;
    }

    @Override public boolean mouseReleased(Click click) {
        if (Widget.dragging != null) { Widget.dragging.release(); Widget.dragging = null; }
        for (Panel p : panels) p.dragging = false;
        return super.mouseReleased(click);
    }

    @Override public boolean mouseScrolled(double mx, double mouseY, double h, double v) {
        double my = mouseY - offset();
        for (int i = panels.size() - 1; i >= 0; i--) if (panels.get(i).overBody(mx, my)) { panels.get(i).scroll(v); return true; }
        return false;
    }

    @Override public boolean keyPressed(KeyInput input) {
        int key = input.key();
        if (binding != null) {
            binding.m.key = (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_BACKSPACE || key == GLFW.GLFW_KEY_DELETE) ? -1 : key;
            binding.listening = false;
            binding = null;
            return true;
        }
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT || key == GLFW.GLFW_KEY_ESCAPE) { close(); return true; }
        if (key == GLFW.GLFW_KEY_BACKSPACE && !query.isEmpty()) {
            query = query.substring(0, query.length() - 1);
            ql = query.toLowerCase();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override public boolean charTyped(CharInput input) {
        int cp = input.codepoint();
        if (binding != null || cp < 32 || !Character.isBmpCodePoint(cp) || query.length() >= 24) return false;
        query += (char) cp;
        ql = query.toLowerCase();
        return true;
    }
}
