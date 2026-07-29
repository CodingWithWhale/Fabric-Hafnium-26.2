package net.fabric.titanium.rendering.lighting;

import net.fabric.titanium.config.TiOptions;

public class LightmapCache {
    private static final LightmapCache INSTANCE = new LightmapCache();
    private int[] cachedLightmap;
    private int cachedBlockLightLevel = -1;
    private int cachedSkyLightLevel = -1;
    private float cachedAmbient = -1f;
    private int cachedDimension = -1;
    private long lastUpdateTime = 0;
    private boolean dirty = true;

    private static final int LIGHTMAP_SIZE = 256 * 16;

    public static LightmapCache get() { return INSTANCE; }

    public boolean isDirty() {
        return dirty;
    }

    public void markDirty() {
        dirty = true;
    }

    public int[] getCachedLightmap() {
        return cachedLightmap;
    }

    public void setCachedLightmap(int[] lightmap) {
        this.cachedLightmap = lightmap;
        this.dirty = false;
        this.lastUpdateTime = System.nanoTime();
    }

    public boolean shouldRecalculate(int blockLight, int skyLight, float ambient, int dimension) {
        if (!TiOptions.LIGHTMAP_CACHING.getValue()) return true;
        if (cachedLightmap == null) return true;

        boolean changed = blockLight != cachedBlockLightLevel ||
                skyLight != cachedSkyLightLevel ||
                Math.abs(ambient - cachedAmbient) > 0.01f ||
                dimension != cachedDimension;

        if (changed) {
            cachedBlockLightLevel = blockLight;
            cachedSkyLightLevel = skyLight;
            cachedAmbient = ambient;
            cachedDimension = dimension;
            dirty = true;
        }

        return dirty;
    }

    public void invalidate() {
        dirty = true;
        cachedLightmap = null;
        cachedBlockLightLevel = -1;
        cachedSkyLightLevel = -1;
        cachedAmbient = -1f;
        cachedDimension = -1;
    }
}
