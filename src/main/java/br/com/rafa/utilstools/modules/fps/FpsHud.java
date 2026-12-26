package br.com.rafa.utilstools.modules.fps;

import br.com.rafa.utilstools.config.UtilsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** Contador FPS minimalista, com texto atualizado no tick. */
public final class FpsHud {
    private static int lastFps = Integer.MIN_VALUE;
    private static String cachedFps = "0";

    private FpsHud() { }

    public static void initialize() {
        lastFps = Integer.MIN_VALUE;
        cachedFps = "0";
    }

    public static void tick(Minecraft client) {
        int fps = client.getFps();
        if (fps != lastFps) {
            lastFps = fps;
            cachedFps = Integer.toString(fps);
        }
    }

    public static void render(GuiGraphics graphics, net.minecraft.client.DeltaTracker deltaTracker) {
        if (!UtilsConfig.INSTANCE.fps.enabled || Minecraft.getInstance().options.hideGui) return;
        Minecraft client = Minecraft.getInstance();
        int x = (graphics.guiWidth() - client.font.width(cachedFps)) / 2;
        int y = graphics.guiHeight() - 72;
        graphics.drawString(client.font, cachedFps, x, y, 0xFFFFFFFF, true);
    }
}
