package dev.voidvisual.modules.combat;

import dev.voidvisual.core.Category;
import dev.voidvisual.core.Events;
import dev.voidvisual.core.Module;
import dev.voidvisual.setting.NumberSetting;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

public final class Velocity extends Module {
    private final NumberSetting horizontal = add(new NumberSetting("Horizontal %", 80, 0, 100, 1));
    private final NumberSetting vertical = add(new NumberSetting("Vertical %", 100, 0, 100, 1));
    private double ox, oy, oz;
    private boolean armed;

    public Velocity() {
        super("Velocity", "Scales knockback received from the server.", Category.COMBAT);
        listen(Events.Velocity.class, e -> {
            ClientPlayerEntity p = mc.player;
            if (p == null) return;
            if (!e.post) {
                Vec3d v = p.getVelocity();
                ox = v.x; oy = v.y; oz = v.z;
                armed = true;
            } else if (armed) {
                armed = false;
                Vec3d n = p.getVelocity();
                if (n.x == ox && n.y == oy && n.z == oz) return; // packet was for another entity
                double h = horizontal.d() / 100.0, v = vertical.d() / 100.0;
                p.setVelocity(ox + (n.x - ox) * h, oy + (n.y - oy) * v, oz + (n.z - oz) * h);
            }
        });
    }
}
