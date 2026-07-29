package net.fabric.titanium.rendering.chunk;

import net.fabric.titanium.config.TiOptions;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class SectionDirtyTracker {
    private static final SectionDirtyTracker INSTANCE = new SectionDirtyTracker();
    private final Map<Long, Long> sectionHashes = new ConcurrentHashMap<>(4096);
    private final AtomicInteger redundantCompiles = new AtomicInteger(0);
    private final AtomicInteger totalChecks = new AtomicInteger(0);

    public static SectionDirtyTracker get() { return INSTANCE; }

    public boolean shouldCompile(int sectionX, int sectionY, int sectionZ, long dataHash) {
        if (!TiOptions.SECTION_MESH_CACHING.getValue()) return true;

        totalChecks.incrementAndGet();
        long key = sectionKey(sectionX, sectionY, sectionZ);
        Long prev = sectionHashes.get(key);
        if (prev != null && prev == dataHash) {
            redundantCompiles.incrementAndGet();
            return false;
        }
        sectionHashes.put(key, dataHash);
        return true;
    }

    public void invalidate(int sectionX, int sectionY, int sectionZ) {
        sectionHashes.remove(sectionKey(sectionX, sectionY, sectionZ));
    }

    public void invalidateRegion(int centerX, int centerZ, int radius) {
        long minKey = sectionKey(centerX - radius, -4, centerZ - radius);
        long maxKey = sectionKey(centerX + radius, 19, centerZ + radius);
        sectionHashes.keySet().removeIf(k -> k >= minKey && k <= maxKey);
    }

    public void clear() {
        sectionHashes.clear();
    }

    public int getRedundantCompiles() { return redundantCompiles.get(); }
    public int getTotalChecks() { return totalChecks.get(); }

    public void resetCounters() {
        redundantCompiles.set(0);
        totalChecks.set(0);
    }

    private static long sectionKey(int x, int y, int z) {
        return ((long) (x + 32768) << 32) | ((long) (y + 32768) << 16) | (z + 32768);
    }
}
