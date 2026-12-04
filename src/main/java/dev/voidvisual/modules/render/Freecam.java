package dev.voidvisual.modules.render;

import dev.voidvisual.core.Category;
import dev.voidvisual.core.Events;
import dev.voidvisual.core.Module;
import dev.voidvisual.setting.NumberSetting;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.network.ClientPlayerEntity;

/** Detached camera. The player's movement input is swapped for an empty Input so the body stays put. */
public final class Freecam extends Module {
    private final NumberSetting speed = add(new NumberSetting("Speed", 1.0, 0.1, 5.0, 0.1));
    private double x, y, z, px, py, pz;

    public Freecam() {
        super("Freecam", "Detached camera; your player stays in place.", Category.RENDER);
        persistEnabled = false;
        listen(Events.Tick.class, e -> tick());
    }

    public double lx(float t) { return px + (x - px) * t; }
    public double ly(float t) { return py + (y - py) * t; }
    public double lz(float t) { return pz + (z - pz) * t; }

    @Override protected void onEnable() {
        ClientPlayerEntity p = mc.player;
        if (p == null) { enabled = false; return; }
        x = px = p.getX(); y = py = p.getEyeY(); z = pz = p.getZ();
    }

    @Override protected void onDisable() {
        ClientPlayerEntity p = mc.player;
        if (p != null) p.input = new KeyboardInput(mc.options);
    }

    private void tick() {
        ClientPlayerEntity p = mc.player;
        if (p == null) { enabled = false; return; }
        if (p.input instanceof KeyboardInput) p.input = new Input(); // also covers respawns
        px = x; py = y; pz = z;
        if (mc.currentScreen != null) return;
        double yaw = Math.toRadians(p.getYaw()), pitch = Math.toRadians(p.getPitch());
        double fx = -Math.sin(yaw) * Math.cos(pitch), fy = -Math.sin(pitch), fz = Math.cos(yaw) * Math.cos(pitch);
        double rx = -Math.cos(yaw), rz = -Math.sin(yaw);
        double f = (mc.options.forwardKey.isPressed() ? 1 : 0) - (mc.options.backKey.isPressed() ? 1 : 0);
        double s = (mc.options.rightKey.isPressed() ? 1 : 0) - (mc.options.leftKey.isPressed() ? 1 : 0);
        double u = (mc.options.jumpKey.isPressed() ? 1 : 0) - (mc.options.sneakKey.isPressed() ? 1 : 0);
        double mx = fx * f + rx * s, my = fy * f + u, mz = fz * f + rz * s;
        double len = Math.sqrt(mx * mx + my * my + mz * mz);
        if (len > 1) { mx /= len; my /= len; mz /= len; }
        double sp = speed.d();
        x += mx * sp; y += my * sp; z += mz * sp;
    }
}
