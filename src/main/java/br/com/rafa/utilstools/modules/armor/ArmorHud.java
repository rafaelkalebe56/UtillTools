package br.com.rafa.utilstools.modules.armor;

import br.com.rafa.utilstools.config.UtilsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** HUD de durabilidade: quatro peças de armadura e somente a mão secundária. */
public final class ArmorHud {
    private static final int SLOT_COUNT = 5;
    private static int visibleCount;
    private static final String[] VALUE_TEXT = new String[SLOT_COUNT];
    private static final int[] VALUE = new int[SLOT_COUNT];
    private static final int[] COLOR = new int[SLOT_COUNT];
    private static final ItemStack[] STACKS = new ItemStack[SLOT_COUNT];

    private ArmorHud() { }

    public static void initialize() {
        for (int i = 0; i < SLOT_COUNT; i++) {
            VALUE[i] = Integer.MIN_VALUE;
            VALUE_TEXT[i] = "";
            STACKS[i] = ItemStack.EMPTY;
        }
    }

    public static void tick(Minecraft client) {
        if (client.player != null) refreshAll(client.player);
    }

    private static void refreshAll(Player player) {
        UtilsConfig.Armor config = UtilsConfig.INSTANCE.armor;
        STACKS[0] = player.getItemBySlot(EquipmentSlot.HEAD);
        STACKS[1] = player.getItemBySlot(EquipmentSlot.CHEST);
        STACKS[2] = player.getItemBySlot(EquipmentSlot.LEGS);
        STACKS[3] = player.getItemBySlot(EquipmentSlot.FEET);
        STACKS[4] = player.getOffhandItem();

        for (int i = 0; i < SLOT_COUNT; i++) {
            if (i == 4 && !config.showOffHand) {
                refresh(i, ItemStack.EMPTY);
            } else {
                refresh(i, STACKS[i]);
            }
        }

        visibleCount = 0;
        for (int value : VALUE) {
            if (value >= 0) visibleCount++;
        }
    }

    private static void refresh(int index, ItemStack stack) {
        if (stack.isEmpty() || !stack.isDamageableItem()) {
            VALUE[index] = -1;
            VALUE_TEXT[index] = "";
            COLOR[index] = 0;
            return;
        }

        int remaining = stack.getMaxDamage() - stack.getDamageValue();
        if (VALUE[index] != remaining) {
            VALUE[index] = remaining;
            VALUE_TEXT[index] = Integer.toString(remaining);
        }
        double ratio = (double) remaining / (double) stack.getMaxDamage();
        UtilsConfig.Armor config = UtilsConfig.INSTANCE.armor;
        COLOR[index] = ratio < config.redThreshold ? config.redColor
                : ratio <= config.yellowThreshold ? config.yellowColor : config.whiteColor;
    }

    public static void render(GuiGraphics graphics, net.minecraft.client.DeltaTracker deltaTracker) {
        UtilsConfig.Armor config = UtilsConfig.INSTANCE.armor;
        if (!config.enabled) return;

        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.options.hideGui) return;

        // Equipment and durability cache is refreshed once per client tick.
        // Re-reading all five slots for every rendered frame did not improve visible accuracy.
        int row = 0;
        int xIcon = graphics.guiWidth() - 20;
        int xTextRight = xIcon - 5;
        int firstY = graphics.guiHeight() - 30 - visibleCount * 18;
        for (int i = 0; i < SLOT_COUNT; i++) {
            if (i == 4 && !config.showOffHand) continue;
            row = drawIfValid(graphics, STACKS[i], i, row, firstY, xIcon, xTextRight);
        }
    }

    private static int drawIfValid(GuiGraphics graphics, ItemStack stack, int index, int row,
                                   int firstY, int xIcon, int xTextRight) {
        if (stack.isEmpty() || !stack.isDamageableItem() || VALUE[index] < 0) return row;
        int y = firstY + row * 18;
        Minecraft client = Minecraft.getInstance();
        graphics.drawString(client.font, VALUE_TEXT[index],
                xTextRight - client.font.width(VALUE_TEXT[index]), y + 4, COLOR[index], true);
        graphics.renderItem(stack, xIcon, y);
        return row + 1;
    }
}
