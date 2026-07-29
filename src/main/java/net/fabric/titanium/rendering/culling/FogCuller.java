package net.fabric.titanium.rendering.culling;

import net.fabric.titanium.config.TiOptions;

public class FogCuller {
    private static final FogCuller INSTANCE = new FogCuller();
    private float fogStart = 0f;
    private float fogEnd = 256f;
    private float fogDensity = 0f;
    private boolean fogEnabled = true;

    public static FogCuller get() { return INSTANCE; }

    public void updateFog(float start, float end, float density, boolean enabled) {
        this.fogStart = start;
        this.fogEnd = end;
        this.fogDensity = density;
        this.fogEnabled = enabled;
    }

    public boolean isChunkCulledByFog(double chunkX, double chunkY, double chunkZ, double camX, double camY, double camZ) {
        if (!TiOptions.FOG_CULLING.getValue() || !fogEnabled) return false;
        if (fogEnd <= 0 || fogEnd >= 1000) return false;

        double dx = chunkX - camX;
        double dy = chunkY - camY;
        double dz = chunkZ - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;

        double cullDist = fogEnd * 0.85;
        return distSq > cullDist * cullDist;
    }

    public boolean isPositionCulled(double x, double y, double z, double camX, double camY, double camZ) {
        if (!TiOptions.FOG_CULLING.getValue() || !fogEnabled) return false;
        if (fogEnd <= 0 || fogEnd >= 1000) return false;

        double dx = x - camX;
        double dy = y - camY;
        double dz = z - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;

        return distSq > fogEnd * fogEnd;
    }

    public float getFogEnd() { return fogEnd; }
    public float getFogStart() { return fogStart; }
}
