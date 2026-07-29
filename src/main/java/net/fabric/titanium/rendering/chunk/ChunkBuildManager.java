package net.fabric.titanium.rendering.chunk;

import net.fabric.titanium.config.TiOptions;
import net.fabric.titanium.threading.ChunkBuildScheduler;
import net.fabric.titanium.threading.ChunkBuildTask;
import net.fabric.titanium.threading.TitaniumThreadPool;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class ChunkBuildManager {
    private static final ChunkBuildManager INSTANCE = new ChunkBuildManager();
    private final Map<Long, ChunkMeshData> meshCache = new ConcurrentHashMap<>();
    private final AtomicInteger cacheHits = new AtomicInteger(0);
    private final AtomicInteger cacheMisses = new AtomicInteger(0);
    private final AtomicInteger totalBuilds = new AtomicInteger(0);

    private static final int MAX_CACHE_SIZE = 4096;

    public static ChunkBuildManager get() { return INSTANCE; }

    public ChunkMeshData getCachedMesh(int chunkX, int chunkZ) {
        if (!TiOptions.SECTION_MESH_CACHING.getValue()) return null;
        long key = chunkKey(chunkX, chunkZ);
        ChunkMeshData data = meshCache.get(key);
        if (data != null) {
            cacheHits.incrementAndGet();
            return data;
        }
        cacheMisses.incrementAndGet();
        return null;
    }

    public void storeMesh(int chunkX, int chunkZ, ChunkMeshData data) {
        long key = chunkKey(chunkX, chunkZ);
        if (meshCache.size() >= MAX_CACHE_SIZE) {
            evictOldest();
        }
        meshCache.put(key, data);
        totalBuilds.incrementAndGet();
    }

    public void invalidateMesh(int chunkX, int chunkZ) {
        meshCache.remove(chunkKey(chunkX, chunkZ));
    }

    public void invalidateRegion(int centerX, int centerZ, int radius) {
        for (int x = centerX - radius; x <= centerX + radius; x++) {
            for (int z = centerZ - radius; z <= centerZ + radius; z++) {
                meshCache.remove(chunkKey(x, z));
            }
        }
    }

    public void requestBuild(int chunkX, int chunkZ, long distanceSq) {
        if (getCachedMesh(chunkX, chunkZ) != null) return;

        ChunkBuildTask task = new ChunkBuildTask(chunkX, chunkZ, 0, distanceSq) {
            @Override
            public void execute() {
                ChunkMeshData mesh = buildMesh(chunkX, chunkZ);
                if (mesh != null && !isCancelled()) {
                    storeMesh(chunkX, chunkZ, mesh);
                }
                markCompleted();
            }
        };
        ChunkBuildScheduler.get().submit(task);
    }

    private ChunkMeshData buildMesh(int chunkX, int chunkZ) {
        try {
            return new ChunkMeshData(chunkX, chunkZ);
        } catch (Exception e) {
            return null;
        }
    }

    private void evictOldest() {
        if (meshCache.size() > MAX_CACHE_SIZE * 0.8) {
            int toRemove = meshCache.size() / 4;
            var iter = meshCache.entrySet().iterator();
            int removed = 0;
            while (iter.hasNext() && removed < toRemove) {
                iter.next();
                iter.remove();
                removed++;
            }
        }
    }

    private long chunkKey(int x, int z) {
        return ((long) x << 32) | (z & 0xFFFFFFFFL);
    }

    public int getCacheSize() { return meshCache.size(); }
    public int getCacheHits() { return cacheHits.get(); }
    public int getCacheMisses() { return cacheMisses.get(); }
    public int getTotalBuilds() { return totalBuilds.get(); }

    public void clear() {
        meshCache.clear();
    }
}
