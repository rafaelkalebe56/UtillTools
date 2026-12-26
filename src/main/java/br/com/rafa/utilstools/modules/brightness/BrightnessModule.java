package br.com.rafa.utilstools.modules.brightness;

import br.com.rafa.utilstools.config.UtilsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/** Fullbright client-only: o mixin do LightTexture força o lightmap a branco, sem efeito de poção. */
public final class BrightnessModule {
    private static final Vector3fc WHITE_AMBIENT_COLOR = new Vector3f(1.0F, 1.0F, 1.0F);
    private static double previousGamma = 0.5D;
    private static boolean enabled;
    private static boolean initialized;

    private BrightnessModule() { }

    /** Chamado depois que Minecraft.options já existe. */
    public static void initialize(Minecraft client) {
        previousGamma = client.options.gamma().get();
        enabled = UtilsConfig.INSTANCE.brightness.enabled
                && UtilsConfig.INSTANCE.brightness.startsEnabled;
        initialized = true;
        applyGamma(client);
    }

    public static void toggle(Minecraft client) {
        if (!initialized || !UtilsConfig.INSTANCE.brightness.enabled) return;

        enabled = !enabled;
        applyGamma(client);
        if (client.player != null) {
            client.player.displayClientMessage(Component.literal(
                    enabled ? "Fullbright ativado" : "Fullbright desativado"), false);
        }
    }

    public static boolean isEnabled() {
        return initialized && enabled && UtilsConfig.INSTANCE.brightness.enabled;
    }

    /** Reused immutable-by-convention light color; kept outside the Mixin class initializer. */
    public static Vector3fc whiteAmbientColor() {
        return WHITE_AMBIENT_COLOR;
    }

    /** Restaura o gamma original antes de o cliente salvar as opções. */
    public static void restore(Minecraft client) {
        if (initialized) client.options.gamma().set(previousGamma);
        enabled = false;
        initialized = false;
    }

    private static void applyGamma(Minecraft client) {
        // O lightmap branco faz o trabalho principal; gamma máximo complementa o resultado.
        client.options.gamma().set(enabled ? 1.0D : previousGamma);
    }
}
