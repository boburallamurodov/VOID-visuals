package dev.voidvisual;

import dev.voidvisual.core.ConfigManager;
import dev.voidvisual.core.Events;
import dev.voidvisual.core.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class VoidVisual implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("voidvisual");

    @Override
    public void onInitializeClient() {
        ConfigManager.init();
        ModuleManager.init();
        ConfigManager.load();

        ClientTickEvents.END_CLIENT_TICK.register(ModuleManager::tick);

        HudElementRegistry.addLast(Identifier.of("voidvisual", "overlay"), (ctx, tc) -> {
            Events.HUD.ctx = ctx;
            Events.HUD.tickProgress = tc.getTickProgress(false);
            Events.BUS.post(Events.HUD);
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (player instanceof ClientPlayerEntity) ModuleManager.attack(player, entity);
            return ActionResult.PASS;
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> ConfigManager.save());
        LOG.info("Void Visual loaded");
    }
}
