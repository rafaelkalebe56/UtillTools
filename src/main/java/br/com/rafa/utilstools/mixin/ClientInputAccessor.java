package br.com.rafa.utilstools.mixin;

import net.minecraft.client.player.ClientInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Exposes the shared input fields declared by ClientInput to the Freecam hook. */
@Mixin(ClientInput.class)
public interface ClientInputAccessor {
    @Accessor("keyPresses")
    void utilstools$setKeyPresses(Input input);

    @Accessor("moveVector")
    void utilstools$setMoveVector(Vec2 moveVector);
}
