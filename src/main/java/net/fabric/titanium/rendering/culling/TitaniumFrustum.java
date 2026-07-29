package net.fabric.titanium.rendering.culling;

import net.fabric.titanium.config.TiOptions;
import org.joml.FrustumIntersection;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import net.minecraft.world.phys.AABB;

public class TitaniumFrustum {
    private static final TitaniumFrustum INSTANCE = new TitaniumFrustum();
    private final FrustumIntersection intersection = new FrustumIntersection();
    private float expandedMargin = 0.5f;
    private float cameraPitch;
    private float cameraYaw;

    public static TitaniumFrustum get() { return INSTANCE; }

    public void update(Matrix4fc viewProjection) {
        intersection.set(viewProjection);
    }

    public void updateCameraAngles(float pitch, float yaw) {
        this.cameraPitch = pitch;
        this.cameraYaw = yaw;
    }

    public boolean isVisible(AABB box) {
        if (!TiOptions.ADVANCED_FRUSTUM.getValue()) {
            return intersection.intersectAab(
                    (float) box.minX, (float) box.minY, (float) box.minZ,
                    (float) box.maxX, (float) box.maxY, (float) box.maxZ
            ) != FrustumIntersection.OUTSIDE;
        }

        float margin = expandedMargin;
        return intersection.intersectAab(
                (float) box.minX - margin, (float) box.minY - margin, (float) box.minZ - margin,
                (float) box.maxX + margin, (float) box.maxY + margin, (float) box.maxZ + margin
        ) != FrustumIntersection.OUTSIDE;
    }

    public boolean isVisible(double x, double y, double z, double radius) {
        if (!TiOptions.ADVANCED_FRUSTUM.getValue()) {
            return intersection.intersectAab(
                    (float) (x - radius), (float) (y - radius), (float) (z - radius),
                    (float) (x + radius), (float) (y + radius), (float) (z + radius)
            ) != FrustumIntersection.OUTSIDE;
        }
        float r = (float) radius + expandedMargin;
        return intersection.intersectAab(
                (float) x - r, (float) y - r, (float) z - r,
                (float) x + r, (float) y + r, (float) z + r
        ) != FrustumIntersection.OUTSIDE;
    }

    public boolean isVisible(int chunkX, int chunkY, int chunkZ, int size) {
        float minX = chunkX * size;
        float minY = chunkY * size;
        float minZ = chunkZ * size;
        float maxX = minX + size;
        float maxY = minY + size;
        float maxZ = minZ + size;

        float margin = TiOptions.ADVANCED_FRUSTUM.getValue() ? expandedMargin : 0;
        return intersection.intersectAab(
                minX - margin, minY - margin, minZ - margin,
                maxX + margin, maxY + margin, maxZ + margin
        ) != FrustumIntersection.OUTSIDE;
    }

    public float getVisibilityScore(double x, double y, double z, double halfSize) {
        return intersection.intersectAab(
                (float) (x - halfSize), (float) (y - halfSize), (float) (z - halfSize),
                (float) (x + halfSize), (float) (y + halfSize), (float) (z + halfSize)
        );
    }

    public float getCameraPitch() { return cameraPitch; }
    public float getCameraYaw() { return cameraYaw; }

    public void setExpandedMargin(float margin) {
        this.expandedMargin = margin;
    }
}
