package br.com.rafa.utilstools.modules.shulkerpreview;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.component.ItemContainerContents;

/** Immutable tooltip payload backed by the Shulker stack's container component. */
public record ShulkerPreviewTooltipData(ItemContainerContents contents) implements TooltipComponent {
}
