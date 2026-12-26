package br.com.rafa.utilstools.modules.potions;

import br.com.rafa.utilstools.config.UtilsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.client.DeltaTracker;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Draws compact remaining-time labels immediately after the vanilla status-effect HUD.
 * Effect sorting, labels, colors and duration baselines are prepared once per client tick;
 * the render callback only consumes cached values and performs no collection/string allocations.
 */
public final class PotionTimerHud {
    private static final float TEXT_SCALE = 0.78F;
    private static final float INFINITE_TEXT_SCALE = 0.95F;
    private static final float MAX_LABEL_WIDTH = 23.0F;
    // Vanilla icons are 24px high and start at y=1 (beneficial) or y=27 (harmful).
    // Start at the next pixel after the sprite instead of overlapping its bottom edge.
    private static final int TEXT_TOP_OFFSET = 25;
    private static final int BENEFICIAL_ROW_Y = 1;
    private static final int HARMFUL_ROW_OFFSET = 26;
    private static final int ICON_STEP_X = 25;
    private static final int ICON_CENTER_X = 12;

    private static final Comparator<MobEffectInstance> VANILLA_ORDER =
            (left, right) -> right.compareTo(left);
    private static final Map<EffectKey, Integer> MAX_OBSERVED_DURATION = new HashMap<>();
    private static final Set<EffectKey> ACTIVE_KEYS = new HashSet<>();
    private static final ArrayList<MobEffectInstance> ORDERED_EFFECTS = new ArrayList<>();
    private static final ArrayList<DisplayTimer> DISPLAY_TIMERS = new ArrayList<>();
    private static Player trackedPlayer;

    private PotionTimerHud() { }

    /** Tracks duration baselines and prepares render data once per client tick. */
    public static void tick(Minecraft client) {
        UtilsConfig.PotionTimers config = UtilsConfig.INSTANCE.potionTimers;
        Player player = client.player;
        if (config == null || !config.enabled || player == null) {
            clearCache();
            trackedPlayer = null;
            return;
        }
        if (trackedPlayer != player) {
            MAX_OBSERVED_DURATION.clear();
            trackedPlayer = player;
        }

        ORDERED_EFFECTS.clear();
        ORDERED_EFFECTS.addAll(player.getActiveEffects());
        ORDERED_EFFECTS.sort(VANILLA_ORDER);

        ACTIVE_KEYS.clear();
        for (MobEffectInstance instance : ORDERED_EFFECTS) {
            EffectKey key = new EffectKey(instance.getEffect(), instance.getAmplifier());
            ACTIVE_KEYS.add(key);

            if (instance.isInfiniteDuration()) {
                MAX_OBSERVED_DURATION.put(key, MobEffectInstance.INFINITE_DURATION);
            } else {
                int duration = Math.max(0, instance.getDuration());
                Integer previous = MAX_OBSERVED_DURATION.get(key);
                if (previous == null || previous < 0 || duration > previous) {
                    MAX_OBSERVED_DURATION.put(key, duration);
                }
            }
        }

        // Remove entries for effects that ended; a later application starts a fresh baseline.
        MAX_OBSERVED_DURATION.keySet().retainAll(ACTIVE_KEYS);

        DISPLAY_TIMERS.clear();
        int beneficialCount = 0;
        int harmfulCount = 0;
        int demoOffset = client.isDemo() ? 15 : 0;
        for (MobEffectInstance instance : ORDERED_EFFECTS) {
            if (!instance.showIcon()) continue;

            Holder<MobEffect> effect = instance.getEffect();
            int column;
            int rowY;
            if (effect.value().isBeneficial()) {
                column = ++beneficialCount;
                rowY = BENEFICIAL_ROW_Y + demoOffset;
            } else {
                column = ++harmfulCount;
                rowY = BENEFICIAL_ROW_Y + demoOffset + HARMFUL_ROW_OFFSET;
            }

            EffectKey key = new EffectKey(effect, instance.getAmplifier());
            String label = formatDuration(instance);
            Component displayLabel = Component.literal(label).withStyle(ChatFormatting.BOLD);
            int labelWidth = client.font.width(displayLabel);
            int color = colorFor(instance, key, config);
            DISPLAY_TIMERS.add(new DisplayTimer(displayLabel, labelWidth, color, column,
                    rowY + TEXT_TOP_OFFSET, instance.isInfiniteDuration()));
        }
    }

