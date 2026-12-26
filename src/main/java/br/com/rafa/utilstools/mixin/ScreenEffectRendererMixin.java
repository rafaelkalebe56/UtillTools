package br.com.rafa.utilstools.mixin;

import br.com.rafa.utilstools.config.UtilsConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Altera apenas o overlay 2D de fogo da tela; não toca iluminação, névoa ou chunks. */
@Mixin(ScreenEffectRenderer.class)
public abstract class ScreenEffectRendererMixin {
    @Inject(method = "renderFire", at = @At("HEAD"))
    private static void utilstools$lowerFireStart(PoseStack poseStack, MultiBufferSource buffers,
                                                  TextureAtlasSprite sprite, CallbackInfo ci) {
        UtilsConfig.Fire config = UtilsConfig.INSTANCE.fire;
        if (!config.enabled) return;
        poseStack.pushPose();
        float heightScale = Math.max(0.65F, Math.min(1.0F, config.heightScale));
        // Vanilla fire quads span y=-0.8..0.2 after their internal -0.3 translation.
        // Scale around the lower edge, not around the screen center, to keep fire visible.
        float bottomAnchorCompensation = (heightScale - 1.0F) * 0.8F;
        poseStack.translate(0.0D, bottomAnchorCompensation + config.verticalOffset, 0.0D);
        poseStack.scale(1.0F, heightScale, 1.0F);
    }

    @Inject(method = "renderFire", at = @At("RETURN"))
    private static void utilstools$lowerFireEnd(PoseStack poseStack, MultiBufferSource buffers,
                                                TextureAtlasSprite sprite, CallbackInfo ci) {
        if (UtilsConfig.INSTANCE.fire.enabled) poseStack.popPose();
    }
}
