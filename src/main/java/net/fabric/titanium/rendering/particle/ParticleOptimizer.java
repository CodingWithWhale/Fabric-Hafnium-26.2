package net.fabric.titanium.rendering.particle;

import net.fabric.titanium.config.TiOptions;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;

public class ParticleOptimizer {
    private static final ParticleOptimizer INSTANCE = new ParticleOptimizer();
    private final Long2IntOpenHashMap lightCache = new Long2IntOpenHashMap();
    private int culledParticles = 0;
    private int skippedWeatherParticles = 0;
    private long lastCacheClear = 0;

    public static ParticleOptimizer get() { return INSTANCE; }

    public boolean shouldCullParticle(double x, double y, double z, double camX, double camY, double camZ) {
        if (!TiOptions.PARTICLE_CULLING.getValue()) return false;

        double dx = x - camX;
        double dy = y - camY;
        double dz = z - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;

        double maxDist = TiOptions.PARTICLE_CULL_DISTANCE.getValue();
        if (distSq > maxDist * maxDist) {
            culledParticles++;
            return true;
        }

        return false;
    }

    public int getParticleLODLevel(double x, double y, double z, double camX, double camY, double camZ) {
        if (!TiOptions.PARTICLE_LOD.getValue()) return 0;

        double dx = x - camX;
        double dy = y - camY;
        double dz = z - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;

        if (distSq > 64 * 64) return 2;
        if (distSq > 32 * 32) return 1;
        return 0;
    }

    public boolean shouldCullWeatherParticle(String particleType, double camX, double camY, double camZ,
                                              double particleX, double particleY, double particleZ) {
        if (!TiOptions.WEATHER_PARTICLE_CULLING.getValue()) return false;

        if (!isWeatherParticle(particleType)) return false;

        double dx = particleX - camX;
        double dy = particleY - camY;
        double dz = particleZ - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;

        if (distSq > 48 * 48) {
            skippedWeatherParticles++;
            return true;
        }

        return false;
    }

    public int getCachedParticleLight(int x, int y, int z) {
        if (!TiOptions.PARTICLE_LIGHT_CACHING.getValue()) return -1;

        long key = ((long) x << 32) | (z & 0xFFFFFFFFL);
        long now = System.nanoTime();
        if (now - lastCacheClear > 5_000_000_000L) {
            lightCache.clear();
            lastCacheClear = now;
        }
        return lightCache.getOrDefault(key, -1);
    }

    public void cacheParticleLight(int x, int y, int z, int light) {
        if (!TiOptions.PARTICLE_LIGHT_CACHING.getValue()) return;
        long key = ((long) x << 32) | (z & 0xFFFFFFFFL);
        lightCache.put(key, light);
    }

    private boolean isWeatherParticle(String type) {
        return type.contains("rain") || type.contains("snow") || type.contains("splash") ||
                type.contains("smoke") || type.contains("cloud") || type.contains("weather");
    }

    public int getCulledParticles() { return culledParticles; }
    public int getSkippedWeatherParticles() { return skippedWeatherParticles; }

    public void resetCounters() {
        culledParticles = 0;
        skippedWeatherParticles = 0;
    }
}
