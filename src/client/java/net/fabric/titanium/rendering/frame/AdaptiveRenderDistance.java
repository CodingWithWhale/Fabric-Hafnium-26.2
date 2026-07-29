package net.fabric.titanium.rendering.frame;

import net.fabric.titanium.config.TiOptions;
import net.minecraft.client.Minecraft;

public class AdaptiveRenderDistance {
    private static final AdaptiveRenderDistance INSTANCE = new AdaptiveRenderDistance();
    private int baseRenderDistance = 12;
    private int currentRenderDistance = 12;
    private double smoothedFrameTime = 16.67;
    private double targetFrameTime = 16.67;
    private final double smoothingFactor = 0.05;
    private long lastAdjustment = 0;

    public static AdaptiveRenderDistance get() { return INSTANCE; }

    public void setBaseRenderDistance(int distance) {
        this.baseRenderDistance = distance;
        this.currentRenderDistance = distance;
    }

    public void updateFrameTime(double frameTimeMs) {
        if (!TiOptions.ADAPTIVE_RENDER_DISTANCE.getValue()) return;

        smoothedFrameTime = smoothedFrameTime * (1.0 - smoothingFactor) + frameTimeMs * smoothingFactor;

        long now = System.currentTimeMillis();
        if (now - lastAdjustment < 2000) return;
        lastAdjustment = now;

        double headroom = targetFrameTime / smoothedFrameTime;
        int oldDistance = currentRenderDistance;

        if (headroom < 0.8 && currentRenderDistance > 4) {
            currentRenderDistance = Math.max(4, currentRenderDistance - 1);
        } else if (headroom > 1.25 && currentRenderDistance < baseRenderDistance + 4) {
            currentRenderDistance = Math.min(baseRenderDistance + 4, currentRenderDistance + 1);
        }

        if (oldDistance != currentRenderDistance) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.options != null) {
                mc.options.renderDistance().set(currentRenderDistance);
            }
        }
    }

    public int getEffectiveRenderDistance() {
        if (!TiOptions.ADAPTIVE_RENDER_DISTANCE.getValue()) {
            return baseRenderDistance;
        }
        return currentRenderDistance;
    }

    public double getSmoothedFrameTime() { return smoothedFrameTime; }
    public int getCurrentRenderDistance() { return currentRenderDistance; }
    public void reset() { currentRenderDistance = baseRenderDistance; }
}
