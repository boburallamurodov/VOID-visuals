package dev.voidvisual.modules.hud;

import dev.voidvisual.util.Colors;
import dev.voidvisual.util.Draw;
import net.minecraft.client.gui.DrawContext;

/**
 * Shared look for HUD panels: soft shadow, 1px border, dark fill and a vertical accent gradient bar.
 * (Panel style taken from the first Void Visual build; the HudModule architecture stays yours.)
 */
public final class HudPanel {
    private HudPanel() {}

    public static void draw(DrawContext c, int w, int h, float a) {
        if (a >= 0.95f) Draw.shadow(c, 0, 0, w, h, 4);
        Draw.roundRect(c, 0, 0, w, h, 4, Colors.alpha(Colors.BORDER, a));
        Draw.roundRect(c, 1, 1, w - 1, h - 1, 3, Colors.alpha(0xFF171A23, 0.92f * a));
        Draw.roundGradient(c, 3, 4, 5, h - 4, 1, Colors.alpha(Colors.ACCENT, a), Colors.alpha(Colors.ACCENT2, a), Draw.ALL);
    }
}
