package dev.voidvisual.modules.combat;

import dev.voidvisual.core.Category;
import dev.voidvisual.core.Module;
import dev.voidvisual.setting.BoolSetting;
import dev.voidvisual.setting.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

public final class Hitboxes extends Module {
    private final NumberSetting expand = add(new NumberSetting("Expand", 0.3, 0.0, 1.0, 0.05));
    private final BoolSetting playersOnly = add(new BoolSetting("Players only", true));

    public Hitboxes() { super("Hitboxes", "Enlarges target hitboxes for crosshair targeting.", Category.COMBAT); }

    public float expand() { return expand.f(); }

    public boolean applies(Entity e) {
        return playersOnly.on() ? e instanceof PlayerEntity : e instanceof LivingEntity;
    }
}
