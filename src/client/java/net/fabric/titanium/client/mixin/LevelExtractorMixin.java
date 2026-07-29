package net.fabric.titanium.client.mixin;

import net.fabric.titanium.client.TitaniumClientState;
import net.fabric.titanium.config.TiOptions;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.BlockBreakingRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Iterator;
import java.util.List;

@Mixin(targets = "net.minecraft.client.renderer.extract.LevelExtractor")
public class LevelExtractorMixin {

    @Inject(at = @At("HEAD"), method = "isEntityVisible", cancellable = true)
    private void titanium$isEntityVisible(Entity entity, Frustum frustum,
                                           double camX, double camY, double camZ,
                                           CallbackInfoReturnable<Boolean> cir) {
        if (!TiOptions.ENTITY_CULLING.getValue()) return;
        if (entity instanceof Player) return;

        double dx = entity.getX() - camX;
        double dy = entity.getY() - camY;
        double dz = entity.getZ() - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;
        double maxDist = TiOptions.ENTITY_CULL_DISTANCE.getValue();
        if (distSq > maxDist * maxDist) {
            cir.setReturnValue(false);
            return;
        }

        if (TiOptions.Y_LEVEL_ENTITY_CULLING.getValue()) {
            double yThreshold = TiOptions.Y_LEVEL_THRESHOLD.getValue();
            if (Math.abs(entity.getY() - camY) > yThreshold) {
                cir.setReturnValue(false);
            }
        }
    }

    @Inject(at = @At("HEAD"), method = "extractBlockDestroyAnimation")
    private void titanium$filterBlockBreakAnims(Camera camera, LevelRenderState levelRenderState, CallbackInfo ci) {
        if (!TiOptions.BLOCK_BREAK_CULLING.getValue()) return;

        TitaniumClientState state = TitaniumClientState.get();
        if (!state.isValid()) return;

        double camX = state.camX();
        double camY = state.camY();
        double camZ = state.camZ();

        List<BlockBreakingRenderState> breaks = levelRenderState.blockBreakingRenderStates;
        int size = breaks.size();
        if (size == 0) return;

        double maxDist = TiOptions.ENTITY_CULL_DISTANCE.getValue() * 0.5;
        double maxDistSq = maxDist * maxDist;

        int write = 0;
        for (int read = 0; read < size; read++) {
            BlockBreakingRenderState breakState = breaks.get(read);
            if (breakState == null) continue;
            var pos = breakState.blockPos();
            double dx = pos.getX() + 0.5 - camX;
            double dy = pos.getY() + 0.5 - camY;
            double dz = pos.getZ() + 0.5 - camZ;
            double distSq = dx * dx + dy * dy + dz * dz;
            if (distSq <= maxDistSq) {
                breaks.set(write++, breakState);
            }
        }
        if (write < size) {
            breaks.subList(write, size).clear();
        }
    }
}
