package net.fabric.titanium.entity;

import net.fabric.titanium.config.TiOptions;

public class EntityTickOptimizer {
    private static final EntityTickOptimizer INSTANCE = new EntityTickOptimizer();
    private int skippedAiTicks = 0;
    private int skippedCollisions = 0;
    private int skippedTicks = 0;
    private int reducedTicks = 0;

    public static EntityTickOptimizer get() { return INSTANCE; }

    public boolean shouldThrottleAI(double entityX, double entityY, double entityZ,
                                     double camX, double camY, double camZ, int tickCount) {
        if (!TiOptions.AI_PATHFINDING_THROTTLING.getValue()) return false;

        double dx = entityX - camX;
        double dy = entityY - camY;
        double dz = entityZ - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;

        double throttleDist = TiOptions.AI_THROTTLE_DISTANCE.getValue();
        if (distSq > throttleDist * throttleDist) {
            int rate = TiOptions.AI_THROTTLE_RATE.getValue();
            if (tickCount % rate != 0) {
                skippedAiTicks++;
                return true;
            }
        }

        return false;
    }

    public boolean shouldSkipTick(double entityX, double entityY, double entityZ,
                                   double camX, double camY, double camZ) {
        if (!TiOptions.AI_PATHFINDING_THROTTLING.getValue()) return false;

        double dx = entityX - camX;
        double dy = entityY - camY;
        double dz = entityZ - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;

        double cullDist = TiOptions.ENTITY_CULL_DISTANCE.getValue();
        if (distSq > cullDist * cullDist) {
            skippedTicks++;
            return true;
        }

        return false;
    }

    public boolean shouldReduceTickRate(double entityX, double entityY, double entityZ,
                                         double camX, double camY, double camZ, int tickCount) {
        if (!TiOptions.AI_PATHFINDING_THROTTLING.getValue()) return false;

        double dx = entityX - camX;
        double dy = entityY - camY;
        double dz = entityZ - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;

        double throttleDist = TiOptions.AI_THROTTLE_DISTANCE.getValue();
        double cullDist = TiOptions.ENTITY_CULL_DISTANCE.getValue();

        if (distSq > throttleDist * throttleDist && distSq <= cullDist * cullDist) {
            int rate = TiOptions.AI_THROTTLE_RATE.getValue();
            if (tickCount % rate != 0) {
                reducedTicks++;
                return true;
            }
        }

        return false;
    }

    public boolean shouldOptimizeCollision(double entityX, double entityY, double entityZ,
                                            double camX, double camY, double camZ) {
        if (!TiOptions.COLLISION_OPTIMIZATION.getValue()) return false;

        double dx = entityX - camX;
        double dy = entityY - camY;
        double dz = entityZ - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;

        if (distSq > 96 * 96) {
            skippedCollisions++;
            return true;
        }

        return false;
    }

    public int getSkippedAiTicks() { return skippedAiTicks; }
    public int getSkippedCollisions() { return skippedCollisions; }
    public int getSkippedTicks() { return skippedTicks; }
    public int getReducedTicks() { return reducedTicks; }

    public void resetCounters() {
        skippedAiTicks = 0;
        skippedCollisions = 0;
        skippedTicks = 0;
        reducedTicks = 0;
    }
}
