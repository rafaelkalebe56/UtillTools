package br.com.rafa.utilstools.mixin;

import br.com.rafa.utilstools.modules.freecam.FreecamModule;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Replaces only the rendered camera transform while Freecam owns the camera entity. */
@Mixin(Camera.class)
public abstract class FreecamCameraMixin {
    @Shadow private boolean detached;
    @Shadow protected abstract void setPosition(double x, double y, double z);
    @Shadow protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "setup", at = @At("TAIL"))
    private void utilstools$applyFreecamTransform(Level level, Entity focusedEntity,
                                                   boolean thirdPerson, boolean inverseView,
                                                   float tickProgress, CallbackInfo ci) {
        if (!FreecamModule.isActive() || focusedEntity != FreecamModule.getCameraAnchor()) return;

        var position = FreecamModule.getRenderPosition(tickProgress);
        setPosition(position.x, position.y, position.z);
        setRotation(FreecamModule.getYaw(), FreecamModule.getPitch());
        // Treat this as a detached view even when the player's perspective is first-person.
        // This suppresses the first-person hand while the real player body remains in-world.
        detached = true;
    }
}
