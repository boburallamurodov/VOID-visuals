package dev.voidvisual.mixin;

import dev.voidvisual.core.Events;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {
    // HEAD also runs on the network thread before the main-thread hop; the TAIL only ever follows a main-thread HEAD.
    @Inject(method = "onEntityVelocityUpdate", at = @At("HEAD"))
    private void vv$velPre(CallbackInfo ci) {
        if (!MinecraftClient.getInstance().isOnThread()) return;
        Events.VELOCITY.post = false;
        Events.BUS.post(Events.VELOCITY);
    }

    @Inject(method = "onEntityVelocityUpdate", at = @At("TAIL"))
    private void vv$velPost(CallbackInfo ci) {
        Events.VELOCITY.post = true;
        Events.BUS.post(Events.VELOCITY);
    }
}
