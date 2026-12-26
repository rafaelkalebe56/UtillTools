package br.com.rafa.utilstools.modules.shulkerpreview;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.TooltipComponentCallback;
import net.minecraft.core.component.DataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.ShulkerBoxBlock;

/** Registers the Shulker preview while retaining the normal Minecraft tooltip flow. */
public final class ShulkerPreviewModule {
    private ShulkerPreviewModule() { }

    public static void initialize() {
        TooltipComponentCallback.EVENT.register(component ->
                component instanceof ShulkerPreviewTooltipData data
                        ? new ShulkerPreviewClientTooltip(data)
                        : null
        );

        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            if (!isShulkerBox(stack)) return;

            // The vanilla component lists a few item names as text. The preview replaces
            // those summary lines with one compact, localized occupied-slot count.
            lines.removeIf(ShulkerPreviewModule::isVanillaContentsSummary);

            ItemContainerContents contents = stack.getOrDefault(
                    DataComponents.CONTAINER, ItemContainerContents.EMPTY
            );
            long occupied = contents.nonEmptyStream().count();
            MutableComponent summary;
            if (occupied == 0) {
                summary = Component.translatable("tooltip.utilstools.shulker_preview.empty");
            } else {
                String key = occupied == 1
                        ? "tooltip.utilstools.shulker_preview.contains.one"
                        : "tooltip.utilstools.shulker_preview.contains.many";
                summary = Component.translatable(key, occupied);
            }
            lines.add(Math.min(1, lines.size()), summary.withStyle(ChatFormatting.GRAY));
        });
    }

    public static boolean isShulkerBox(ItemStack stack) {
        return stack.getItem() instanceof BlockItem blockItem
                && blockItem.getBlock() instanceof ShulkerBoxBlock;
    }

    private static boolean isVanillaContentsSummary(Component line) {
        if (!(line.getContents() instanceof TranslatableContents translated)) return false;
        String key = translated.getKey();
        return key.equals("container.shulkerBox.itemCount")
                || key.equals("container.shulkerBox.more")
                || key.equals("container.shulkerBox.unknownContents");
    }
}
