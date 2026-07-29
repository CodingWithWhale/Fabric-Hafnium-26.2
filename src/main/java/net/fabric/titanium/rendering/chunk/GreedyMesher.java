package net.fabric.titanium.rendering.chunk;

import net.fabric.titanium.config.TiOptions;
import net.fabric.titanium.rendering.buffer.CompactVertexFormat;

import java.util.BitSet;

public class GreedyMesher {
    private final int[] faceMasks = new int[64];

    public int[] mesh(int[] blockIds, int sizeX, int sizeY, int sizeZ,
                      int[][][] aoValues, CompactVertexFormat output) {
        if (!TiOptions.GREEDY_MESHING.getValue()) {
            return meshSimple(blockIds, sizeX, sizeY, sizeZ, aoValues, output);
        }
        return meshGreedy(blockIds, sizeX, sizeY, sizeZ, aoValues, output);
    }

    private int[] meshGreedy(int[] blockIds, int sizeX, int sizeY, int sizeZ,
                             int[][][] aoValues, CompactVertexFormat output) {
        int totalQuads = 0;
        int[] dims = {sizeX, sizeY, sizeZ};

        for (int axis = 0; axis < 3; axis++) {
            int u = (axis + 1) % 3;
            int v = (axis + 2) % 3;

            int[] x = new int[]{0, 0, 0};
            int[] q = new int[]{0, 0, 0};
            int[] mask = new int[dims[u] * dims[v]];

            q[axis] = 1;

            for (x[axis] = -1; x[axis] < dims[axis]; ) {
                int n = 0;
                for (x[v] = 0; x[v] < dims[v]; x[v]++) {
                    for (x[u] = 0; x[u] < dims[u]; x[u]++) {
                        int backId = (x[axis] >= 0) ? getBlock(blockIds, dims, x[0], x[1], x[2]) : 0;
                        int frontId = (x[axis] < dims[axis] - 1) ?
                                getBlock(blockIds, dims, x[0] + q[0], x[1] + q[1], x[2] + q[2]) : 0;

                        boolean backVisible = backId != 0 && (frontId == 0 || backId != frontId);
                        boolean frontVisible = frontId != 0 && (backId == 0 || backId != frontId);

                        if (backVisible && frontVisible) {
                            mask[n] = -backId;
                        } else if (frontVisible) {
                            mask[n] = frontId;
                        } else {
                            mask[n] = 0;
                        }
                        n++;
                    }
                }

                n = 0;
                for (int j = 0; j < dims[v]; j++) {
                    for (int i = 0; i < dims[u]; ) {
                        int val = mask[n];
                        if (val == 0) {
                            i++;
                            n++;
                            continue;
                        }

                        int w = 1;
                        while (i + w < dims[u] && mask[n + w] == val) w++;

                        int h = 1;
                        boolean done = false;
                        while (j + h < dims[v] && !done) {
                            for (int k = 0; k < w; k++) {
                                if (mask[(j + h) * dims[u] + i + k] != val) {
                                    done = true;
                                    break;
                                }
                            }
                            if (!done) h++;
                        }

                        x[u] = i;
                        x[v] = j;

                        int[][] corners = new int[4][3];
                        corners[0] = new int[]{x[0], x[1], x[2]};
                        corners[1] = new int[]{x[0], x[1], x[2]};
                        corners[1][u] += w;
                        corners[2] = new int[]{x[0], x[1], x[2]};
                        corners[2][u] += w;
                        corners[2][v] += h;
                        corners[3] = new int[]{x[0], x[1], x[2]};
                        corners[3][v] += h;

                        boolean flipQuad = false;
                        if (val < 0) {
                            val = -val;
                            flipQuad = true;
                        }

                        int light = 15;
                        float u1 = 0, v1 = 0, u2 = w, v2 = h;

                        output.addVertex(corners[0][0], corners[0][1], corners[0][2], u1, v1, 0xFFFFFFFF, light << 20, q[0], q[1], q[2]);
                        output.addVertex(corners[flipQuad ? 3 : 1][0], corners[flipQuad ? 3 : 1][1], corners[flipQuad ? 3 : 1][2], u2, v1, 0xFFFFFFFF, light << 20, q[0], q[1], q[2]);
                        output.addVertex(corners[2][0], corners[2][1], corners[2][2], u2, v2, 0xFFFFFFFF, light << 20, q[0], q[1], q[2]);
                        output.addVertex(corners[0][0], corners[0][1], corners[0][2], u1, v1, 0xFFFFFFFF, light << 20, q[0], q[1], q[2]);
                        output.addVertex(corners[2][0], corners[2][1], corners[2][2], u2, v2, 0xFFFFFFFF, light << 20, q[0], q[1], q[2]);
                        output.addVertex(corners[flipQuad ? 1 : 3][0], corners[flipQuad ? 1 : 3][1], corners[flipQuad ? 1 : 3][2], u1, v2, 0xFFFFFFFF, light << 20, q[0], q[1], q[2]);

                        totalQuads += 2;

                        for (int dy = 0; dy < h; dy++) {
                            for (int dx = 0; dx < w; dx++) {
                                mask[(j + dy) * dims[u] + i + dx] = 0;
                            }
                        }
                        i += w;
                        n += w;
                    }
                }
                x[axis]++;
            }
        }

        return new int[]{totalQuads};
    }

