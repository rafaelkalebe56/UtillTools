package br.com.rafa.utilstools.mixin;

import br.com.rafa.utilstools.modules.dynamiclights.DynamicLightsModule;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Adds client dynamic light to packed lightmap coordinates used by chunk and block rendering. */
@Mixin(LevelRenderer.class)
public abstract class DynamicLightLevelMixin {
    @Inject(
            method = "getLightColor(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;)I",
            at = @At("RETURN"),
            cancellable = true
    )
    private static void utilstools$applyDynamicLightToPosition(BlockAndTintGetter level, BlockPos pos,
                                                               CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(DynamicLightsModule.applyToPackedLight(pos, cir.getReturnValueI()));
    }

    @Inject(
            method = "getLightColor(Lnet/minecraft/client/renderer/LevelRenderer$BrightnessGetter;Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)I",
            at = @At("RETURN"),
            cancellable = true
    )
    private static void utilstools$applyDynamicLightToState(LevelRenderer.BrightnessGetter brightnessGetter,
                                                            BlockAndTintGetter level, BlockState state, BlockPos pos,
                                                            CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(DynamicLightsModule.applyToPackedLight(pos, cir.getReturnValueI()));
    }
}
