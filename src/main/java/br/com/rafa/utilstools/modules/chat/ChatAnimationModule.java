package br.com.rafa.utilstools.modules.chat;

import br.com.rafa.utilstools.config.UtilsConfig;

/** Animação de entrada do chat baseada em tempo real, independente da taxa de quadros. */
public final class ChatAnimationModule {
    private static long lastMessageNanos;

    private ChatAnimationModule() { }

    public static void onNewMessage() {
        if (UtilsConfig.INSTANCE.chat.enabled && UtilsConfig.INSTANCE.chat.entryAnimation) {
            lastMessageNanos = System.nanoTime();
        }
    }

    /** Deslocamento do chat para baixo enquanto a pilha recém-atualizada entra. */
    public static float getOffsetY(boolean chatIsFocused) {
        if (chatIsFocused) return 0.0F;
        float progress = getProgress();
        if (progress >= 1.0F) return 0.0F;
        float distance = Math.max(1.0F,
                Math.min(16.0F, UtilsConfig.INSTANCE.chat.animationOffsetPx));
        return distance * (1.0F - easeOutCubic(progress));
    }

    /** Multiplica a opacidade vanilla por um fade-in sem remover o fade-out normal do chat. */
    public static float applyFade(float vanillaOpacity) {
        if (!UtilsConfig.INSTANCE.chat.enabled || !UtilsConfig.INSTANCE.chat.entryAnimation
                || lastMessageNanos == 0L) {
            return vanillaOpacity;
        }
        return vanillaOpacity * easeOutCubic(getProgress());
    }

    /** Multiplica o canal alpha de uma cor ARGB sem alterar RGB. */
    public static int applyFadeColor(int argb) {
        if (!UtilsConfig.INSTANCE.chat.enabled || !UtilsConfig.INSTANCE.chat.entryAnimation
                || lastMessageNanos == 0L) {
            return argb;
        }
        int oldAlpha = (argb >>> 24) & 0xFF;
        int newAlpha = Math.round(oldAlpha * easeOutCubic(getProgress()));
        return (argb & 0x00FFFFFF) | (newAlpha << 24);
    }

    private static float getProgress() {
        if (lastMessageNanos == 0L) return 1.0F;
        int durationMs = Math.max(120,
                Math.min(1000, UtilsConfig.INSTANCE.chat.animationDurationMs));
        double elapsedMs = (System.nanoTime() - lastMessageNanos) / 1_000_000.0D;
        return (float) Math.max(0.0D, Math.min(1.0D, elapsedMs / durationMs));
    }

    private static float easeOutCubic(float progress) {
        double inverse = 1.0D - progress;
        return (float) (1.0D - inverse * inverse * inverse);
    }
}