    public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        UtilsConfig.PotionTimers config = UtilsConfig.INSTANCE.potionTimers;
        if (config == null || !config.enabled || DISPLAY_TIMERS.isEmpty()) return;

        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.options.hideGui) return;
        if (client.screen != null && !client.screen.showsActiveEffects()) return;

        int guiWidth = graphics.guiWidth();
        for (int index = 0; index < DISPLAY_TIMERS.size(); index++) {
            DisplayTimer timer = DISPLAY_TIMERS.get(index);
            float centerX = guiWidth - ICON_STEP_X * timer.column + ICON_CENTER_X;
            drawCenteredSmallText(graphics, client, timer, centerX);
        }
    }

    private static void clearCache() {
        MAX_OBSERVED_DURATION.clear();
        ACTIVE_KEYS.clear();
        ORDERED_EFFECTS.clear();
        DISPLAY_TIMERS.clear();
    }

    private static String formatDuration(MobEffectInstance instance) {
        if (instance.isInfiniteDuration()) return "∞";

        long remainingTicks = Math.max(0L, (long) instance.getDuration());
        long remainingSeconds = Math.max(1L, (remainingTicks + 19L) / 20L);
        // Choose the format from raw ticks, not the rounded-up display value.
        if (remainingTicks < 20L * 60L) {
            return Long.toString(remainingSeconds);
        }
        if (remainingTicks <= 20L * 60L * 60L) {
            long minutes = remainingSeconds / 60L;
            long seconds = remainingSeconds % 60L;
            return minutes + ":" + twoDigits(seconds);
        }

        long hours = remainingSeconds / 3600L;
        long minutes = (remainingSeconds % 3600L) / 60L;
        long seconds = remainingSeconds % 60L;
        return hours + ":" + twoDigits(minutes) + ":" + twoDigits(seconds);
    }

    private static String twoDigits(long value) {
        return value < 10L ? "0" + value : Long.toString(value);
    }

    private static int colorFor(MobEffectInstance instance, EffectKey key, UtilsConfig.PotionTimers config) {
        if (instance.isInfiniteDuration()) return 0xFFFFFFFF;

        Integer maximum = MAX_OBSERVED_DURATION.get(key);
        if (maximum == null || maximum <= 0) return config.whiteColor;

        double fraction = Math.max(0.0D, Math.min(1.0D,
                (double) instance.getDuration() / (double) maximum));
        double yellowThreshold = Math.max(0.0D, Math.min(1.0D, config.yellowThreshold));
        double redThreshold = Math.max(0.0D, Math.min(yellowThreshold, config.redThreshold));

        if (fraction > yellowThreshold) return config.whiteColor;
        if (fraction >= redThreshold) return config.yellowColor;
        return config.redColor;
    }

    private static void drawCenteredSmallText(GuiGraphics graphics, Minecraft client,
                                              DisplayTimer timer, float centerX) {
        float preferredScale = timer.infinite ? INFINITE_TEXT_SCALE : TEXT_SCALE;
        float scale = timer.textWidth <= 0 ? preferredScale
                : Math.min(preferredScale, MAX_LABEL_WIDTH / timer.textWidth);
        float scaledWidth = timer.textWidth * scale;

        graphics.pose().pushMatrix();
        graphics.pose().translate(centerX - scaledWidth / 2.0F, timer.y);
        graphics.pose().scale(scale, scale);
        graphics.drawString(client.font, timer.label, 0, 0, timer.color, true);
        graphics.pose().popMatrix();
    }

    private record EffectKey(Holder<MobEffect> effect, int amplifier) { }
    private record DisplayTimer(Component label, int textWidth, int color, int column,
                                int y, boolean infinite) { }
}
