package net.fabric.titanium.rendering.chunk;

import net.fabric.titanium.config.TiOptions;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class DrawCallBatcher {
    private static final DrawCallBatcher INSTANCE = new DrawCallBatcher();
    private final ConcurrentLinkedQueue<DrawCall> pendingCalls = new ConcurrentLinkedQueue<>();
    private final AtomicInteger suppressedFlushes = new AtomicInteger(0);
    private int totalDrawCalls = 0;
    private int batchedDrawCalls = 0;

    public static DrawCallBatcher get() { return INSTANCE; }

    public void addDrawCall(int layer, int startVertex, int vertexCount, int textureId, int shaderId) {
        if (!TiOptions.DRAW_CALL_BATCHING.getValue()) {
            pendingCalls.offer(new DrawCall(layer, startVertex, vertexCount, textureId, shaderId));
            return;
        }

        DrawCall last = pendingCalls.peek();
        if (last != null && last.layer == layer && last.textureId == textureId &&
                last.shaderId == shaderId && last.startVertex + last.vertexCount == startVertex) {
            last.vertexCount += vertexCount;
            suppressedFlushes.incrementAndGet();
            batchedDrawCalls++;
        } else {
            pendingCalls.offer(new DrawCall(layer, startVertex, vertexCount, textureId, shaderId));
            totalDrawCalls++;
        }
    }

    public DrawCall poll() {
        return pendingCalls.poll();
    }

    public boolean hasPending() {
        return !pendingCalls.isEmpty();
    }

    public void clear() {
        pendingCalls.clear();
    }

    public int getSuppressedFlushes() { return suppressedFlushes.getAndSet(0); }
    public int getTotalDrawCalls() { return totalDrawCalls; }
    public int getBatchedDrawCalls() { return batchedDrawCalls; }

    public static class DrawCall {
        int layer;
        int startVertex;
        int vertexCount;
        int textureId;
        int shaderId;

        DrawCall(int layer, int startVertex, int vertexCount, int textureId, int shaderId) {
            this.layer = layer;
            this.startVertex = startVertex;
            this.vertexCount = vertexCount;
            this.textureId = textureId;
            this.shaderId = shaderId;
        }
    }
}
