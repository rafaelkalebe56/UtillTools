package br.com.rafa.utilstools.mixin;

import br.com.rafa.utilstools.modules.chat.ChatAnimationModule;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Mantém o fade-in também quando o chat está aberto e aceita interação. */
@Mixin(targets = "net.minecraft.client.gui.components.ChatComponent$DrawingFocusedGraphicsAccess")
public abstract class ChatDrawingFocusedMixin {
    @ModifyVariable(
            method = "handleMessage(IFLnet/minecraft/util/FormattedCharSequence;)Z",
            at = @At("HEAD"),
            argsOnly = true
    )
    private float utilstools$fadeMessage(float opacity) {
        return ChatAnimationModule.applyFade(opacity);
    }

    @ModifyVariable(
            method = "fill(IIIII)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 4
    )
    private int utilstools$fadeBackground(int color) {
        return ChatAnimationModule.applyFadeColor(color);
    }

    @ModifyVariable(
            method = "handleTag(IIIIFLnet/minecraft/client/GuiMessageTag;)V",
            at = @At("HEAD"),
            argsOnly = true
    )
    private float utilstools$fadeTag(float opacity) {
        return ChatAnimationModule.applyFade(opacity);
    }
}
