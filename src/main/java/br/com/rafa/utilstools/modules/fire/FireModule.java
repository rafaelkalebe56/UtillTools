package br.com.rafa.utilstools.modules.fire;

import br.com.rafa.utilstools.config.UtilsConfig;

public final class FireModule {
    private FireModule() { }

    public static boolean enabled() {
        return UtilsConfig.INSTANCE.fire.enabled;
    }
}
