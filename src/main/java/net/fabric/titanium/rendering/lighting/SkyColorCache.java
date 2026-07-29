package net.fabric.titanium.rendering.lighting;

import net.fabric.titanium.config.TiOptions;

public class SkyColorCache {
    private static final SkyColorCache INSTANCE = new SkyColorCache();
    private int cachedColor = 0;
    private float cachedTime = -1f;
    private float cachedRain = -1f;
    private float cachedThunder = -1f;
    private int cachedBiome = -1;
    private long lastUpdateTime = 0;

    public static SkyColorCache get() { return INSTANCE; }

    public int getCachedColor(float timeOfDay, float rain, float thunder, int biomeHash) {
        if (!TiOptions.SKY_COLOR_CACHING.getValue()) {
            return -1;
        }

        if (cachedBiome == biomeHash &&
                Math.abs(timeOfDay - cachedTime) < 0.001f &&
                Math.abs(rain - cachedRain) < 0.001f &&
                Math.abs(thunder - cachedThunder) < 0.001f) {
            return cachedColor;
        }
        return -1;
    }

    public void cacheColor(int color, float timeOfDay, float rain, float thunder, int biomeHash) {
        this.cachedColor = color;
        this.cachedTime = timeOfDay;
        this.cachedRain = rain;
        this.cachedThunder = thunder;
        this.cachedBiome = biomeHash;
        this.lastUpdateTime = System.nanoTime();
    }

    public void invalidate() {
        cachedBiome = -1;
    }
}
