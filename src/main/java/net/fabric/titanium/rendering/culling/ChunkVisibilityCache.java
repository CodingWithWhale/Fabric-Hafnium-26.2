package net.fabric.titanium.rendering.culling;

import net.fabric.titanium.config.TiOptions;

public class ChunkVisibilityCache {
    private static final ChunkVisibilityCache INSTANCE = new ChunkVisibilityCache();
    private static final int CACHE_SIZE = 2048;
    private final int[] sectionX = new int[CACHE_SIZE];
    private final int[] sectionY = new int[CACHE_SIZE];
    private final int[] sectionZ = new int[CACHE_SIZE];
    private final boolean[] visible = new boolean[CACHE_SIZE];
    private final long[] timestamp = new long[CACHE_SIZE];
    private int index = 0;
    private int cacheHits = 0;
    private int cacheMisses = 0;

    private static final long CACHE_VALIDITY_NS = 50_000_000L;

    public static ChunkVisibilityCache get() { return INSTANCE; }

    public Boolean getCachedVisibility(int x, int y, int z) {
        if (!TiOptions.OCCLUSION_CULLING.getValue()) return null;

        long now = System.nanoTime();
        for (int i = 0; i < CACHE_SIZE; i++) {
            if (sectionX[i] == x && sectionY[i] == y && sectionZ[i] == z) {
                if (now - timestamp[i] < CACHE_VALIDITY_NS) {
                    cacheHits++;
                    return visible[i];
                }
                break;
            }
        }
        cacheMisses++;
        return null;
    }

    public void cacheVisibility(int x, int y, int z, boolean isVisible) {
        if (!TiOptions.OCCLUSION_CULLING.getValue()) return;

        sectionX[index] = x;
        sectionY[index] = y;
        sectionZ[index] = z;
        visible[index] = isVisible;
        timestamp[index] = System.nanoTime();
        index = (index + 1) % CACHE_SIZE;
    }

    public void invalidate() {
        index = 0;
    }

    public int getCacheHits() { return cacheHits; }
    public int getCacheMisses() { return cacheMisses; }

    public void resetCounters() {
        cacheHits = 0;
        cacheMisses = 0;
    }
}
