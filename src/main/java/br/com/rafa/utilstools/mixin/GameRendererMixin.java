package br.com.rafa.utilstools.mixin;

import br.com.rafa.utilstools.modules.zoom.ZoomModule;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void utilstools$applyZoom(Camera camera, float tickDelta, boolean changingFov,
                                      CallbackInfoReturnable<Float> cir) {
        double factor = ZoomModule.currentFactor();
        if (factor > 1.001D) cir.setReturnValue((float) (cir.getReturnValue() / factor));
    }
}
