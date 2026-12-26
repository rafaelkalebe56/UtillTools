package br.com.rafa.utilstools.mixin;

import br.com.rafa.utilstools.modules.brightness.BrightnessModule;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.joml.Vector3fc;

/**
 * Faz o lightmap do cliente ficar branco durante o Fullbright.
 * Sodium também amostra a textura de lightmap do Minecraft para as malhas de chunks;
 * este hook modifica apenas o parâmetro do lightmap, não o renderer de chunks.
 */
@Mixin(LightTexture.class)
public abstract class LightTextureMixin {
    /**
     * O primeiro putFloat da montagem do UBO é AmbientLightFactor.
     * Em 1.0, o shader do lightmap mistura todos os níveis de luz com AmbientColor branco,
     * produzindo o equivalente visual a luz máxima sem aplicar Visão Noturna.
     */
    @ModifyArg(
            method = "updateLightTexture(F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putFloat(F)Lcom/mojang/blaze3d/buffers/Std140Builder;",
                    ordinal = 0,
                    remap = false
            ),
            index = 0
    )
    private float utilstools$forceWhiteLightmap(float originalAmbientLight) {
        return BrightnessModule.isEnabled() ? 1.0F : originalAmbientLight;
    }

    /** Garante que efeitos transitórios de flash no End não tinjam o lightmap fullbright. */
    @ModifyArg(
            method = "updateLightTexture(F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/buffers/Std140Builder;putVec3(Lorg/joml/Vector3fc;)Lcom/mojang/blaze3d/buffers/Std140Builder;",
                    ordinal = 1,
                    remap = false
            ),
            index = 0
    )
    private Vector3fc utilstools$forceWhiteAmbientColor(Vector3fc originalAmbientColor) {
        return BrightnessModule.isEnabled() ? BrightnessModule.whiteAmbientColor() : originalAmbientColor;
    }
}
