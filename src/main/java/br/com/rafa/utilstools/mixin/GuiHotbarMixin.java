package br.com.rafa.utilstools.mixin;

import br.com.rafa.utilstools.modules.hotbar.HotbarAnimationModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Gui.class)
public abstract class GuiHotbarMixin {
    /** Modifies only the X argument of the selection-sprite draw call. */
    @ModifyArg(
            method = "renderItemHotbar",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V",
                    ordinal = 1
            ),
            index = 2
    )
    private int utilstools$slideHotbarSelection(int x) {
        Minecraft client = Minecraft.getInstance();
        int selectedSlot = client.player == null ? 0 : client.player.getInventory().getSelectedSlot();
        return HotbarAnimationModule.adjustSelectionX(x, selectedSlot);
    }
}
