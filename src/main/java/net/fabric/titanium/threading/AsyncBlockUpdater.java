package net.fabric.titanium.threading;

import net.fabric.titanium.config.TiOptions;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class AsyncBlockUpdater {
    private static final AsyncBlockUpdater INSTANCE = new AsyncBlockUpdater();
    private final Map<Long, AtomicBoolean> pendingUpdates = new ConcurrentHashMap<>();
    private volatile boolean enabled = true;

    private AsyncBlockUpdater() {}

    public static AsyncBlockUpdater get() { return INSTANCE; }

    public void scheduleUpdate(int chunkX, int chunkZ, int blockX, int y, int blockZ) {
        if (!enabled) return;
        long key = chunkKey(chunkX, chunkZ);
        AtomicBoolean pending = pendingUpdates.computeIfAbsent(key, k -> new AtomicBoolean(false));
        pending.set(true);
    }

    public boolean hasPendingUpdate(int chunkX, int chunkZ) {
        long key = chunkKey(chunkX, chunkZ);
        AtomicBoolean pending = pendingUpdates.get(key);
        return pending != null && pending.getAndSet(false);
    }

    public void clearPending(int chunkX, int chunkZ) {
        pendingUpdates.remove(chunkKey(chunkX, chunkZ));
    }

    public void clearAll() {
        pendingUpdates.clear();
    }

    public int getPendingCount() {
        return pendingUpdates.size();
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    private static long chunkKey(int x, int z) {
        return ((long) x << 32) | (z & 0xFFFFFFFFL);
    }
}
