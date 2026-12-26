package br.com.rafa.utilstools.modules.shulkerpreview;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** Renders the Shulker's 27 slots inside the existing DarkGUIs Shulker panel. */
public final class ShulkerPreviewClientTooltip implements ClientTooltipComponent {
    private static final Identifier PANEL_TEXTURE = Identifier.fromNamespaceAndPath(
            "utilstools", "textures/gui/shulker_preview_panel.png"
    );
    private static final int SLOT_COUNT = 27;
    private static final int COLUMNS = 9;
    private static final int SLOT_SIZE = 18;
    private static final int PANEL_WIDTH = 176;
    private static final int PANEL_HEIGHT = 76;
    // Coordinates of the first slot in the top-left crop of the DarkGUIs texture.
    private static final int FIRST_SLOT_X = 7;
    private static final int FIRST_SLOT_Y = 17;

    private final ShulkerPreviewTooltipData data;

    public ShulkerPreviewClientTooltip(ShulkerPreviewTooltipData data) {
        this.data = data;
    }

    @Override
    public int getWidth(Font font) {
        return PANEL_WIDTH;
    }

    @Override
    public int getHeight(Font font) {
        return PANEL_HEIGHT;
    }

    @Override
    public void renderImage(Font font, int x, int y, int width, int height, GuiGraphics graphics) {
        // Reuse the Shulker container texture already themed by DarkGUIs.
        graphics.blit(RenderPipelines.GUI_TEXTURED, PANEL_TEXTURE,
                x, y, 0.0F, 0.0F, PANEL_WIDTH, PANEL_HEIGHT, PANEL_WIDTH, PANEL_HEIGHT);

        NonNullList<ItemStack> slots = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
        data.contents().copyInto(slots);

        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            ItemStack stack = slots.get(slot);
            if (stack.isEmpty()) continue;

            int slotX = x + FIRST_SLOT_X + (slot % COLUMNS) * SLOT_SIZE;
            int slotY = y + FIRST_SLOT_Y + (slot / COLUMNS) * SLOT_SIZE;
            graphics.renderItem(stack, slotX, slotY);
            graphics.renderItemDecorations(font, stack, slotX, slotY);
        }
    }
}
