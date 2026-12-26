package br.com.rafa.utilstools.modules.scoreboard;

import br.com.rafa.utilstools.config.UtilsConfig;

/** Renderiza o placar vanilla ligeiramente menor, mantendo a âncora na direita. */
public final class ScoreboardModule {
    private static final float SCALE = 0.85F;

    private ScoreboardModule() { }

    public static boolean shouldRender() {
        return UtilsConfig.INSTANCE.scoreboard.enabled;
    }

    public static float scale() {
        return SCALE;
    }
}
