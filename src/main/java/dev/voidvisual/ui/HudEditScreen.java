package dev.voidvisual.ui;

import dev.voidvisual.core.ConfigManager;
import dev.voidvisual.core.Module;
import dev.voidvisual.core.ModuleManager;
import dev.voidvisual.modules.hud.HudModule;
import dev.voidvisual.util.Colors;
import dev.voidvisual.util.Draw;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** HUD elements render underneath (normal HUD pass); this screen only draws frames and handles dragging. */
public final class HudEditScreen extends Screen {
    private HudModule sel, drag;
    private double ox, oy;

    public HudEditScreen() { super(Text.literal("HUD editor")); }

    @Override public boolean shouldPause() { return false; }
    @Override public void renderBackground(DrawContext c, int mx, int my, float d) { c.fill(0, 0, width, height, 0x66050608); }
    @Override public void close() { ConfigManager.save(); ClickGuiScreen.open(); }

    private HudModule at(double mx, double my) {
        HudModule hit = null;
        for (Module m : ModuleManager.ALL) {
            if (!(m instanceof HudModule h) || !h.enabled) continue;
            int x = (int) h.x.d(), y = (int) h.y.d();
            if (mx >= x && mx < x + h.boundsW() && my >= y && my < y + h.boundsH()) hit = h;
        }
        return hit;
    }

    @Override public void render(DrawContext c, int mx, int my, float delta) {
        renderBackground(c, mx, my, delta);
        boolean any = false;
        HudModule hover = at(mx, my);
        for (Module m : ModuleManager.ALL) {
            if (!(m instanceof HudModule h) || !h.enabled) continue;
            any = true;
            int x = (int) h.x.d(), y = (int) h.y.d(), w = h.boundsW(), hh = h.boundsH();
            int col = h == sel || h == drag ? Colors.ACCENT : h == hover ? Colors.ACCENT2 : Colors.alpha(Colors.MUTED, 0.6f);
            Draw.outline(c, x - 2, y - 2, x + w + 2, y + hh + 2, col);
            c.drawText(textRenderer, h.name, x - 2, y - 12, col, false);
        }
        String hint = any ? "Drag to move  |  Scroll: scale  |  Shift+Scroll: opacity  |  Esc: back"
                : "Enable HUD modules in the ClickGUI first  |  Esc: back";
        c.drawText(textRenderer, hint, (width - textRenderer.getWidth(hint)) / 2, 10, Colors.TEXT, true);
    }

    @Override public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return false;
        HudModule h = at(click.x(), click.y());
        sel = h; drag = h;
        if (h != null) { ox = click.x() - h.x.d(); oy = click.y() - h.y.d(); }
        return true;
    }

    @Override public boolean mouseDragged(Click click, double dx, double dy) {
        if (drag == null) return false;
        drag.x.set(Math.max(0, Math.min(width - drag.boundsW(), click.x() - ox)));
        drag.y.set(Math.max(0, Math.min(height - drag.boundsH(), click.y() - oy)));
        return true;
    }

    @Override public boolean mouseReleased(Click click) { drag = null; return true; }

    @Override public boolean mouseScrolled(double mx, double my, double h, double v) {
        HudModule t = at(mx, my);
        if (t == null) t = sel;
        if (t == null) return false;
                long hnd = client.getWindow().getHandle();
        boolean shift = org.lwjgl.glfw.GLFW.glfwGetKey(hnd, org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT_SHIFT) == org.lwjgl.glfw.GLFW.GLFW_PRESS
                || org.lwjgl.glfw.GLFW.glfwGetKey(hnd, org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT_SHIFT) == org.lwjgl.glfw.GLFW.GLFW_PRESS;
        if (shift) t.opacity.set(t.opacity.d() + v * 5);
        else t.scale.set(t.scale.d() + v * 0.1);
        return true;
    }
}
