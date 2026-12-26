package br.com.rafa.utilstools.mixin;

import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Points the creative inventory tab sprites at UtilsTools-owned GUI assets.
 * This keeps the DarkGUIs tabs active even when another resource pack overrides
 * the minecraft namespace. The original tab geometry, hover/click handling and
 * item icons remain entirely vanilla.
 */
@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeInventoryScreenMixin {
    @Shadow @Final private static Identifier[] UNSELECTED_TOP_TABS;
    @Shadow @Final private static Identifier[] SELECTED_TOP_TABS;
    @Shadow @Final private static Identifier[] UNSELECTED_BOTTOM_TABS;
    @Shadow @Final private static Identifier[] SELECTED_BOTTOM_TABS;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void utilstools$useOwnedDarkTabSprites(CallbackInfo ci) {
        replaceSprites(UNSELECTED_TOP_TABS, "tab_top_unselected_");
        replaceSprites(SELECTED_TOP_TABS, "tab_top_selected_");
        replaceSprites(UNSELECTED_BOTTOM_TABS, "tab_bottom_unselected_");
        replaceSprites(SELECTED_BOTTOM_TABS, "tab_bottom_selected_");
    }

    private static void replaceSprites(Identifier[] sprites, String filePrefix) {
        if (sprites == null) return;
        for (int i = 0; i < sprites.length; i++) {
            sprites[i] = Identifier.fromNamespaceAndPath(
                    "utilstools",
                    "container/creative_inventory/" + filePrefix + (i + 1)
            );
        }
    }
}
