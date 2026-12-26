package br.com.rafa.utilstools.mixin;

import br.com.rafa.utilstools.modules.freecam.FreecamModule;
import net.minecraft.client.renderer.ItemInHandRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hides only the first-person item/hand layer while the detached camera is active. */
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    @Inject(method = "renderHandsWithItems", at = @At("HEAD"), cancellable = true)
    private void utilstools$hideHandsDuringFreecam(CallbackInfo ci) {
        if (FreecamModule.isActive()) ci.cancel();
    }
}
