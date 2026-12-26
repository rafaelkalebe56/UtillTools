package br.com.rafa.utilstools.mixin;

import br.com.rafa.utilstools.modules.chat.ChatAnimationModule;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin {
    @Unique
    private boolean utilstools$chatPosePushed;

    @Inject(
            method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V",
            at = @At("TAIL")
    )
    private void utilstools$onNewMessage(Component contents, MessageSignature signature,
                                         GuiMessageTag tag, CallbackInfo ci) {
        ChatAnimationModule.onNewMessage();
    }

    @Inject(
            method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;IIIZZ)V",
            at = @At("HEAD")
    )
    private void utilstools$animateChatIn(GuiGraphics graphics, Font font, int ticks,
                                          int mouseX, int mouseY, boolean chatIsFocused,
                                          boolean changeCursorOnInsertions, CallbackInfo ci) {
        utilstools$chatPosePushed = false;
        float offset = ChatAnimationModule.getOffsetY(chatIsFocused);
        if (offset > 0.0F) {
            graphics.pose().pushMatrix();
            graphics.pose().translate(0.0F, offset);
            utilstools$chatPosePushed = true;
        }
    }

    @Inject(
            method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;IIIZZ)V",
            at = @At("TAIL")
    )
    private void utilstools$animateChatOut(GuiGraphics graphics, Font font, int ticks,
                                           int mouseX, int mouseY, boolean chatIsFocused,
                                           boolean changeCursorOnInsertions, CallbackInfo ci) {
        if (utilstools$chatPosePushed) {
            graphics.pose().popMatrix();
            utilstools$chatPosePushed = false;
        }
    }
}
