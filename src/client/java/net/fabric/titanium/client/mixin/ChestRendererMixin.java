package net.fabric.titanium.client.mixin;

import net.fabric.titanium.client.TitaniumClientState;
import net.fabric.titanium.client.chestbake.ChestBakeManager;
import net.fabric.titanium.config.TiOptions;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.renderer.blockentity.ChestRenderer")
public class ChestRendererMixin {
    @Inject(at = @At("HEAD"), method = "submit(Lnet/minecraft/client/renderer/blockentity/state/ChestRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", cancellable = true)
    private void titanium$skipDistantChests(ChestRenderState state, PoseStack poseStack,
                                             SubmitNodeCollector collector, CameraRenderState cameraState,
                                             CallbackInfo ci) {
        if (!TiOptions.BLOCK_ENTITY_CULLING.getValue()) return;

        TitaniumClientState cs = TitaniumClientState.get();
        if (!cs.isValid()) return;

        double dx = state.blockPos.getX() + 0.5 - cs.camX();
        double dy = state.blockPos.getY() + 0.5 - cs.camY();
        double dz = state.blockPos.getZ() + 0.5 - cs.camZ();
        double distSq = dx * dx + dy * dy + dz * dz;

        if (distSq > ChestBakeManager.CHEST_CULL_DISTANCE_SQ && state.open < 0.01f) {
            ci.cancel();
        }
    }
}
