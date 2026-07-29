package net.fabric.titanium.client.mixin;

import net.fabric.titanium.client.TitaniumClientState;
import net.fabric.titanium.config.TiOptions;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher")
public class BlockEntityRenderDispatcherMixin {
    @Inject(at = @At("HEAD"), method = "submit", cancellable = true)
    private void titanium$onSubmit(
            BlockEntityRenderState state,
            com.mojang.blaze3d.vertex.PoseStack poseStack,
            net.minecraft.client.renderer.SubmitNodeCollector collector,
            net.minecraft.client.renderer.state.level.CameraRenderState cameraState,
            CallbackInfo ci) {
        if (!TiOptions.BLOCK_ENTITY_CULLING.getValue()) return;
        if (state.blockPos == null) return;

        TitaniumClientState cs = TitaniumClientState.get();
        if (!cs.isValid()) return;

        double camX = cs.camX();
        double camY = cs.camY();
        double camZ = cs.camZ();

        double dx = state.blockPos.getX() + 0.5 - camX;
        double dy = state.blockPos.getY() + 0.5 - camY;
        double dz = state.blockPos.getZ() + 0.5 - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;

        double maxDist = TiOptions.ENTITY_CULL_DISTANCE.getValue() * 0.75;
        if (distSq > maxDist * maxDist) {
            ci.cancel();
        }
    }
}
