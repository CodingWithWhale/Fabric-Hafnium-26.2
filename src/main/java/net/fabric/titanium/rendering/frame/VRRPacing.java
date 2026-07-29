package net.fabric.titanium.rendering.frame;

import net.fabric.titanium.config.TiOptions;

public class VRRPacing {
    private static final VRRPacing INSTANCE = new VRRPacing();
    private long lastPresentTime = 0;
    private double displayRefreshRate = 60.0;
    private boolean vrrCapable = false;

    public static VRRPacing get() { return INSTANCE; }

    public void setDisplayRefreshRate(double hz) {
        this.displayRefreshRate = hz;
        this.vrrCapable = hz > 0 && hz != 60.0 && hz != 144.0;
    }

    public long getFramePacingDelay() {
        if (!TiOptions.VRR_PACING.getValue() || !vrrCapable) return 0;

        long now = System.nanoTime();
        long minFrameTimeNs = (long) (1_000_000_000.0 / displayRefreshRate);
        long elapsed = now - lastPresentTime;

        if (elapsed < minFrameTimeNs) {
            return minFrameTimeNs - elapsed;
        }
        return 0;
    }

    public void onFramePresent() {
        lastPresentTime = System.nanoTime();
    }

    public boolean isVRRCapable() { return vrrCapable; }
    public double getDisplayRefreshRate() { return displayRefreshRate; }
}
