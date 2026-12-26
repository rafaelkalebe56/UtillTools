package br.com.rafa.utilstools.mixin;

import br.com.rafa.utilstools.modules.zoom.ZoomModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Shadow @Final private Minecraft minecraft;
    @Shadow private double accumulatedDX;
    @Shadow private double accumulatedDY;

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void utilstools$useWheelForZoom(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (minecraft.screen == null && ZoomModule.isKeyHeld()) {
            ZoomModule.onScroll(vertical);
            ci.cancel();
        }
    }

    /** Scales real cursor movement before vanilla converts it into player yaw/pitch. */
    @Inject(method = "handleAccumulatedMovement", at = @At("HEAD"))
    private void utilstools$reduceLookSensitivityWhileZooming(CallbackInfo ci) {
        if (minecraft.screen != null) return;

        double multiplier = ZoomModule.sensitivityMultiplier();
        if (multiplier != 1.0D) {
            accumulatedDX *= multiplier;
            accumulatedDY *= multiplier;
        }
    }
}
