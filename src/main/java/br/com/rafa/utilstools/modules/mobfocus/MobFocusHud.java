package br.com.rafa.utilstools.modules.mobfocus;

import br.com.rafa.utilstools.config.UtilsConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Draws the crosshair target's name and health in the HUD, anchored to the projected
 * position above the target's interpolated head position.
 *
 * <p>GameRenderer.projectPointToScreen performs the projection with the active camera and
 * GameRenderer FOV. The existing Zoom mixin modifies that FOV, so the screen anchor follows
 * the same zoom value used by the world render without introducing another mixin.</p>
 */
public final class MobFocusHud {
    private static final double MAX_DISTANCE_SQUARED = 16.0D;
    private static final double MAX_DISTANCE = 4.0D;
    private static final double ATTACKED_TARGET_AIM_EXPANSION = 0.42D;
    private static final double ATTACKED_TARGET_VERTICAL_EXPANSION = 0.30D;
    private static final float HEARTS_MODE_MAX_HEALTH = 300.0F;
    private static final double HEAD_GAP = 0.12D;
    private static final float HEALTH_LINE_GAP = 3.0F;
    private static final float HEALTH_TEXT_GAP = 2.0F;
    private static final int NAME_COLOR = 0xFFFFFFFF;
    private static final int HEART_SIZE = 9;
    private static final int HEART_STEP_X = 8;
    private static final int HEART_STEP_Y = 10;
    private static final int HEARTS_PER_ROW = 10;
    private static final int TEXT_HEART_GAP = 4;

    private static final Identifier HEART_CONTAINER_TEXTURE = Identifier.fromNamespaceAndPath(
            "minecraft", "textures/gui/sprites/hud/heart/container.png");
    private static final Identifier HEART_FULL_TEXTURE = Identifier.fromNamespaceAndPath(
            "minecraft", "textures/gui/sprites/hud/heart/full.png");
    private static final Identifier HEART_HALF_TEXTURE = Identifier.fromNamespaceAndPath(
            "minecraft", "textures/gui/sprites/hud/heart/half.png");

    private static LivingEntity target;
    private static LivingEntity attackedTarget;
    private static Component targetName;
    private static Component numericHealthText;
    private static boolean hideHealthForBossBar;
    private static int targetNameWidth;
    private static int numericHealthWidth;
    private static int heartCount;
    private static int heartRows;
    private static int fullHeartCount;
    private static boolean halfHeart;
    private static boolean numericHealthMode;
    private static float cachedMaxHealth;

    private MobFocusHud() { }

    /** Updates the selected target and cached display data once per client tick. */
    public static void tick(Minecraft client) {
        UtilsConfig.MobFocus config = UtilsConfig.INSTANCE.mobFocus;
        if (config == null || !config.enabled || client.player == null || client.level == null) {
            clearTarget();
            return;
        }

        LivingEntity selected = null;

        // After the player attacks a mob, keep its HUD active while the camera ray is
        // still inside a slightly enlarged version of that mob's hitbox. Leaving the
        // enlarged box completely immediately restores normal crosshair selection.
        if (isValidTarget(client, attackedTarget)
                && (client.crosshairPickEntity == attackedTarget
                || isAimedAtExpandedHitbox(client, attackedTarget))) {
            selected = attackedTarget;
        } else {
            attackedTarget = null;
        }

        if (selected == null) {
            Entity aimed = client.crosshairPickEntity;
            if (aimed instanceof LivingEntity living && isValidTarget(client, living)
                    && isTargetWithinRange(client, living)) {
                selected = living;
            }
        }

        if (selected == null) {
            clearTarget();
            return;
        }

        updateTargetData(client, selected);
    }

    /** Called by Fabric's attack callback without cancelling or changing the attack. */
    public static void onEntityAttack(Minecraft client, Entity entity) {
        UtilsConfig.MobFocus config = UtilsConfig.INSTANCE.mobFocus;
        if (config == null || !config.enabled || client.player == null || client.level == null
                || !(entity instanceof LivingEntity living)
                || !isValidTarget(client, living)
                || !isTargetWithinRange(client, living)) {
            return;
        }

        attackedTarget = living;
    }

    private static void updateTargetData(Minecraft client, LivingEntity living) {
        target = living;
        targetName = living.getName();
        targetNameWidth = client.font.width(targetName);

        Identifier typeId = BuiltInRegistries.ENTITY_TYPE.getKey(living.getType());
        UtilsConfig.MobFocus config = UtilsConfig.INSTANCE.mobFocus;
        hideHealthForBossBar = typeId != null && config.bossBarEntityIds != null
                && config.bossBarEntityIds.contains(typeId.toString());

        cachedMaxHealth = Math.max(0.0F, living.getMaxHealth());
        float currentHealth = Mth.clamp(living.getHealth(), 0.0F, cachedMaxHealth);
        numericHealthMode = cachedMaxHealth >= HEARTS_MODE_MAX_HEALTH;
        numericHealthText = Component.literal(
                Mth.ceil(currentHealth) + "/" + Mth.ceil(cachedMaxHealth));
        numericHealthWidth = client.font.width(numericHealthText);

        if (cachedMaxHealth > 0.0F && !numericHealthMode) {
            heartCount = Math.max(1, Mth.ceil(cachedMaxHealth / 2.0F));
            heartRows = (heartCount + HEARTS_PER_ROW - 1) / HEARTS_PER_ROW;

            int roundedHealth = Mth.ceil(currentHealth);
            fullHeartCount = 0;
            halfHeart = false;
            for (int index = 0; index < heartCount; index++) {
                int threshold = index * 2 + 1;
                if (threshold < roundedHealth) {
                    fullHeartCount++;
                } else if (threshold == roundedHealth) {
                    halfHeart = true;
                    break;
                } else {
                    break;
                }
            }
        } else {
            heartCount = 0;
            heartRows = 0;
            fullHeartCount = 0;
            halfHeart = false;
        }
    }

