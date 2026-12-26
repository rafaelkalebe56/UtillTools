package br.com.rafa.utilstools.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Removes only the normal damage camera bob/tilt; death camera rotation remains vanilla. */
@Mixin(GameRenderer.class)
public abstract class DamageCameraMixin {
    @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
    private void utilstools$removeDamageCameraTilt(PoseStack poseStack, float partialTick, CallbackInfo ci) {
        Entity cameraEntity = Minecraft.getInstance().getCameraEntity();
        if (cameraEntity instanceof LivingEntity living
                && !living.isDeadOrDying()
                && living.hurtTime > 0) {
            ci.cancel();
        }
    }
}
