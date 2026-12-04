package dev.voidvisual.modules.hud;

import dev.voidvisual.core.Category;
import dev.voidvisual.core.Events;
import dev.voidvisual.core.Module;
import dev.voidvisual.setting.BoolSetting;
import dev.voidvisual.setting.ColorSetting;
import dev.voidvisual.setting.NumberSetting;
import dev.voidvisual.util.Anim;
import dev.voidvisual.util.Colors;
import dev.voidvisual.util.Draw;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;

/**
 * CS2-style hit marker: a square whose four sides each have a gap in the middle. It holds at the start
 * distance, then contracts toward the end size with ease-out while fading. Pure fills, time-based.
 */
public final class CritMarker extends Module {
    private final BoolSetting onlyCrit = add(new BoolSetting("Only on crit", true));
    private final ColorSetting critColor = add(new ColorSetting("Crit color", 0x8B5CF6));
    private final ColorSetting hitColor = add(new ColorSetting("Hit color", 0xE5E7EB));
    private final NumberSetting startDist = add(new NumberSetting("Start distance", 18, 6, 60, 1));
    private final NumberSetting size = add(new NumberSetting("Size (end half-width)", 5, 1, 30, 1));
    private final NumberSetting thickness = add(new NumberSetting("Thickness", 2, 1, 6, 1));
    private final NumberSetting gap = add(new NumberSetting("Gap", 6, 0, 30, 1));
    private final NumberSetting holdMs = add(new NumberSetting("Hold time (ms)", 80, 0, 500, 10));
    private final NumberSetting speed = add(new NumberSetting("Animation speed", 1.0, 0.3, 3.0, 0.1));
    private final BoolSetting fade = add(new BoolSetting("Fade out", true));

    private static final float DURATION_MS = 260f;
    private long startNs;
    private boolean active, crit;

    public CritMarker() {
        super("CritMarker", "CS2-style crosshair animation when you land a hit.", Category.HUD);
        hitColor.visible = () -> !onlyCrit.on();
        listen(Events.Attack.class, e -> {
            if (!(e.target instanceof LivingEntity)) return;
            if (onlyCrit.on() && !e.crit) return;
            crit = e.crit;
            startNs = System.nanoTime();
            active = true;
        });
        listen(Events.Hud.class, e -> draw(e.ctx));
    }

    private void draw(DrawContext c) {
        if (!active) return;
        float elapsed = (System.nanoTime() - startNs) / 1_000_000f;
        float hold = holdMs.f(), dur = DURATION_MS / speed.f();
        float t = elapsed < hold ? 0f : (elapsed - hold) / dur;
        if (t >= 1f) { active = false; return; }
        float e = Anim.outCubic(t);
        float d = startDist.f() + (size.f() - startDist.f()) * e;
        float alpha = fade.on() ? 1f - e : 1f;
        int col = Colors.alpha((crit ? critColor : hitColor).argb(), alpha);

        int T = thickness.i();
        int D = Math.max(T + 1, Math.round(d));
        int hg = Math.min(Math.round(gap.f() / 2f), D - 1);
        int cx = mc.getWindow().getScaledWidth() / 2, cy = mc.getWindow().getScaledHeight() / 2;
        int l = cx - D, r = cx + D, tp = cy - D, bt = cy + D;

        // horizontal sides (full width, split by the gap)
        Draw.rect(c, l, tp, cx - hg, tp + T, col);
        Draw.rect(c, cx + hg, tp, r, tp + T, col);
        Draw.rect(c, l, bt - T, cx - hg, bt, col);
        Draw.rect(c, cx + hg, bt - T, r, bt, col);
        // vertical sides, starting below/above the horizontal bars so corners never double-blend
        Draw.rect(c, l, tp + T, l + T, cy - hg, col);
        Draw.rect(c, l, cy + hg, l + T, bt - T, col);
        Draw.rect(c, r - T, tp + T, r, cy - hg, col);
        Draw.rect(c, r - T, cy + hg, r, bt - T, col);
    }
}
