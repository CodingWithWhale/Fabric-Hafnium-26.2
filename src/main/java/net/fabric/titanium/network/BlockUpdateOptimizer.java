package net.fabric.titanium.network;

import net.fabric.titanium.config.TiOptions;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;

public class BlockUpdateOptimizer {
    private static final BlockUpdateOptimizer INSTANCE = new BlockUpdateOptimizer();
    private final Long2IntOpenHashMap updateCounts = new Long2IntOpenHashMap();
    private long windowStart = 0;
    private int totalSuppressed = 0;
    private int totalProcessed = 0;

    private static final long WINDOW_NS = 50_000_000L;
    private static final int MAX_UPDATES_PER_WINDOW = 256;

    public static BlockUpdateOptimizer get() { return INSTANCE; }

    public boolean shouldSuppressUpdate(int blockX, int blockY, int blockZ) {
        if (!TiOptions.EXPLOSION_OPTIMIZATION.getValue()) return false;

        long now = System.nanoTime();
        if (now - windowStart > WINDOW_NS) {
            updateCounts.clear();
            windowStart = now;
        }

        long key = chunkKey(blockX >> 4, blockZ >> 4);
        int count = updateCounts.addTo(key, 1);
        totalProcessed++;

        if (count > MAX_UPDATES_PER_WINDOW) {
            totalSuppressed++;
            return true;
        }
        return false;
    }

    public void resetWindow() {
        updateCounts.clear();
        windowStart = System.nanoTime();
    }

    public int getSuppressedCount() { return totalSuppressed; }
    public int getProcessedCount() { return totalProcessed; }

    public void resetCounters() {
        totalSuppressed = 0;
        totalProcessed = 0;
    }

    private static long chunkKey(int x, int z) {
        return ((long) x << 32) | (z & 0xFFFFFFFFL);
    }
}
