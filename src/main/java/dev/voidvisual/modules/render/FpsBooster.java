package dev.voidvisual.modules.render;

import dev.voidvisual.core.Category;
import dev.voidvisual.core.Events;
import dev.voidvisual.core.Module;
import dev.voidvisual.setting.BoolSetting;
import dev.voidvisual.setting.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

public final class FpsBooster extends Module {
    private final BoolSetting particles = add(new BoolSetting("Reduce particles", true));
    private final NumberSetting keep = add(new NumberSetting("Particles kept %", 40, 0, 100, 5));
    private final NumberSetting particleDist = add(new NumberSetting("Particle distance", 24, 4, 64, 2));
    private final BoolSetting culling = add(new BoolSetting("Entity culling", true));
    private final NumberSetting mobDist = add(new NumberSetting("Mob distance", 64, 16, 128, 4));
    private final NumberSetting miscDist = add(new NumberSetting("Misc entity distance", 32, 8, 96, 4));
    private final BoolSetting auto = add(new BoolSetting("Auto render distance", false));
    private final NumberSetting targetFps = add(new NumberSetting("Target FPS", 90, 30, 240, 5));
    private final NumberSetting minDist = add(new NumberSetting("Min render distance", 6, 2, 16, 1));

    private int acc, ticks, cooldown, original = -1;

    public FpsBooster() {
        super("FPS Booster", "Cuts particles, culls far entities and can tune render distance.", Category.RENDER);
        keep.visible = particleDist.visible = particles::on;
        mobDist.visible = miscDist.visible = culling::on;
        targetFps.visible = minDist.visible = auto::on;
        listen(Events.Tick.class, e -> tick());
    }

    public boolean particleAllowed(double x, double y, double z) {
        if (!particles.on() || mc.player == null) return true;
        double dx = x - mc.player.getX(), dy = y - mc.player.getY(), dz = z - mc.player.getZ(), d = particleDist.d();
        if (dx * dx + dy * dy + dz * dz > d * d) return false;
        int k = keep.i();
        if (k >= 100) return true;
        acc += k;
        if (acc >= 100) { acc -= 100; return true; }
        return false;
    }

    public boolean cull(Entity e, double cx, double cy, double cz) {
        if (!culling.on() || e instanceof PlayerEntity) return false;
        double dx = e.getX() - cx, dy = e.getY() - cy, dz = e.getZ() - cz;
        double lim = e instanceof LivingEntity ? mobDist.d() : miscDist.d();
        return dx * dx + dy * dy + dz * dz > lim * lim;
    }

    private void tick() {
        if (!auto.on() || mc.options == null || mc.world == null) return;
        if (original < 0) original = mc.options.getViewDistance().getValue();
        if (cooldown > 0) { cooldown--; return; }
        if (++ticks < 20) return;
        ticks = 0;
        int fps = mc.getCurrentFps(), cur = mc.options.getViewDistance().getValue();
        if (fps < targetFps.i() - 10 && cur > minDist.i()) { mc.options.getViewDistance().setValue(cur - 1); cooldown = 80; }
        else if (fps > targetFps.i() + 40 && cur < original) { mc.options.getViewDistance().setValue(cur + 1); cooldown = 80; }
    }

    @Override protected void onDisable() {
        if (original > 0 && mc.options != null) mc.options.getViewDistance().setValue(original);
        original = -1;
    }
}
