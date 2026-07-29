package net.fabric.titanium.rendering.culling;

import net.fabric.titanium.config.TiOptions;
import it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;

public class OcclusionGraph {
    private static final OcclusionGraph INSTANCE = new OcclusionGraph();
    private final LongOpenHashSet visited = new LongOpenHashSet(4096);
    private final ObjectArrayList<long[]> queue = new ObjectArrayList<>(1024);
    private volatile boolean asyncEnabled;

    private static final int POOL_SIZE = 2048;
    private final long[][] pool = new long[POOL_SIZE][];
    private int poolIndex = 0;

    public static OcclusionGraph get() { return INSTANCE; }

    public LongOpenHashSet computeVisible(int originX, int originY, int originZ,
                                          int renderDistance, TitaniumFrustum frustum) {
        visited.clear();
        queue.clear();
        poolIndex = 0;

        long originKey = sectionKey(originX, originY, originZ);
        visited.add(originKey);
        queue.add(allocEntry(originX, originY, originZ, 0));

        int maxSteps = renderDistance * 2;

        while (!queue.isEmpty()) {
            long[] current = queue.remove(0);
            int cx = (int) current[0];
            int cy = (int) current[1];
            int cz = (int) current[2];
            int steps = (int) current[3];

            if (steps >= maxSteps) continue;

            if (!frustum.isVisible(cx * 16, cy * 16, cz * 16, 16)) continue;

            if (TiOptions.SLOPE_REFINEMENT.getValue() && steps > 2) {
                float pitch = frustum.getCameraPitch();
                if (pitch < -60 && cy < originY) continue;
                if (pitch > 60 && cy > originY) continue;
            }

            for (int[] dir : DIRECTIONS) {
                int nx = cx + dir[0];
                int ny = cy + dir[1];
                int nz = cz + dir[2];

                long key = sectionKey(nx, ny, nz);
                if (visited.contains(key)) continue;
                if (ny < -4 || ny > 19) continue;

                visited.add(key);
                queue.add(allocEntry(nx, ny, nz, steps + 1));
            }
        }

        return visited;
    }

    public boolean isSectionVisible(LongOpenHashSet visibleSections, int x, int y, int z) {
        return visibleSections.contains(sectionKey(x, y, z));
    }

    private long[] allocEntry(int x, int y, int z, int w) {
        if (poolIndex < POOL_SIZE) {
            long[] e = pool[poolIndex];
            if (e == null) {
                e = new long[4];
                pool[poolIndex] = e;
            }
            e[0] = x;
            e[1] = y;
            e[2] = z;
            e[3] = w;
            poolIndex++;
            return e;
        }
        return new long[]{x, y, z, w};
    }

    private long sectionKey(int x, int y, int z) {
        return ((long) (x + 32768) << 32) | ((long) (y + 32768) << 16) | (z + 32768);
    }

    private static final int[][] DIRECTIONS = {
            {1, 0, 0}, {-1, 0, 0},
            {0, 1, 0}, {0, -1, 0},
            {0, 0, 1}, {0, 0, -1}
    };

    public void clear() {
        visited.clear();
        queue.clear();
        poolIndex = 0;
    }
}
