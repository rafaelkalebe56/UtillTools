package br.com.rafa.utilstools.modules.coordinates;

import br.com.rafa.utilstools.config.UtilsConfig;
import br.com.rafa.utilstools.modules.freecam.FreecamModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Compact coordinate and cardinal-direction HUD. Direction is integrated below Z. */
public final class CoordinatesHud {
    private static final int RIGHT_PADDING = 7;
    private static final int TOP_PADDING = 7;
    private static final int LINE_SPACING = 10;
    private static final int TEXT_COLOR = 0xFFFFFFFF;

    private static String xLine = "X: 0";
    private static String yLine = "Y: 0";
    private static String zLine = "Z: 0";
    private static Component directionLine = Component.translatable("direction.utilstools.south");
    private static int lastX = Integer.MIN_VALUE;
    private static int lastY = Integer.MIN_VALUE;
    private static int lastZ = Integer.MIN_VALUE;
    private static String lastDirectionKey = "";

    private CoordinatesHud() { }

    public static void tick(Minecraft client) {
        if (client.player == null) return;

        int x;
        int y;
        int z;
        if (FreecamModule.isActive()) {
            Vec3 cameraPosition = FreecamModule.getPosition();
            x = Mth.floor(cameraPosition.x);
            y = Mth.floor(cameraPosition.y);
            z = Mth.floor(cameraPosition.z);
        } else {
            BlockPos playerPosition = client.player.blockPosition();
            x = playerPosition.getX();
            y = playerPosition.getY();
            z = playerPosition.getZ();
        }

        if (x != lastX || y != lastY || z != lastZ) {
            lastX = x;
            lastY = y;
            lastZ = z;
            xLine = "X: " + x;
            yLine = "Y: " + y;
            zLine = "Z: " + z;
        }

        float cameraYaw = FreecamModule.isActive()
                ? FreecamModule.getYaw()
                : client.gameRenderer.getMainCamera().yRot();
        String directionKey = directionKey(cameraYaw);
        if (!directionKey.equals(lastDirectionKey)) {
            lastDirectionKey = directionKey;
            directionLine = Component.translatable("direction.utilstools." + directionKey);
        }
    }

    private static String directionKey(float yaw) {
        float wrappedYaw = Mth.wrapDegrees(yaw);
        // Minecraft yaw: 0° = South, +90° = West, -90° = East, ±180° = North.
        if (wrappedYaw >= -45.0F && wrappedYaw < 45.0F) return "south";
        if (wrappedYaw >= 45.0F && wrappedYaw < 135.0F) return "west";
        if (wrappedYaw >= -135.0F && wrappedYaw < -45.0F) return "east";
        return "north";
    }

    public static void toggle() {
        UtilsConfig.INSTANCE.coordinates.enabled = !UtilsConfig.INSTANCE.coordinates.enabled;
        UtilsConfig.save();
    }

    public static void render(GuiGraphics graphics, net.minecraft.client.DeltaTracker deltaTracker) {
        if (!UtilsConfig.INSTANCE.coordinates.enabled) return;

        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.options.hideGui) return;

        int right = graphics.guiWidth() - RIGHT_PADDING;
        drawRightAligned(graphics, client, xLine, right, TOP_PADDING);
        drawRightAligned(graphics, client, yLine, right, TOP_PADDING + LINE_SPACING);
        drawRightAligned(graphics, client, zLine, right, TOP_PADDING + LINE_SPACING * 2);
        int directionWidth = client.font.width(directionLine);
        graphics.drawString(client.font, directionLine, right - directionWidth,
                TOP_PADDING + LINE_SPACING * 3, TEXT_COLOR, true);
    }

    private static void drawRightAligned(GuiGraphics graphics, Minecraft client, String line, int right, int y) {
        graphics.drawString(client.font, line, right - client.font.width(line), y, TEXT_COLOR, true);
    }
}
