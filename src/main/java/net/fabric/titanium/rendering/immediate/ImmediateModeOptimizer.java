package net.fabric.titanium.rendering.immediate;

import net.fabric.titanium.config.TiOptions;

public class ImmediateModeOptimizer {
    private static final ImmediateModeOptimizer INSTANCE = new ImmediateModeOptimizer();
    private int suppressedStateChanges = 0;
    private int batchedQuads = 0;
    private int cachedMatrices = 0;

    public static ImmediateModeOptimizer get() { return INSTANCE; }

    public boolean shouldSuppressFlush(int currentLayer, int nextLayer) {
        if (!TiOptions.GUI_OPTIMIZATION.getValue()) return false;
        if (currentLayer == nextLayer) {
            suppressedStateChanges++;
            return true;
        }
        return false;
    }

    public void onQuadBatched() {
        if (TiOptions.GUI_OPTIMIZATION.getValue()) {
            batchedQuads++;
        }
    }

    public int getSuppressedStateChanges() { return suppressedStateChanges; }
    public int getBatchedQuads() { return batchedQuads; }

    public void resetCounters() {
        suppressedStateChanges = 0;
        batchedQuads = 0;
        cachedMatrices = 0;
    }
}