    private static boolean isValidTarget(Minecraft client, LivingEntity living) {
        return living != null && living != client.player && living.isAlive()
                && (living instanceof Mob || living instanceof Player);
    }

    /** Renders the HUD label above the entity's projected head position. */
    public static void renderHud(GuiGraphics graphics, DeltaTracker deltaTracker) {
        UtilsConfig.MobFocus config = UtilsConfig.INSTANCE.mobFocus;
        Minecraft client = Minecraft.getInstance();
        if (config == null || !config.enabled || target == null || targetName == null
                || client.player == null || client.level == null
                || client.screen != null || client.options.hideGui || !target.isAlive()
                || !isTargetStillSelected(client, target)) {
            return;
        }

        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(false);
        double entityX = Mth.lerp(partialTick, target.xo, target.getX());
        double entityY = Mth.lerp(partialTick, target.yo, target.getY());
        double entityZ = Mth.lerp(partialTick, target.zo, target.getZ());
        Vec3 anchor = new Vec3(entityX, entityY + target.getBbHeight() + HEAD_GAP, entityZ);

        var camera = client.gameRenderer.getMainCamera();
        Vec3 cameraPosition = camera.position();
        Vec3 toAnchor = anchor.subtract(cameraPosition);
        double distanceSquared = toAnchor.lengthSqr();
        if (distanceSquared <= 1.0E-6D) return;

        // Reject points behind the camera before perspective division.
        Vector3f cameraForward = new Vector3f(0.0F, 0.0F, -1.0F).rotate(camera.rotation());
        double cameraDepth = cameraForward.x * toAnchor.x
                + cameraForward.y * toAnchor.y
                + cameraForward.z * toAnchor.z;
        if (cameraDepth <= 0.001D) return;

        // GameRenderer uses the active camera and current FOV here. The existing Zoom mixin
        // already adjusts that FOV, so this projection follows zoom without custom matrices.
        Vec3 projected = client.gameRenderer.projectPointToScreen(anchor);
        if (!Double.isFinite(projected.x) || !Double.isFinite(projected.y)) return;

        float screenX = (float) ((projected.x * 0.5D + 0.5D) * graphics.guiWidth());
        float screenY = (float) ((0.5D - projected.y * 0.5D) * graphics.guiHeight());
        float distance = (float) Math.sqrt(distanceSquared);
        float contentScale = Mth.clamp(3.0F / distance, 0.65F, 1.35F);
        float contentHeight = getContentHeight(client.font.lineHeight);
        float topY = screenY - contentHeight * contentScale;

        graphics.pose().pushMatrix();
        try {
            graphics.pose().translate(screenX, topY);
            graphics.pose().scale(contentScale, contentScale);

            graphics.drawString(client.font, targetName,
                    -targetNameWidth / 2, 0, NAME_COLOR, true);

            if (!hideHealthForBossBar && cachedMaxHealth > 0.0F) {
                if (numericHealthMode) {
                    renderNumericHealth(graphics, client);
                } else {
                    renderHeartRows(graphics);
                    renderHealthTextBelowHearts(graphics, client);
                }
            }
        } finally {
            graphics.pose().popMatrix();
        }
    }

    private static float getContentHeight(int fontLineHeight) {
        float height = fontLineHeight;
        if (hideHealthForBossBar || cachedMaxHealth <= 0.0F) return height;

        if (numericHealthMode) {
            return height + HEALTH_LINE_GAP + Math.max(HEART_SIZE, fontLineHeight);
        }

        float heartSectionHeight = HEART_SIZE + Math.max(0, heartRows - 1) * HEART_STEP_Y;
        return height + HEALTH_LINE_GAP + heartSectionHeight
                + HEALTH_TEXT_GAP + fontLineHeight;
    }

    private static boolean isTargetStillSelected(Minecraft client, LivingEntity expected) {
        if (!expected.isAlive() || !isTargetWithinRange(client, expected)) return false;
        if (client.crosshairPickEntity == expected) return true;
        return attackedTarget == expected && isAimedAtExpandedHitbox(client, expected);
    }

