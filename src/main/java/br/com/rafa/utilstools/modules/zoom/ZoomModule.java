package br.com.rafa.utilstools.modules.zoom;

import br.com.rafa.utilstools.UtilsToolsClient;
import br.com.rafa.utilstools.config.UtilsConfig;

/** Frame-time-smoothed zoom state, shared by the camera and mouse input mixins. */
public final class ZoomModule {
    private static double level = 3.0D;
    private static double currentFactor = 1.0D;
    private static long lastUpdateNanos;
    private static boolean initialized;

    private ZoomModule() { }

    public static void initialize() {
        UtilsConfig.Zoom config = UtilsConfig.INSTANCE.zoom;
        level = clamp(config.defaultMultiplier, config.minimumMultiplier, config.maximumMultiplier);
        currentFactor = 1.0D;
        lastUpdateNanos = System.nanoTime();
        initialized = true;
    }

    /**
     * Advances the zoom interpolation using real elapsed time. Called lazily from the FOV hook,
     * so the animation is updated at render frequency rather than the 20 TPS game-tick rate.
     */
    private static void updateFrame() {
        if (!initialized) initialize();

        long now = System.nanoTime();
        double deltaSeconds = (now - lastUpdateNanos) / 1_000_000_000.0D;
        lastUpdateNanos = now;
        if (!Double.isFinite(deltaSeconds) || deltaSeconds <= 0.0D) return;

        // Avoid a large jump after a pause, window minimize, or debugger stop.
        deltaSeconds = Math.min(deltaSeconds, 0.10D);

        UtilsConfig.Zoom config = UtilsConfig.INSTANCE.zoom;
        double smoothingPerTick = clamp(config.smoothing, 0.05D, 1.0D);
        double alpha = 1.0D - Math.pow(1.0D - smoothingPerTick, deltaSeconds * 20.0D);
        double target = config.enabled && UtilsToolsClient.zoomKey != null && UtilsToolsClient.zoomKey.isDown()
                ? level : 1.0D;

        currentFactor += (target - currentFactor) * alpha;
        if (Math.abs(target - currentFactor) < 0.001D) currentFactor = target;
    }

    public static boolean isKeyHeld() {
        return UtilsConfig.INSTANCE.zoom.enabled
                && UtilsToolsClient.zoomKey != null
                && UtilsToolsClient.zoomKey.isDown();
    }

    public static void onScroll(double vertical) {
        if (!isKeyHeld() || vertical == 0.0D) return;

        UtilsConfig.Zoom config = UtilsConfig.INSTANCE.zoom;
        double step = Math.max(0.1D, config.step);
        level = clamp(level + Math.signum(vertical) * step,
                config.minimumMultiplier, config.maximumMultiplier);
    }

    public static double currentFactor() {
        updateFrame();
        return currentFactor;
    }

    /**
     * Applied to accumulated cursor deltas, not zoom magnification or its transition speed.
     * 0.10 means the camera rotates at 10% of the normal rate while zoom is held.
     */
    public static double sensitivityMultiplier() {
        return isKeyHeld()
                ? clamp(UtilsConfig.INSTANCE.zoom.sensitivityMultiplier, 0.1D, 1.0D)
                : 1.0D;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
