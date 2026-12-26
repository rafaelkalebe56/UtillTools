package br.com.rafa.utilstools.modules.freecam;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;

/** Client-only detached camera. The local player remains in the world and remains damageable. */
public final class FreecamModule {
    /** Vanilla sprint travel is about 0.28 blocks per tick; this is three times that pace. */
    private static final double SPEED_PER_TICK = 1.0D;

    private static boolean active;
    private static ArmorStand cameraAnchor;
    private static net.minecraft.client.player.LocalPlayer originalPlayer;
    private static Vec3 previousPosition = Vec3.ZERO;
    private static Vec3 position = Vec3.ZERO;
    private static float yaw;
    private static float pitch;

    private FreecamModule() { }

    public static boolean isActive() {
        return active;
    }

    public static ArmorStand getCameraAnchor() {
        return cameraAnchor;
    }

    public static Vec3 getPosition() {
        return position;
    }

    /** Position interpolated with the same tick fraction used by Camera.setup. */
    public static Vec3 getRenderPosition(float tickProgress) {
        double alpha = Mth.clamp(tickProgress, 0.0F, 1.0F);
        return new Vec3(
                Mth.lerp(alpha, previousPosition.x, position.x),
                Mth.lerp(alpha, previousPosition.y, position.y),
                Mth.lerp(alpha, previousPosition.z, position.z)
        );
    }

    public static float getYaw() {
        // MouseHandler can turn either the local player or the camera entity depending
        // on the active camera path. Reading the anchor keeps both paths in sync.
        return cameraAnchor != null ? cameraAnchor.getYRot() : yaw;
    }

    public static float getPitch() {
        return cameraAnchor != null ? cameraAnchor.getXRot() : pitch;
    }

    public static void toggle(Minecraft client) {
        if (active) {
            deactivate(client, true);
        } else {
            activate(client);
        }
    }

    private static void activate(Minecraft client) {
        if (client.player == null || client.level == null || client.screen != null
                || client.gameRenderer == null || client.getCameraEntity() != client.player) {
            return;
        }

        var currentCamera = client.gameRenderer.getMainCamera();
        position = currentCamera.position();
        previousPosition = position;
        yaw = currentCamera.yRot();
        pitch = Mth.clamp(currentCamera.xRot(), -90.0F, 90.0F);

        // The anchor is deliberately not added to the world. It only gives Minecraft a
        // separate camera entity, which makes the real player model render at its origin.
        cameraAnchor = new ArmorStand(client.level,
                client.player.getX(), client.player.getY(), client.player.getZ());
        cameraAnchor.setInvisible(true);
        cameraAnchor.setNoGravity(true);
        cameraAnchor.setInvulnerable(true);
        cameraAnchor.setSilent(true);
        cameraAnchor.setYRot(yaw);
        cameraAnchor.setXRot(pitch);
        cameraAnchor.setOldPosAndRot();
        originalPlayer = client.player;
        active = true;
        client.setCameraEntity(cameraAnchor);
        client.player.displayClientMessage(Component.translatable("message.utilstools.freecam.enabled"), false);
    }

    private static void deactivate(Minecraft client, boolean notify) {
        if (cameraAnchor != null && client.getCameraEntity() == cameraAnchor && client.player != null) {
            client.setCameraEntity(client.player);
        }

        active = false;
        cameraAnchor = null;
        originalPlayer = null;
        if (client.player != null && notify) {
            client.player.displayClientMessage(Component.translatable("message.utilstools.freecam.disabled"), false);
        }
    }

    /** Called once at END_CLIENT_TICK. Movement is normalized, so diagonals are not faster. */
    public static void tick(Minecraft client) {
        if (!active) return;

        if (client.player == null || client.level == null || cameraAnchor == null
                || client.player != originalPlayer || client.player.isDeadOrDying()
                || client.getCameraEntity() != cameraAnchor) {
            deactivate(client, false);
            return;
        }

        previousPosition = position;
        if (client.screen != null) return;

        double forward = (client.options.keyUp.isDown() ? 1.0D : 0.0D)
                - (client.options.keyDown.isDown() ? 1.0D : 0.0D);
        // KeyboardInput encodes left as the positive X impulse and right as negative.
        // Preserve that convention so A/D move to the correct side of the camera.
        double strafe = (client.options.keyLeft.isDown() ? 1.0D : 0.0D)
                - (client.options.keyRight.isDown() ? 1.0D : 0.0D);
        double vertical = (client.options.keyJump.isDown() ? 1.0D : 0.0D)
                - (client.options.keyShift.isDown() ? 1.0D : 0.0D);

        double radians = Math.toRadians(getYaw());
        double sin = Math.sin(radians);
        double cos = Math.cos(radians);
        double moveX = -sin * forward + cos * strafe;
        double moveZ = cos * forward + sin * strafe;
        double length = Math.sqrt(moveX * moveX + moveZ * moveZ + vertical * vertical);

        if (length > 1.0E-6D) {
            double step = SPEED_PER_TICK / length;
            position = position.add(moveX * step, vertical * step, moveZ * step);
        }
    }

    /** Receives the final, sensitivity-adjusted deltas from vanilla's Entity.turn call. */
    public static void rotate(double deltaYaw, double deltaPitch) {
        if (!active || cameraAnchor == null) return;
        cameraAnchor.turn(deltaYaw, deltaPitch);
        yaw = cameraAnchor.getYRot();
        pitch = Mth.clamp(cameraAnchor.getXRot(), -90.0F, 90.0F);
        cameraAnchor.setYRot(yaw);
        cameraAnchor.setXRot(pitch);
    }

    /** Restore Minecraft's normal camera before the client shuts down. */
    public static void stop(Minecraft client) {
        if (active) deactivate(client, false);
    }
}