    /**
     * Tests the camera's actual view ray against a modestly enlarged hitbox. The camera
     * rotation is used instead of the player's body rotation so this also follows the
     * visible crosshair in third-person camera modes.
     */
    private static boolean isAimedAtExpandedHitbox(Minecraft client, LivingEntity living) {
        if (client.gameRenderer == null || !living.isAlive()) return false;

        var camera = client.gameRenderer.getMainCamera();
        Vec3 rayStart = camera.position();
        Vector3f forward = new Vector3f(0.0F, 0.0F, -1.0F).rotate(camera.rotation());
        Vec3 rayEnd = rayStart.add(
                forward.x * MAX_DISTANCE,
                forward.y * MAX_DISTANCE,
                forward.z * MAX_DISTANCE);

        AABB expandedBox = living.getBoundingBox().inflate(
                ATTACKED_TARGET_AIM_EXPANSION,
                ATTACKED_TARGET_VERTICAL_EXPANSION,
                ATTACKED_TARGET_AIM_EXPANSION);
        var intersection = expandedBox.clip(rayStart, rayEnd);
        if (intersection.isEmpty()) return false;

        double targetDistanceSquared = rayStart.distanceToSqr(intersection.get());
        if (targetDistanceSquared > MAX_DISTANCE_SQUARED) return false;

        // Do not keep displaying a mob through a block that is closer to the camera.
        if (client.hitResult instanceof BlockHitResult blockHit) {
            double blockDistanceSquared = rayStart.distanceToSqr(blockHit.getLocation());
            if (blockDistanceSquared + 1.0E-4D < targetDistanceSquared) return false;
        }

        return isTargetWithinRange(client, living);
    }

    /** Distance from the player's eyes to the nearest point of the target's hitbox. */
    private static boolean isTargetWithinRange(Minecraft client, LivingEntity living) {
        Vec3 eye = client.player.getEyePosition();
        AABB box = living.getBoundingBox();
        double nearestX = Mth.clamp(eye.x, box.minX, box.maxX);
        double nearestY = Mth.clamp(eye.y, box.minY, box.maxY);
        double nearestZ = Mth.clamp(eye.z, box.minZ, box.maxZ);
        double dx = eye.x - nearestX;
        double dy = eye.y - nearestY;
        double dz = eye.z - nearestZ;
        return dx * dx + dy * dy + dz * dz <= MAX_DISTANCE_SQUARED;
    }

    private static void renderNumericHealth(GuiGraphics graphics, Minecraft client) {
        if (numericHealthText == null) return;

        int totalWidth = numericHealthWidth + TEXT_HEART_GAP + HEART_SIZE;
        int left = -totalWidth / 2;
        int healthY = client.font.lineHeight + (int) HEALTH_LINE_GAP;
        graphics.drawString(client.font, numericHealthText, left, healthY, NAME_COLOR, true);
        drawHeart(graphics, HEART_FULL_TEXTURE,
                left + numericHealthWidth + TEXT_HEART_GAP, healthY);
    }

    private static void renderHeartRows(GuiGraphics graphics) {
        if (heartCount <= 0) return;

        int firstHealthRowY = (int) (9.0F + HEALTH_LINE_GAP);
        for (int index = 0; index < heartCount; index++) {
            int row = index / HEARTS_PER_ROW;
            int column = index % HEARTS_PER_ROW;
            int heartsInRow = Math.min(HEARTS_PER_ROW, heartCount - row * HEARTS_PER_ROW);
            int rowWidth = (heartsInRow - 1) * HEART_STEP_X + HEART_SIZE;
            int x = -rowWidth / 2 + column * HEART_STEP_X;
            int y = firstHealthRowY + row * HEART_STEP_Y;

            drawHeart(graphics, HEART_CONTAINER_TEXTURE, x, y);
            if (index < fullHeartCount) {
                drawHeart(graphics, HEART_FULL_TEXTURE, x, y);
            } else if (index == fullHeartCount && halfHeart) {
                drawHeart(graphics, HEART_HALF_TEXTURE, x, y);
            }
        }
    }

    private static void renderHealthTextBelowHearts(GuiGraphics graphics, Minecraft client) {
        if (numericHealthText == null) return;

        int healthY = client.font.lineHeight + (int) HEALTH_LINE_GAP
                + HEART_SIZE + Math.max(0, heartRows - 1) * HEART_STEP_Y
                + (int) HEALTH_TEXT_GAP;
        graphics.drawString(client.font, numericHealthText,
                -numericHealthWidth / 2, healthY, NAME_COLOR, true);
    }

    private static void drawHeart(GuiGraphics graphics, Identifier texture, int x, int y) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture,
                x, y, 0.0F, 0.0F, HEART_SIZE, HEART_SIZE, HEART_SIZE, HEART_SIZE);
    }

    private static void clearTarget() {
        attackedTarget = null;
        target = null;
        targetName = null;
        numericHealthText = null;
        hideHealthForBossBar = false;
        targetNameWidth = 0;
        numericHealthWidth = 0;
        heartCount = 0;
        heartRows = 0;
        fullHeartCount = 0;
        halfHeart = false;
        numericHealthMode = false;
        cachedMaxHealth = 0.0F;
    }
}
