package net.fabric.titanium.core.memory;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import net.minecraft.world.phys.AABB;

import java.util.ArrayDeque;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public class ObjectPools {
    private static final ConcurrentHashMap<String, ArrayDeque<Object>> POOLS = new ConcurrentHashMap<>();

    @SuppressWarnings("unchecked")
    public static <T> PooledObject<T> borrow(String key, Supplier<T> factory) {
        ArrayDeque<Object> pool = POOLS.computeIfAbsent(key, k -> new ArrayDeque<>());
        Object obj;
        synchronized (pool) {
            obj = pool.pollLast();
        }
        if (obj == null) obj = factory.get();
        @SuppressWarnings("unchecked")
        T typed = (T) obj;
        return new PooledObject<>(key, typed);
    }

    public static PooledObject<AABB> borrowAABB() {
        return borrow("aabb", () -> new AABB(0, 0, 0, 0, 0, 0));
    }

    public static PooledObject<Matrix4f> borrowMatrix4f() {
        return borrow("matrix4f", Matrix4f::new);
    }

    public static PooledObject<Vector3f> borrowVector3f() {
        return borrow("vector3f", Vector3f::new);
    }

    public static PooledObject<Vector4f> borrowVector4f() {
        return borrow("vector4f", Vector4f::new);
    }

    public static void returnAll() {
        // pools retain their objects for reuse
    }

    public static void clear() {
        POOLS.values().forEach(pool -> {
            synchronized (pool) {
                pool.clear();
            }
        });
        POOLS.clear();
    }

    public static long estimatePoolMemory() {
        long total = 0;
        for (ArrayDeque<Object> pool : POOLS.values()) {
            total += pool.size() * 64L;
        }
        return total;
    }

    public static int getPoolSize(String key) {
        ArrayDeque<Object> pool = POOLS.get(key);
        return pool != null ? pool.size() : 0;
    }

    public static class PooledObject<T> implements AutoCloseable {
        private final String key;
        private T object;
        private boolean returned;

        PooledObject(String key, T object) {
            this.key = key;
            this.object = object;
            this.returned = false;
        }

        public T get() {
            return object;
        }

        @Override
        public void close() {
            if (!returned && object != null) {
                returned = true;
                ArrayDeque<Object> pool = POOLS.computeIfAbsent(key, k -> new ArrayDeque<>());
                synchronized (pool) {
                    if (pool.size() < 64) {
                        pool.addLast(object);
                    }
                }
                object = null;
            }
        }
    }
}
