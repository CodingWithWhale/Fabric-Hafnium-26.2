package net.fabric.titanium.client.mixin;

import net.fabric.titanium.client.TitaniumClientState;
import net.fabric.titanium.config.TiOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.world.level.chunk.LevelChunk$BoundTickingBlockEntity")
public class BlockEntityTickMixin {
    @Inject(at = @At("HEAD"), method = "tick", cancellable = true)
    private void titanium$onBlockEntityTick(CallbackInfo ci) {
        if (!TiOptions.BLOCK_ENTITY_CULLING.getValue()) return;

        TitaniumClientState state = TitaniumClientState.get();
        if (!state.isValid()) return;

        TickingBlockEntity self = (TickingBlockEntity) (Object) this;

        BlockPos pos = self.getPos();
        double camX = state.camX();
        double camY = state.camY();
        double camZ = state.camZ();

        double dx = pos.getX() + 0.5 - camX;
        double dy = pos.getY() + 0.5 - camY;
        double dz = pos.getZ() + 0.5 - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;

        double maxDist = TiOptions.ENTITY_CULL_DISTANCE.getValue() * 0.5;
        if (distSq > maxDist * maxDist) {
            ci.cancel();
        }
    }
}
