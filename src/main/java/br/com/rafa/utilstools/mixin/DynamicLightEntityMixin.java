package br.com.rafa.utilstools.mixin;

import br.com.rafa.utilstools.modules.dynamiclights.DynamicLightsModule;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Applies render-frame-interpolated dynamic light to entity models. */
@Mixin(EntityRenderer.class)
public abstract class DynamicLightEntityMixin {
    @Inject(
            method = "getPackedLightCoords(Lnet/minecraft/world/entity/Entity;F)I",
            at = @At("RETURN"),
            cancellable = true
    )
    private void utilstools$applyDynamicLightToEntity(Entity entity, float partialTick,
                                                       CallbackInfoReturnable<Integer> cir) {
        Vec3 renderPosition = entity.getPosition(partialTick);
        cir.setReturnValue(DynamicLightsModule.applyToPackedLight(
                renderPosition.x, renderPosition.y, renderPosition.z, partialTick, cir.getReturnValueI()
        ));
    }
}
