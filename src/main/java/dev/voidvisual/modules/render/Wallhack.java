package dev.voidvisual.modules.render;

import dev.voidvisual.core.Category;
import dev.voidvisual.core.Module;
import dev.voidvisual.setting.BoolSetting;
import dev.voidvisual.setting.ColorSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;

/** Through-wall highlight using the vanilla glow outline pipeline (no extra draw calls). */
public final class Wallhack extends Module {
    private final BoolSetting players = add(new BoolSetting("Players", true));
    private final BoolSetting hostile = add(new BoolSetting("Hostile mobs", true));
    private final BoolSetting passive = add(new BoolSetting("Passive mobs", false));
    private final BoolSetting custom = add(new BoolSetting("Custom colors", true));
    private final ColorSetting playerC = add(new ColorSetting("Player color", 0x8B5CF6));
    private final ColorSetting hostileC = add(new ColorSetting("Hostile color", 0xEF4444));
    private final ColorSetting passiveC = add(new ColorSetting("Passive color", 0x22D3EE));

    public Wallhack() {
        super("Wallhack", "Highlights entities through walls with a glow outline.", Category.RENDER);
        playerC.visible = hostileC.visible = passiveC.visible = custom::on;
    }

    public boolean shouldGlow(Entity e) {
        if (!mc.isOnThread() || e == mc.player || !(e instanceof LivingEntity)) return false;
        if (e instanceof PlayerEntity) return players.on();
        if (e instanceof HostileEntity) return hostile.on();
        return passive.on();
    }

    /** RGB or -1 for "leave vanilla colour". */
    public int color(Entity e) {
        if (!custom.on() || !mc.isOnThread() || !shouldGlow(e)) return -1;
        if (e instanceof PlayerEntity) return playerC.rgb();
        if (e instanceof HostileEntity) return hostileC.rgb();
        return passiveC.rgb();
    }
}