    private int[] meshSimple(int[] blockIds, int sizeX, int sizeY, int sizeZ,
                             int[][][] aoValues, CompactVertexFormat output) {
        int totalQuads = 0;
        for (int y = 0; y < sizeY; y++) {
            for (int z = 0; z < sizeZ; z++) {
                for (int x = 0; x < sizeX; x++) {
                    int id = getBlock(blockIds, new int[]{sizeX, sizeY, sizeZ}, x, y, z);
                    if (id == 0) continue;

                    for (int face = 0; face < 6; face++) {
                        int nx = FACE_NORMALS[face][0];
                        int ny = FACE_NORMALS[face][1];
                        int nz = FACE_NORMALS[face][2];
                        int nx2 = x + nx, ny2 = y + ny, nz2 = z + nz;
                        if (nx2 >= 0 && nx2 < sizeX && ny2 >= 0 && ny2 < sizeY && nz2 >= 0 && nz2 < sizeZ) {
                            if (getBlock(blockIds, new int[]{sizeX, sizeY, sizeZ}, nx2, ny2, nz2) != 0) continue;
                        }

                        float fx = x, fy = y, fz = z;
                        float[][] verts = FACE_VERTICES[face];
                        for (int i = 0; i < 6; i++) {
                            output.addVertex(fx + verts[i][0], fy + verts[i][1], fz + verts[i][2],
                                    verts[i][3], verts[i][4], 0xFFFFFFFF, 15 << 20, nx, ny, nz);
                        }
                        totalQuads++;
                    }
                }
            }
        }
        return new int[]{totalQuads};
    }

    private int getBlock(int[] ids, int[] dims, int x, int y, int z) {
        if (x < 0 || x >= dims[0] || y < 0 || y >= dims[1] || z < 0 || z >= dims[2]) return 0;
        return ids[y * dims[0] * dims[2] + z * dims[0] + x];
    }

    private static final int[][] FACE_NORMALS = {
            {1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}
    };

    private static final float[][][] FACE_VERTICES = {
            {{1,0,0, 0,0}, {1,1,0, 1,0}, {1,1,1, 1,1}, {1,0,0, 0,0}, {1,1,1, 1,1}, {1,0,1, 0,1}},
            {{0,0,1, 0,0}, {0,1,1, 1,0}, {0,1,0, 1,1}, {0,0,1, 0,0}, {0,1,0, 1,1}, {0,0,0, 0,1}},
            {{0,1,0, 0,0}, {0,1,1, 0,1}, {1,1,1, 1,1}, {0,1,0, 0,0}, {1,1,1, 1,1}, {1,1,0, 1,0}},
            {{0,0,1, 0,0}, {0,0,0, 0,1}, {1,0,0, 1,1}, {0,0,1, 0,0}, {1,0,0, 1,1}, {1,0,1, 1,0}},
            {{0,0,1, 0,0}, {1,0,1, 1,0}, {1,1,1, 1,1}, {0,0,1, 0,0}, {1,1,1, 1,1}, {0,1,1, 0,1}},
            {{1,0,0, 0,0}, {0,0,0, 1,0}, {0,1,0, 1,1}, {1,0,0, 0,0}, {0,1,0, 1,1}, {1,1,0, 0,1}}
    };
}
