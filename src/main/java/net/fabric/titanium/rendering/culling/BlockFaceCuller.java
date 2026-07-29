package net.fabric.titanium.rendering.culling;

import net.fabric.titanium.config.TiOptions;

public class BlockFaceCuller {
    private static final BlockFaceCuller INSTANCE = new BlockFaceCuller();

    public static BlockFaceCuller get() { return INSTANCE; }

    public boolean shouldCullFace(int blockId, int neighborId, int face) {
        if (!TiOptions.BLOCK_FACE_CULLING.getValue()) return false;
        if (blockId == 0) return false;
        if (neighborId == 0) return false;
        if (isTransparent(blockId)) return false;
        if (isTransparent(neighborId)) return false;
        return blockId == neighborId || isOpaqueFullCube(neighborId);
    }

    public boolean shouldCullWaterFace(int blockId, int neighborId) {
        if (!TiOptions.WATER_OPTIMIZATION.getValue()) return false;
        return blockId == neighborId;
    }

    public boolean shouldCullLeafInterior(int blockId, int neighborId) {
        if (!TiOptions.FAST_LEAVES.getValue()) return false;
        return isLeaf(blockId) && isLeaf(neighborId);
    }

    private boolean isTransparent(int blockId) {
        return blockId == 0;
    }

    private boolean isOpaqueFullCube(int blockId) {
        return blockId != 0 && blockId != 8 && blockId != 9 && blockId != 10 &&
                blockId != 11 && blockId != 17 && blockId != 18 && blockId != 50 &&
                blockId != 51 && blockId != 54 && blockId != 61 && blockId != 62;
    }

    private boolean isLeaf(int blockId) {
        return blockId == 18 || blockId == 161;
    }
}
