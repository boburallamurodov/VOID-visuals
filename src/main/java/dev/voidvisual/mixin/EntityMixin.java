package dev.voidvisual.mixin;

import dev.voidvisual.core.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {
    // Wallhack: vanilla glow outline is drawn through walls at zero extra cost.
    @Inject(method = "isGlowing", at = @At("HEAD"), cancellable = true)
    private void vv$glow(CallbackInfoReturnable<Boolean> cir) {
        if (ModuleManager.wallhack.enabled && ModuleManager.wallhack.shouldGlow((Entity) (Object) this)) cir.setReturnValue(true);
    }

    @Inject(method = "getTeamColorValue", at = @At("HEAD"), cancellable = true)
    private void vv$glowColor(CallbackInfoReturnable<Integer> cir) {
        if (!ModuleManager.wallhack.enabled) return;
        int c = ModuleManager.wallhack.color((Entity) (Object) this);
        if (c != -1) cir.setReturnValue(c);
    }

    // Hitboxes
    @Inject(method = "getTargetingMargin", at = @At("RETURN"), cancellable = true)
    private void vv$hitbox(CallbackInfoReturnable<Float> cir) {
        if (!ModuleManager.hitboxes.enabled) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!mc.isOnThread() || (Object) this == mc.player) return;
        if (ModuleManager.hitboxes.applies((Entity) (Object) this)) cir.setReturnValue(cir.getReturnValueF() + ModuleManager.hitboxes.expand());
    }

    // FPS Booster: distance-based entity culling
    @Inject(method = "shouldRender(DDD)Z", at = @At("HEAD"), cancellable = true)
    private void vv$cull(double cx, double cy, double cz, CallbackInfoReturnable<Boolean> cir) {
        if (ModuleManager.fps.enabled && ModuleManager.fps.cull((Entity) (Object) this, cx, cy, cz)) cir.setReturnValue(false);
    }
}
