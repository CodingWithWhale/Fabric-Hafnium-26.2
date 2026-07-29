package net.fabric.titanium.rendering.buffer;

import java.util.concurrent.ConcurrentLinkedQueue;

public class BufferPool {
    private static final BufferPool INSTANCE = new BufferPool();
    private final ConcurrentLinkedQueue<float[]> floatPool = new ConcurrentLinkedQueue<>();
    private final ConcurrentLinkedQueue<int[]> intPool = new ConcurrentLinkedQueue<>();
    private final ConcurrentLinkedQueue<byte[]> bytePool = new ConcurrentLinkedQueue<>();

    private static final int MAX_POOL_SIZE = 64;

    public static BufferPool get() { return INSTANCE; }

    public float[] borrowFloats(int size) {
        float[] arr = floatPool.poll();
        if (arr != null && arr.length >= size) return arr;
        return new float[size];
    }

    public void returnFloats(float[] arr) {
        if (arr != null && floatPool.size() < MAX_POOL_SIZE) {
            floatPool.offer(arr);
        }
    }

    public int[] borrowInts(int size) {
        int[] arr = intPool.poll();
        if (arr != null && arr.length >= size) return arr;
        return new int[size];
    }

    public void returnInts(int[] arr) {
        if (arr != null && intPool.size() < MAX_POOL_SIZE) {
            intPool.offer(arr);
        }
    }

    public byte[] borrowBytes(int size) {
        byte[] arr = bytePool.poll();
        if (arr != null && arr.length >= size) return arr;
        return new byte[size];
    }

    public void returnBytes(byte[] arr) {
        if (arr != null && bytePool.size() < MAX_POOL_SIZE) {
            bytePool.offer(arr);
        }
    }

    public void clear() {
        floatPool.clear();
        intPool.clear();
        bytePool.clear();
    }
}
