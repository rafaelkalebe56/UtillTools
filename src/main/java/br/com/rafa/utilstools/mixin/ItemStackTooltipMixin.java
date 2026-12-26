package br.com.rafa.utilstools.mixin;

import br.com.rafa.utilstools.modules.shulkerpreview.ShulkerPreviewModule;
import br.com.rafa.utilstools.modules.shulkerpreview.ShulkerPreviewTooltipData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(ItemStack.class)
public abstract class ItemStackTooltipMixin {
    @Inject(method = "getTooltipImage", at = @At("HEAD"), cancellable = true)
    private void utilstools$provideShulkerPreview(CallbackInfoReturnable<Optional<TooltipComponent>> cir) {
        ItemStack stack = (ItemStack) (Object) this;
        if (!ShulkerPreviewModule.isShulkerBox(stack)) return;

        ItemContainerContents contents = stack.getOrDefault(
                DataComponents.CONTAINER, ItemContainerContents.EMPTY
        );
        cir.setReturnValue(Optional.of(new ShulkerPreviewTooltipData(contents)));
    }
}
