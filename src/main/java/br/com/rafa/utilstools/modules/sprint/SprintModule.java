package br.com.rafa.utilstools.modules.sprint;

import br.com.rafa.utilstools.config.UtilsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/** Solicita sprint apenas enquanto o jogador mantém a tecla de andar para frente. */
public final class SprintModule {
    private SprintModule() { }

    public static void tick(Minecraft client) {
        if (!UtilsConfig.INSTANCE.sprint.enabled || client.player == null || client.level == null) return;
        Player player = client.player;
        boolean canUseVanillaSprint = client.options.keyUp.isDown()
                && player.getFoodData().getFoodLevel() > 6
                && !player.isCrouching()
                && !player.isInWater()
                && !player.isPassenger()
                && !player.isFallFlying();

        if (canUseVanillaSprint) player.setSprinting(true);
    }
}
