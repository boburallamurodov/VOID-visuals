package dev.voidvisual.core;

import dev.voidvisual.modules.combat.*;
import dev.voidvisual.modules.hud.*;
import dev.voidvisual.modules.render.*;
import dev.voidvisual.ui.ClickGuiScreen;
import dev.voidvisual.util.Projector;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    private ModuleManager() {}

    public static final List<Module> ALL = new ArrayList<>();

    static {
        // Runs first on every HUD frame so overlays can rely on a ready projection.
        Events.BUS.subscribe(Events.Hud.class, e -> Projector.setup(MinecraftClient.getInstance(), e.tickProgress));
    }

    public static final Criticals criticals = reg(new Criticals());
    public static final Hitboxes hitboxes = reg(new Hitboxes());
    public static final Reach reach = reg(new Reach());
    public static final Velocity velocity = reg(new Velocity());
    public static final AutoArmor autoArmor = reg(new AutoArmor());
    public static final AutoTotem autoTotem = reg(new AutoTotem());

    public static final Fullbright fullbright = reg(new Fullbright());
    public static final Esp esp = reg(new Esp());
    public static final Wallhack wallhack = reg(new Wallhack());
    public static final ChestEsp chestEsp = reg(new ChestEsp());
    public static final Freecam freecam = reg(new Freecam());
    public static final FpsBooster fps = reg(new FpsBooster());

    public static final ArmorHud armorHud = reg(new ArmorHud());
    public static final Waypoints waypoints = reg(new Waypoints());
    public static final InfoHud infoHud = reg(new InfoHud());
    public static final CritMarker critMarker = reg(new CritMarker());
    public static final Crosshair crosshair = reg(new Crosshair());

    private static <T extends Module> T reg(T m) { ALL.add(m); return m; }

    /** Touching the class constructs every module. */
    public static void init() {}

    public static void tick(MinecraftClient mc) {
        Projector.tick(mc);
        long handle = mc.getWindow().getHandle();
        boolean idle = mc.currentScreen == null;

        boolean rs = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
        if (rs && !rsDown && idle) ClickGuiScreen.open();
        rsDown = rs;

        for (int i = 0; i < ALL.size(); i++) {
            Module m = ALL.get(i);
            if (m.key < 0) continue;
            boolean down = GLFW.glfwGetKey(handle, m.key) == GLFW.GLFW_PRESS;
            if (down && !m.wasDown && idle) m.toggle();
            m.wasDown = down;
        }
        Events.BUS.post(Events.TICK);
    }
    private static boolean rsDown;

    public static void attack(PlayerEntity p, Entity target) {
        Events.ATTACK.target = target;
        Events.ATTACK.crit = isCrit(p, target);
        Events.BUS.post(Events.ATTACK);
    }

    private static boolean isCrit(PlayerEntity p, Entity target) {
        if (!(target instanceof LivingEntity) || p.getAttackCooldownProgress(0.5f) <= 0.9f) return false;
        if (criticals.enabled && criticals.canCrit(p) && criticals.applies(target)) return true;
        return p.fallDistance > 0 && !p.isOnGround() && !p.isClimbing() && !p.isTouchingWater()
                && !p.hasStatusEffect(StatusEffects.BLINDNESS) && !p.hasVehicle() && !p.isSprinting();
    }
}
