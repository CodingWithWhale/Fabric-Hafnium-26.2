package net.fabric.titanium.rendering.texture;

import net.fabric.titanium.config.TiOptions;

import java.util.HashMap;
import java.util.Map;

public class TextureAnimator {
    private static final TextureAnimator INSTANCE = new TextureAnimator();
    private final Map<Integer, Boolean> visibilityMap = new HashMap<>();
    private final Map<Integer, Long> lastUploadTime = new HashMap<>();
    private boolean[] visibilityArray = new boolean[256];

    private static final long MIN_UPLOAD_INTERVAL_NS = 50_000_000;

    public static TextureAnimator get() { return INSTANCE; }

    public void setVisible(int textureIndex, boolean visible) {
        if (textureIndex >= 0 && textureIndex < 256) {
            visibilityMap.put(textureIndex, visible);
            visibilityArray[textureIndex] = visible;
        }
    }

    public boolean shouldAnimate(int textureIndex) {
        if (!TiOptions.VISIBLE_TEXTURE_ANIMATION.getValue()) return true;
        if (textureIndex < 0 || textureIndex >= 256) return true;
        return visibilityMap.getOrDefault(textureIndex, true);
    }

    public boolean shouldUpload(int textureIndex) {
        if (!TiOptions.ANIMATED_TEXTURE_GPU_CACHE.getValue()) return true;

        long now = System.nanoTime();
        Long lastTime = lastUploadTime.get(textureIndex);
        if (lastTime != null && (now - lastTime) < MIN_UPLOAD_INTERVAL_NS) {
            return false;
        }
        lastUploadTime.put(textureIndex, now);
        return true;
    }

    public boolean[] getVisibilityArray() {
        return visibilityArray;
    }

    public void reset() {
        visibilityMap.clear();
        lastUploadTime.clear();
    }
}
