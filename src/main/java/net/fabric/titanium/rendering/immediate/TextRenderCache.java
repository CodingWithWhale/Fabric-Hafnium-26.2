package net.fabric.titanium.rendering.immediate;

import net.fabric.titanium.config.TiOptions;

import java.util.concurrent.ConcurrentHashMap;

public class TextRenderCache {
    private static final TextRenderCache INSTANCE = new TextRenderCache();
    private final ConcurrentHashMap<String, Integer> widthCache = new ConcurrentHashMap<>(256);
    private final ConcurrentHashMap<Long, float[]> layoutCache = new ConcurrentHashMap<>(128);

    public static TextRenderCache get() { return INSTANCE; }

    public int getCachedWidth(String text, int fontSize) {
        if (!TiOptions.TEXT_RENDER_CACHE.getValue()) return -1;
        Long key = ((long) text.hashCode() << 32) | fontSize;
        Integer cached = widthCache.get(text);
        return cached != null ? cached : -1;
    }

    public void cacheWidth(String text, int fontSize, int width) {
        if (!TiOptions.TEXT_RENDER_CACHE.getValue()) return;
        if (widthCache.size() > 4096) widthCache.clear();
        widthCache.put(text, width);
    }

    public void invalidate() {
        widthCache.clear();
        layoutCache.clear();
    }
}
