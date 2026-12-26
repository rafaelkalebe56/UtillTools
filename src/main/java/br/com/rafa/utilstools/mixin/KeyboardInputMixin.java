package br.com.rafa.utilstools.mixin;

import br.com.rafa.utilstools.modules.freecam.FreecamModule;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps keyboard movement on the real player neutral while Freecam moves independently. */
@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void utilstools$freezePlayerMovement(CallbackInfo ci) {
        if (!FreecamModule.isActive()) return;
        ClientInputAccessor input = (ClientInputAccessor) this;
        input.utilstools$setKeyPresses(Input.EMPTY);
        input.utilstools$setMoveVector(Vec2.ZERO);
    }
}
