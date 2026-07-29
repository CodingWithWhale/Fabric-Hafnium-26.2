package net.fabric.titanium.rendering.particle;

import net.fabric.titanium.config.TiOptions;

public class ParticleSpawnLimiter {
    private static final ParticleSpawnLimiter INSTANCE = new ParticleSpawnLimiter();
    private int spawnedThisFrame = 0;
    private int droppedThisFrame = 0;
    private int totalDropped = 0;

    public static ParticleSpawnLimiter get() { return INSTANCE; }

    public boolean shouldDropParticle(double x, double y, double z) {
        if (!TiOptions.PARTICLE_CULLING.getValue()) return false;

        spawnedThisFrame++;
        int maxPerFrame = getMaxPerFrame();
        if (spawnedThisFrame > maxPerFrame) {
            droppedThisFrame++;
            return true;
        }

        return false;
    }

    public boolean shouldDropParticleFar(double x, double y, double z,
                                          double camX, double camY, double camZ) {
        if (!TiOptions.PARTICLE_CULLING.getValue()) return false;

        double dx = x - camX;
        double dy = y - camY;
        double dz = z - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;

        double limitDist = TiOptions.PARTICLE_CULL_DISTANCE.getValue();
        if (distSq > limitDist * limitDist) {
            spawnedThisFrame++;
            droppedThisFrame++;
            return true;
        }

        return shouldDropParticle(x, y, z);
    }

    private int getMaxPerFrame() {
        return 256;
    }

    public void beginFrame() {
        totalDropped += droppedThisFrame;
        spawnedThisFrame = 0;
        droppedThisFrame = 0;
    }

    public int getDroppedThisFrame() { return droppedThisFrame; }
    public int getTotalDropped() { return totalDropped; }

    public void resetCounters() {
        spawnedThisFrame = 0;
        droppedThisFrame = 0;
        totalDropped = 0;
    }
}
