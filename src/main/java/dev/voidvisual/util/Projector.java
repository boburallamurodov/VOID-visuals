package dev.voidvisual.util;

import dev.voidvisual.core.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

/**
 * World->screen projection done in plain math so overlays (ESP, waypoints) can be drawn
 * through walls with DrawContext. Camera = player's interpolated eye (or Freecam).
 * Zero allocations: all state is static primitives.
 */
public final class Projector {
    private Projector() {}

    private static double px, py, pz, cx0, cy0, cz0;
    private static boolean init;

    public static boolean ready;
    public static double camX, camY, camZ;
    public static double sx, sy;                // last projected screen point
    public static double xc, yc, zc;            // last camera-space coords (valid even when behind)
    private static double rx, rz, ux, uy, uz, fx, fy, fz, tanHalf, aspect;
    public static int sw, sh;

    public static void tick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null) { init = false; return; }
        double x = p.getX(), y = p.getEyeY(), z = p.getZ();
        if (!init) { px = x; py = y; pz = z; init = true; }
        else { px = cx0; py = cy0; pz = cz0; }
        cx0 = x; cy0 = y; cz0 = z;
    }

    public static void setup(MinecraftClient mc, float t) {
        ready = false;
        ClientPlayerEntity p = mc.player;
        if (p == null || !init) return;
        if (ModuleManager.freecam.enabled) {
            camX = ModuleManager.freecam.lx(t); camY = ModuleManager.freecam.ly(t); camZ = ModuleManager.freecam.lz(t);
        } else {
            if (!mc.options.getPerspective().isFirstPerson()) return;
            camX = px + (cx0 - px) * t; camY = py + (cy0 - py) * t; camZ = pz + (cz0 - pz) * t;
        }
        double yaw = Math.toRadians(p.getYaw(t)), pitch = Math.toRadians(p.getPitch(t));
        double sy_ = Math.sin(yaw), cy_ = Math.cos(yaw), sp = Math.sin(pitch), cp = Math.cos(pitch);
        fx = -sy_ * cp; fy = -sp; fz = cy_ * cp;
        rx = -cy_; rz = -sy_;
        // up = right x forward (right.y = 0)
        ux = -rz * fy; uy = rz * fx - rx * fz; uz = rx * fy;
        sw = mc.getWindow().getScaledWidth();
        sh = mc.getWindow().getScaledHeight();
        aspect = (double) sw / sh;
        tanHalf = Math.tan(Math.toRadians(mc.options.getFov().getValue()) * 0.5);
        ready = true;
    }

    /** Returns true when the point is in front of the camera; sx/sy then hold scaled-GUI coords. */
    public static boolean project(double x, double y, double z) {
        double dx = x - camX, dy = y - camY, dz = z - camZ;
        zc = dx * fx + dy * fy + dz * fz;
        xc = dx * rx + dz * rz;
        yc = dx * ux + dy * uy + dz * uz;
        if (zc < 0.05) return false;
        sx = sw * 0.5 + (xc / zc) / (tanHalf * aspect) * sw * 0.5;
        sy = sh * 0.5 - (yc / zc) / tanHalf * sh * 0.5;
        return true;
    }
}
