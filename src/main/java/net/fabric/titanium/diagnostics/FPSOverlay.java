package net.fabric.titanium.diagnostics;

import net.fabric.titanium.config.TiOptions;
import net.fabric.titanium.core.memory.AllocationTracker;

public class FPSOverlay {
    private static final FPSOverlay INSTANCE = new FPSOverlay();
    private boolean visible = false;
    private double currentFPS = 0;
    private double currentFrameTime = 0;
    private double minFrameTime = 999;
    private double maxFrameTime = 0;
    private double avgFrameTime = 0;
    private double percentile1 = 0;
    private long lastUpdate = 0;
    private final double[] history = new double[120];
    private int historyIdx = 0;
    private int historyCount = 0;

    public static FPSOverlay get() { return INSTANCE; }

    public void setVisible(boolean visible) { this.visible = visible; }
    public boolean isVisible() { return visible; }

    public void update(double frameTimeMs) {
        currentFrameTime = frameTimeMs;
        currentFPS = 1000.0 / Math.max(frameTimeMs, 0.001);

        history[historyIdx] = frameTimeMs;
        historyIdx = (historyIdx + 1) % history.length;
        historyCount = Math.min(historyCount + 1, history.length);

        minFrameTime = Double.MAX_VALUE;
        maxFrameTime = 0;
        double sum = 0;
        for (int i = 0; i < historyCount; i++) {
            minFrameTime = Math.min(minFrameTime, history[i]);
            maxFrameTime = Math.max(maxFrameTime, history[i]);
            sum += history[i];
        }
        avgFrameTime = sum / historyCount;

        double[] sorted = new double[historyCount];
        System.arraycopy(history, 0, sorted, 0, historyCount);
        java.util.Arrays.sort(sorted);
        percentile1 = sorted[Math.min((int)(historyCount * 0.01), historyCount - 1)];
    }

    public String getFormattedString() {
        AllocationTracker alloc = AllocationTracker.get();
        return String.format("FPS: %.0f | 1%%: %.0f | RAM: %dMB",
                currentFPS,
                1000.0 / Math.max(percentile1, 0.001),
                alloc.getHeapUsedMB());
    }

    public String getDetailedString() {
        AllocationTracker alloc = AllocationTracker.get();
        return String.format("FPS: %.0f | Avg: %.1fms | 1%%: %.1fms | RAM: %d/%dMB",
                currentFPS, avgFrameTime, percentile1,
                alloc.getHeapUsedMB(), alloc.getHeapMaxMB());
    }
}
