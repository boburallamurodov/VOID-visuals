package dev.voidvisual.mixin;

import dev.voidvisual.core.ModuleManager;
import dev.voidvisual.modules.render.Freecam;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow protected abstract void setPos(double x, double y, double z);

    @Inject(method = "update", at = @At("TAIL"))
    private void vv$freecam(CallbackInfo ci) {
        Freecam f = ModuleManager.freecam;
        if (!f.enabled) return;
        float t = MinecraftClient.getInstance().getRenderTickCounter().getTickProgress(false);
        setPos(f.lx(t), f.ly(t), f.lz(t));
    }
}
