package dev.voidvisual.modules.hud;

import dev.voidvisual.core.Category;
import dev.voidvisual.core.Events;
import dev.voidvisual.core.Module;
import dev.voidvisual.setting.NumberSetting;
import net.minecraft.client.gui.DrawContext;
import org.joml.Matrix3x2fStack;

/** Draggable HUD element: position/scale/opacity are persisted settings (position hidden from the ClickGUI). */
public abstract class HudModule extends Module {
    public final NumberSetting x, y, scale, opacity;

    protected HudModule(String name, String desc, int dx, int dy) {
        super(name, desc, Category.HUD);
        x = add(new NumberSetting("X", dx, 0, 8000, 1));
        y = add(new NumberSetting("Y", dy, 0, 8000, 1));
        x.hidden = y.hidden = true;
        scale = add(new NumberSetting("Scale", 1.0, 0.5, 2.5, 0.05));
        opacity = add(new NumberSetting("Opacity %", 100, 20, 100, 5));
        listen(Events.Hud.class, e -> render(e.ctx));
    }

    public abstract int contentW();
    public abstract int contentH();
    protected abstract void draw(DrawContext c, float alpha);

    public int boundsW() { return Math.round(contentW() * scale.f()); }
    public int boundsH() { return Math.round(contentH() * scale.f()); }

    private void render(DrawContext c) {
        if (mc.player == null) return;
        int sw = mc.getWindow().getScaledWidth(), sh = mc.getWindow().getScaledHeight();
        float s = scale.f();
        double px = Math.max(0, Math.min(x.d(), sw - boundsW())), py = Math.max(0, Math.min(y.d(), sh - boundsH()));
        Matrix3x2fStack m = c.getMatrices();
        m.pushMatrix();
        m.translate((float) px, (float) py);
        m.scale(s, s);
        draw(c, opacity.f() / 100f);
        m.popMatrix();
    }
}
