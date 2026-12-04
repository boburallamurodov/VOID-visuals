package dev.voidvisual.mixin;

import dev.voidvisual.core.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {
    @Inject(method = "getEntityInteractionRange", at = @At("RETURN"), cancellable = true)
    private void vv$reach(CallbackInfoReturnable<Double> cir) {
        if (ModuleManager.reach.enabled && (Object) this == MinecraftClient.getInstance().player) {
            cir.setReturnValue(Math.max(cir.getReturnValueD(), ModuleManager.reach.range()));
        }
    }
}
