package net.fabric.titanium.network;

import net.fabric.titanium.config.TiOptions;

import java.util.HashMap;
import java.util.Map;

public class ExplosionOptimizer {
    private static final ExplosionOptimizer INSTANCE = new ExplosionOptimizer();
    private final Map<Long, Integer> chunkBlockChanges = new HashMap<>();
    private int explosionsOptimized = 0;

    private static final int BLOCK_CHANGE_THRESHOLD = 512;

    public static ExplosionOptimizer get() { return INSTANCE; }

    public void onBlockChange(int chunkX, int chunkZ) {
        if (!TiOptions.EXPLOSION_OPTIMIZATION.getValue()) return;
        long key = chunkKey(chunkX, chunkZ);
        chunkBlockChanges.merge(key, 1, Integer::sum);
    }

    public boolean shouldResendChunk(int chunkX, int chunkZ) {
        if (!TiOptions.EXPLOSION_OPTIMIZATION.getValue()) return false;
        long key = chunkKey(chunkX, chunkZ);
        Integer changes = chunkBlockChanges.get(key);
        if (changes != null && changes >= BLOCK_CHANGE_THRESHOLD) {
            chunkBlockChanges.remove(key);
            explosionsOptimized++;
            return true;
        }
        return false;
    }

    public void clearChanges() {
        chunkBlockChanges.clear();
    }

    public int getExplosionsOptimized() { return explosionsOptimized; }

    private long chunkKey(int x, int z) {
        return ((long) x << 32) | (z & 0xFFFFFFFFL);
    }
}
