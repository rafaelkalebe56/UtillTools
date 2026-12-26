package br.com.rafa.utilstools.modules.hotbar;

import br.com.rafa.utilstools.config.UtilsConfig;
import net.minecraft.client.Minecraft;

/** Interpolação do slot selecionado, sem alterar a seleção real do inventário. */
public final class HotbarAnimationModule {
    private static boolean initialized;
    private static int targetSlot;
    private static double fromSlot;
    private static long startNanos;

    private HotbarAnimationModule() { }

    public static void initialize() {
        initialized = false;
    }

    public static void tick(Minecraft client) {
        if (client.player == null) return;
        int selected = client.player.getInventory().getSelectedSlot();
        if (!initialized) {
            targetSlot = selected;
            fromSlot = selected;
            startNanos = System.nanoTime();
            initialized = true;
        } else if (selected != targetSlot) {
            fromSlot = animatedSlot(System.nanoTime());
            targetSlot = selected;
            startNanos = System.nanoTime();
        }
    }

    public static int adjustSelectionX(int originalX, int actualSlot) {
        if (!UtilsConfig.INSTANCE.hotbar.enabled || !initialized) return originalX;
        double position = animatedSlot(System.nanoTime());
        return (int) Math.round(originalX + (position - actualSlot) * 20.0D);
    }

    private static double animatedSlot(long now) {
        int duration = Math.max(50, Math.min(500, UtilsConfig.INSTANCE.hotbar.durationMs));
        double progress = Math.min(1.0D, Math.max(0.0D, (now - startNanos) / (duration * 1_000_000.0D)));
        double eased = progress * progress * (3.0D - 2.0D * progress);
        return fromSlot + (targetSlot - fromSlot) * eased;
    }
}
