package dev.voidvisual.modules.render;

import dev.voidvisual.core.Category;
import dev.voidvisual.core.Events;
import dev.voidvisual.core.Module;
import dev.voidvisual.setting.BoolSetting;
import dev.voidvisual.setting.ColorSetting;
import dev.voidvisual.setting.ModeSetting;
import dev.voidvisual.setting.NumberSetting;
import dev.voidvisual.util.Projector;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;

public final class Esp extends Module {
    private final BoolSetting players = add(new BoolSetting("Players", true));
    private final BoolSetting hostile = add(new BoolSetting("Hostile mobs", true));
    private final BoolSetting passive = add(new BoolSetting("Passive mobs", false));
    private final BoolSetting invisible = add(new BoolSetting("Invisible", true));
    private final ModeSetting mode = add(new ModeSetting("Mode", "Box", "Box", "Outline"));
    private final NumberSetting fill = add(new NumberSetting("Fill opacity %", 18, 0, 60, 1));
    private final NumberSetting dist = add(new NumberSetting("Distance", 128, 16, 256, 8));
    private final ColorSetting playerC = add(new ColorSetting("Player color", 0x8B5CF6));
    private final ColorSetting hostileC = add(new ColorSetting("Hostile color", 0xEF4444));
    private final ColorSetting passiveC = add(new ColorSetting("Passive color", 0x22D3EE));

    // Tick snapshot, interpolated at render time.
    private int n;
    private int[] id = new int[256], col = new int[256];
    private double[] ox = new double[256], oy = new double[256], oz = new double[256];
    private double[] nx = new double[256], ny = new double[256], nz = new double[256];
    private float[] hw = new float[256], hh = new float[256];

    public Esp() {
        super("ESP", "Boxes players and mobs through walls.", Category.RENDER);
        fill.visible = () -> mode.index == 0;
        listen(Events.Tick.class, e -> scan());
        listen(Events.Hud.class, e -> draw(e.ctx, e.tickProgress));
    }

    @Override protected void onDisable() { n = 0; }

    private void scan() {
        if (mc.world == null || mc.player == null) { n = 0; return; }
        int i = 0;
        for (Entity e : mc.world.getEntities()) {
            if (e == mc.player || !(e instanceof LivingEntity) || !e.isAlive()) continue;
            int c;
            if (e instanceof PlayerEntity) { if (!players.on()) continue; c = playerC.rgb(); }
            else if (e instanceof HostileEntity) { if (!hostile.on()) continue; c = hostileC.rgb(); }
            else { if (!passive.on()) continue; c = passiveC.rgb(); }
            if (!invisible.on() && e.isInvisible()) continue;
            if (i == id.length) grow();
            double x = e.getX(), y = e.getY(), z = e.getZ();
            if (id[i] == e.getId()) { ox[i] = nx[i]; oy[i] = ny[i]; oz[i] = nz[i]; }
            else { ox[i] = x; oy[i] = y; oz[i] = z; }
            id[i] = e.getId();
            nx[i] = x; ny[i] = y; nz[i] = z;
            hw[i] = e.getWidth() * 0.5f; hh[i] = e.getHeight();
            col[i] = c;
            i++;
        }
        n = i;
    }

    private void grow() {
        int l = id.length * 2;
        id = java.util.Arrays.copyOf(id, l); col = java.util.Arrays.copyOf(col, l);
        ox = java.util.Arrays.copyOf(ox, l); oy = java.util.Arrays.copyOf(oy, l); oz = java.util.Arrays.copyOf(oz, l);
        nx = java.util.Arrays.copyOf(nx, l); ny = java.util.Arrays.copyOf(ny, l); nz = java.util.Arrays.copyOf(nz, l);
        hw = java.util.Arrays.copyOf(hw, l); hh = java.util.Arrays.copyOf(hh, l);
    }

    private void draw(DrawContext c, float t) {
        if (!Projector.ready || n == 0) return;
        double max2 = dist.d() * dist.d();
        boolean filled = mode.index == 0;
        float fa = fill.f() / 100f;
        for (int i = 0; i < n; i++) {
            double x = ox[i] + (nx[i] - ox[i]) * t, y = oy[i] + (ny[i] - oy[i]) * t, z = oz[i] + (nz[i] - oz[i]) * t;
            double dx = x - Projector.camX, dy = y - Projector.camY, dz = z - Projector.camZ;
            if (dx * dx + dy * dy + dz * dz > max2) continue;
            float w = hw[i];
            BoxRenderer.draw(c, x - w, y, z - w, x + w, y + hh[i], z + w, col[i], filled, fa);
        }
    }
}
