package br.com.rafa.utilstools.mixin;

import br.com.rafa.utilstools.modules.freecam.FreecamModule;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Routes mouse look to the detached camera instead of rotating the real player. */
@Mixin(Entity.class)
public abstract class EntityTurnMixin {
    @Inject(method = "turn(DD)V", at = @At("HEAD"), cancellable = true)
    private void utilstools$routeLookToFreecam(double deltaYaw, double deltaPitch, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        if ((Object) this == client.player && FreecamModule.isActive()) {
            FreecamModule.rotate(deltaYaw, deltaPitch);
            ci.cancel();
        }
    }
}
