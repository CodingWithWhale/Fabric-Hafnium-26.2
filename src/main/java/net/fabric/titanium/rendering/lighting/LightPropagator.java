package net.fabric.titanium.rendering.lighting;

import net.fabric.titanium.config.TiOptions;

import java.util.ArrayDeque;

public class LightPropagator {
    private static final LightPropagator INSTANCE = new LightPropagator();
    private final ArrayDeque<int[]> pendingUpdates = new ArrayDeque<>(512);
    private int maxUpdatesPerTick = 1024;

    public static LightPropagator get() { return INSTANCE; }

    public void addUpdate(int x, int y, int z, int lightLevel) {
        if (!TiOptions.BATCH_LIGHT_PROPAGATION.getValue()) return;
        pendingUpdates.offer(new int[]{x, y, z, lightLevel});
    }

    public int processPendingUpdates() {
        if (!TiOptions.BATCH_LIGHT_PROPAGATION.getValue()) return 0;
        int processed = 0;
        while (!pendingUpdates.isEmpty() && processed < maxUpdatesPerTick) {
            int[] update = pendingUpdates.poll();
            if (update != null) {
                processUpdate(update[0], update[1], update[2], update[3]);
                processed++;
            }
        }
        return processed;
    }

    private void processUpdate(int x, int y, int z, int lightLevel) {
        // Batch light propagation - process the update
        // Actual light engine interaction happens through mixins
    }

    public void clearPending() {
        pendingUpdates.clear();
    }

    public int getPendingCount() {
        return pendingUpdates.size();
    }

    public void setMaxUpdatesPerTick(int max) {
        this.maxUpdatesPerTick = max;
    }
}
