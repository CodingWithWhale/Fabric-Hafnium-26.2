package net.fabric.titanium.rendering.entity;

import net.fabric.titanium.config.TiOptions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public class EntityCuller {
    private static final EntityCuller INSTANCE = new EntityCuller();
    private int culledEntities = 0;
    private int culledShadows = 0;
    private int culledBlockEntities = 0;

    public static EntityCuller get() { return INSTANCE; }

    public boolean shouldCullEntity(Entity entity, double camX, double camY, double camZ) {
        if (!TiOptions.ENTITY_CULLING.getValue()) return false;
        if (entity instanceof Player) return false;

        double dx = entity.getX() - camX;
        double dy = entity.getY() - camY;
        double dz = entity.getZ() - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;

        double maxDist = TiOptions.ENTITY_CULL_DISTANCE.getValue();
        if (distSq > maxDist * maxDist) {
            culledEntities++;
            return true;
        }

        if (TiOptions.Y_LEVEL_ENTITY_CULLING.getValue()) {
            double yThreshold = TiOptions.Y_LEVEL_THRESHOLD.getValue();
            if (Math.abs(entity.getY() - camY) > yThreshold) {
                culledEntities++;
                return true;
            }
        }

        return false;
    }

    public boolean shouldCullBlockEntity(double bx, double by, double bz, double camX, double camY, double camZ) {
        if (!TiOptions.BLOCK_ENTITY_CULLING.getValue()) return false;

        double dx = bx - camX;
        double dy = by - camY;
        double dz = bz - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;

        double maxDist = TiOptions.ENTITY_CULL_DISTANCE.getValue() * 0.75;
        if (distSq > maxDist * maxDist) {
            culledBlockEntities++;
            return true;
        }

        return false;
    }

    public boolean shouldCullShadow(Entity entity, double camX, double camY, double camZ) {
        if (!TiOptions.SHADOW_CULLING.getValue()) return false;

        double dx = entity.getX() - camX;
        double dy = entity.getY() - camY;
        double dz = entity.getZ() - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;

        double shadowDist = TiOptions.SHADOW_CULL_DISTANCE.getValue();
        if (distSq > shadowDist * shadowDist) {
            culledShadows++;
            return true;
        }

        return false;
    }

    public int getAnimationUpdateInterval(double entityX, double entityY, double entityZ,
                                          double camX, double camY, double camZ) {
        if (!TiOptions.ENTITY_ANIMATION_LOD.getValue()) return 1;

        double dx = entityX - camX;
        double dy = entityY - camY;
        double dz = entityZ - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;

        if (distSq > 128 * 128) return 4;
        if (distSq > 64 * 64) return 2;
        return 1;
    }

    public List<Entity> sortEntitiesByType(List<Entity> entities) {
        if (!TiOptions.ENTITY_SORT_BATCHING.getValue()) return entities;

        List<Entity> sorted = new ArrayList<>(entities);
        sorted.sort((a, b) -> {
            int cmp = Integer.compare(a.getType().hashCode(), b.getType().hashCode());
            if (cmp != 0) return cmp;
            return Double.compare(
                    a.distanceToSqr(a.getX(), a.getY(), a.getZ()),
                    b.distanceToSqr(b.getX(), b.getY(), b.getZ())
            );
        });
        return sorted;
    }

    public int getCulledEntities() { return culledEntities; }
    public int getCulledShadows() { return culledShadows; }
    public int getCulledBlockEntities() { return culledBlockEntities; }

    public void resetCounters() {
        culledEntities = 0;
        culledShadows = 0;
        culledBlockEntities = 0;
    }
}
