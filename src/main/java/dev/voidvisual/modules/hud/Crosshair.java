package dev.voidvisual.modules.hud;

import dev.voidvisual.core.Category;
import dev.voidvisual.core.Events;
import dev.voidvisual.core.Module;
import dev.voidvisual.setting.BoolSetting;
import dev.voidvisual.setting.ColorSetting;
import dev.voidvisual.setting.ModeSetting;
import dev.voidvisual.setting.NumberSetting;
import dev.voidvisual.util.Colors;
import dev.voidvisual.util.SpreadModel;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.Vec3d;

/**
 * CS2-style dynamic crosshair. The four arms move apart ("bloom") when you jump, are in the air, move, land, hit
 * something or land a critical hit, then settle back. While a vanilla critical hit is available the crosshair is
 * tinted with the crit colour.
 *
 * <p><b>Extending it from other modules</b>
 * <pre>
 *   Crosshair.kick(6f);                                   // one-off bloom, fades by itself
 *   Crosshair.addSource((mc, p) -> myCondition ? 4f : 0f); // steady extra spread, polled every frame
 * </pre>
 */
public final class Crosshair extends Module {
    /** Steady extra spread (GUI pixels) contributed by another module. Called once per frame while enabled. */
    public interface SpreadSource {
        float spread(net.minecraft.client.MinecraftClient mc, ClientPlayerEntity player);
    }

    private static final List<SpreadSource> SOURCES = new ArrayList<>();
    private static Crosshair instance;

    public static void addSource(SpreadSource s) { SOURCES.add(s); }

    public static void kick(float pixels) {
        Crosshair c = instance;
        if (c != null && c.enabled) c.model.kick(pixels);
    }

    // --- look ---
    private final ModeSetting style = add(new ModeSetting("Style", "Cross", "Cross", "T", "Dot"));
    private final ColorSetting color = add(new ColorSetting("Color", 0x22D3EE));
    private final BoolSetting critTint = add(new BoolSetting("Crit tint", true));
    private final ColorSetting critColor = add(new ColorSetting("Crit color", 0x8B5CF6));
    private final NumberSetting length = add(new NumberSetting("Length", 5, 1, 24, 1));
    private final NumberSetting thickness = add(new NumberSetting("Thickness", 2, 1, 6, 1));
    private final NumberSetting gap = add(new NumberSetting("Gap", 3, 0, 20, 1));
    private final BoolSetting dot = add(new BoolSetting("Center dot", false));
    private final NumberSetting dotSize = add(new NumberSetting("Dot size", 2, 1, 5, 1));
    private final BoolSetting outline = add(new BoolSetting("Outline", true));
    private final NumberSetting opacity = add(new NumberSetting("Opacity %", 100, 20, 100, 5));
    private final BoolSetting hideVanilla = add(new BoolSetting("Hide vanilla crosshair", true));

    // --- dynamics ---
    private final BoolSetting onJump = add(new BoolSetting("Expand in air / on jump", true));
    private final NumberSetting jumpAmt = add(new NumberSetting("Jump spread", 7, 1, 20, 1));
    private final BoolSetting onMove = add(new BoolSetting("Expand when moving", true));
    private final NumberSetting moveAmt = add(new NumberSetting("Move spread", 3, 1, 15, 1));
    private final BoolSetting onLand = add(new BoolSetting("Expand on landing", true));
    private final NumberSetting hitAmt = add(new NumberSetting("Hit kick", 3, 0, 15, 1));
    private final NumberSetting critAmt = add(new NumberSetting("Crit kick", 9, 0, 20, 1));
    private final NumberSetting maxSpread = add(new NumberSetting("Max spread", 24, 6, 40, 1));
    private final NumberSetting recover = add(new NumberSetting("Recover speed", 8, 2, 20, 1));

    private final SpreadModel model = new SpreadModel();
    private long lastNs;
    private boolean wasOnGround = true;

