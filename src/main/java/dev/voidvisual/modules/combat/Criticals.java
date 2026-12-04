package dev.voidvisual.modules.combat;

import dev.voidvisual.core.Category;
import dev.voidvisual.core.Events;
import dev.voidvisual.core.Module;
import dev.voidvisual.setting.BoolSetting;
import dev.voidvisual.setting.ModeSetting;
import dev.voidvisual.setting.NumberSetting;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

/**
 * Turns ground hits into critical hits by sending a small "jump" as position packets right before the attack
 * packet. Works on players, hostile mobs and passive mobs (each can be switched off).
 *
 * <p>Why each check exists: the server only awards a crit when the attacker is falling, off the ground, not
 * climbing, not in water, not blind, not riding and <b>not sprinting</b>. So this module (a) refuses when the
 * server would refuse anyway, (b) tells the server you stopped sprinting before the hit and tells it again when
 * you resume, and (c) never sends a hop through a ceiling.
 */
public final class Criticals extends Module {
    private final ModeSetting mode = add(new ModeSetting("Mode", "Packet", "Packet", "MiniJump"));
    private final BoolSetting players = add(new BoolSetting("Players", true));
    private final BoolSetting hostile = add(new BoolSetting("Hostile mobs", true));
    private final BoolSetting passive = add(new BoolSetting("Passive mobs", true));
    private final BoolSetting stopSprint = add(new BoolSetting("Stop sprint on hit", true));
    private final BoolSetting needCooldown = add(new BoolSetting("Only when charged", true));
    private final NumberSetting charge = add(new NumberSetting("Charge %", 90, 50, 100, 5));
    private final NumberSetting minDelay = add(new NumberSetting("Min delay (ms)", 0, 0, 500, 10));

    private long last;
    private boolean resync;

    public Criticals() {
        super("Criticals", "Ground hits land as critical hits on players and mobs.", Category.COMBAT);
        charge.visible = needCooldown::on;

        listen(Events.Attack.class, e -> onAttack(e.target));

        // After a hit where we stopped sprinting: once the client sprints again, tell the server too.
        listen(Events.Tick.class, e -> {
            if (!resync) return;
            resync = false;
            ClientPlayerEntity p = mc.player;
            ClientPlayNetworkHandler h = mc.getNetworkHandler();
            if (p != null && h != null && p.isSprinting())
                h.sendPacket(new ClientCommandC2SPacket(p, ClientCommandC2SPacket.Mode.START_SPRINTING));
        });
    }

    @Override protected void onDisable() { resync = false; }

    /** Is this kind of target enabled in the settings? */
    public boolean applies(Entity target) {
        if (!(target instanceof LivingEntity) || target instanceof ArmorStandEntity) return false;
        if (target instanceof PlayerEntity) return players.on();
        if (target instanceof Monster) return hostile.on();
        return passive.on();
    }

    /**
     * Whether a hit right now would be a crit once this module has done its work. Kept with the old signature
     * because ModuleManager uses it to mark the attack event as a crit (crosshair / CritMarker).
     */
    public boolean canCrit(PlayerEntity p) {
        if (!p.isOnGround() || p.isTouchingWater() || p.isInLava() || p.isClimbing() || p.hasVehicle()) return false;
        if (p.hasStatusEffect(StatusEffects.BLINDNESS)) return false;
        if (p.getAbilities().flying) return false;
        if (p.isSprinting() && !stopSprint.on()) return false;
        if (needCooldown.on() && p.getAttackCooldownProgress(0.5f) < charge.f() / 100f) return false;
        return headroom(p);
    }

    /** The hop goes up to 0.12 blocks; make sure there is room so the server does not rubber-band us. */
    private boolean headroom(PlayerEntity p) {
        return mc.world == null || mc.world.isSpaceEmpty(p, p.getBoundingBox().offset(0, 0.12, 0));
    }

    private void onAttack(Entity target) {
        ClientPlayerEntity p = mc.player;
        ClientPlayNetworkHandler h = mc.getNetworkHandler();
        if (p == null || h == null || !applies(target) || !canCrit(p)) return;

        long now = System.currentTimeMillis();
        if (now - last < minDelay.i()) return;
        last = now;

        if (p.isSprinting()) { // canCrit() already guaranteed stopSprint is on
            p.setSprinting(false);
            h.sendPacket(new ClientCommandC2SPacket(p, ClientCommandC2SPacket.Mode.STOP_SPRINTING));
            resync = true;
        }

        double x = p.getX(), y = p.getY(), z = p.getZ();
        boolean hc = p.horizontalCollision;
        if (mode.index == 0) {
            send(h, x, y + 0.0625, z, hc);
            send(h, x, y, z, hc);
        } else {
            send(h, x, y + 0.11, z, hc);
            send(h, x, y + 0.1100013579, z, hc);
            send(h, x, y + 0.0000013579, z, hc);
        }
    }

    private static void send(ClientPlayNetworkHandler h, double x, double y, double z, boolean hc) {
        h.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y, z, false, hc));
    }
}
