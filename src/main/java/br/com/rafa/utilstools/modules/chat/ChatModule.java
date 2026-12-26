package br.com.rafa.utilstools.modules.chat;

import br.com.rafa.utilstools.config.UtilsConfig;
import net.minecraft.client.Minecraft;

/** Makes chat backgrounds transparent without changing chat text opacity. */
public final class ChatModule {
    private static double previousBackgroundOpacity = 0.5D;
    private static boolean changed;

    private ChatModule() { }

    /** Must be called after the client options have been initialized. */
    public static void initialize(Minecraft client) {
        previousBackgroundOpacity = client.options.textBackgroundOpacity().get();
        changed = false;

        if (UtilsConfig.INSTANCE.chat.enabled) {
            double configuredOpacity = clamp(UtilsConfig.INSTANCE.chat.backgroundOpacity, 0.0D, 1.0D);
            client.options.textBackgroundOpacity().set(configuredOpacity);
            changed = true;
        }
    }

    /** Restores the user's original setting before Minecraft saves its options on shutdown. */
    public static void restore(Minecraft client) {
        if (changed) {
            client.options.textBackgroundOpacity().set(previousBackgroundOpacity);
        }
        changed = false;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