    public Crosshair() {
        super("Crosshair", "CS2-style crosshair that expands on jump, movement and critical hits.", Category.HUD);
        instance = this;

        jumpAmt.visible = onJump::on;
        moveAmt.visible = onMove::on;
        critColor.visible = critTint::on;
        dotSize.visible = () -> dot.on() || style.index == 2;

        // Replace the vanilla crosshair element (no mixin needed); it is skipped only while this module is on.
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (ctx, tickCounter) -> {
            Crosshair c = instance;
            if (c != null && c.enabled && c.hideVanilla.on()) return;
            original.render(ctx, tickCounter);
        });

        listen(Events.Attack.class, e -> {
            if (!(e.target instanceof LivingEntity)) return;
            model.kick(e.crit ? critAmt.f() : hitAmt.f());
        });
        listen(Events.Hud.class, e -> draw(e.ctx));
    }

    @Override protected void onEnable() { model.reset(); lastNs = 0; }

    /** Same conditions vanilla uses for a critical hit, minus the target check. */
    private boolean critReady(ClientPlayerEntity p) {
        return p.getAttackCooldownProgress(0.5f) > 0.9f && p.fallDistance > 0 && !p.isOnGround() && !p.isClimbing()
                && !p.isTouchingWater() && !p.hasStatusEffect(StatusEffects.BLINDNESS) && !p.hasVehicle() && !p.isSprinting();
    }

    private void draw(DrawContext c) {
        ClientPlayerEntity p = mc.player;
        if (p == null || !mc.options.getPerspective().isFirstPerson()) return;

        long now = System.nanoTime();
        float dt = lastNs == 0 ? 0.016f : Math.min(0.1f, (now - lastNs) / 1e9f);
        lastNs = now;

        // jump = leaving the ground while moving upward
        Vec3d v = p.getVelocity();
        boolean ground = p.isOnGround();
        if (onJump.on() && wasOnGround && !ground && v.y > 0.1) model.kick(jumpAmt.f() * 0.6f);
        wasOnGround = ground;

        float extra = 0f;
        for (int i = 0; i < SOURCES.size(); i++) extra += SOURCES.get(i).spread(mc, p);

        model.airSpread = onJump.on() ? jumpAmt.f() : 0f;
        model.moveSpread = onMove.on() ? moveAmt.f() : 0f;
        model.max = maxSpread.f();
        model.fallRate = recover.f();
        float spread = model.update(dt, !ground, (float) Math.hypot(v.x, v.z), p.isSneaking(), extra,
                onLand.on() ? jumpAmt.f() * 0.5f : 0f);

        int sw = mc.getWindow().getScaledWidth(), sh = mc.getWindow().getScaledHeight();
        int cx = sw / 2, cy = sh / 2;
        float a = opacity.f() / 100f;
        int col = Colors.alpha((critTint.on() && critReady(p) ? critColor : color).argb(), a);
        int out = Colors.alpha(0xFF000000, 0.85f * a);

        int t = thickness.i(), len = length.i(), g = Math.round(gap.f() + spread);
        int lo = -(t / 2), hi = lo + t;   // thickness span around the centre
        boolean arms = style.index != 2;
        boolean drawDot = dot.on() || style.index == 2;
        int ds = dotSize.i(), dlo = -(ds / 2), dhi = dlo + ds;

        // Outline pass first (1px bigger), then the coloured pass, so arms never darken each other.
        for (int pass = outline.on() ? 0 : 1; pass < 2; pass++) {
            int color = pass == 0 ? out : col, o = pass == 0 ? 1 : 0;
            if (arms) {
                if (style.index != 1) c.fill(cx + lo - o, cy - g - len - o, cx + hi + o, cy - g + o, color); // top (not in T style)
                c.fill(cx + lo - o, cy + g - o, cx + hi + o, cy + g + len + o, color);                       // bottom
                c.fill(cx - g - len - o, cy + lo - o, cx - g + o, cy + hi + o, color);                       // left
                c.fill(cx + g - o, cy + lo - o, cx + g + len + o, cy + hi + o, color);                       // right
            }
            if (drawDot) c.fill(cx + dlo - o, cy + dlo - o, cx + dhi + o, cy + dhi + o, color);
        }
    }
}
