package net.fabric.titanium.client.chestbake;

import net.fabric.titanium.client.TitaniumClientState;
import net.fabric.titanium.config.TiOptions;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;

public class ChestBakeManager {
    private static final ChestBakeManager INSTANCE = new ChestBakeManager();
    public static final double CHEST_CULL_DISTANCE_SQ = 32.0 * 32.0;

    private ChestBakeManager() {}

    public static ChestBakeManager get() { return INSTANCE; }

    public boolean shouldSkipBER(BlockEntity be) {
        if (!TiOptions.BLOCK_ENTITY_CULLING.getValue()) return false;

        TitaniumClientState state = TitaniumClientState.get();
        if (!state.isValid()) return false;

        double dx = be.getBlockPos().getX() + 0.5 - state.camX();
        double dy = be.getBlockPos().getY() + 0.5 - state.camY();
        double dz = be.getBlockPos().getZ() + 0.5 - state.camZ();
        double distSq = dx * dx + dy * dy + dz * dz;

        if (distSq <= CHEST_CULL_DISTANCE_SQ) return false;

        if (be instanceof LidBlockEntity lid) {
            float openness = lid.getOpenNess(1.0f);
            if (openness < 0.01f) {
                return true;
            }
        }

        return false;
    }
}
