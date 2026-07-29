package net.fabric.titanium.client.mixin;

import net.fabric.titanium.client.TitaniumClientState;
import net.fabric.titanium.config.TiOptions;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.renderer.entity.ItemFrameRenderer")
public class ItemFrameRendererMixin {
    @Inject(at = @At("HEAD"), method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemFrameRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", cancellable = true)
    private void titanium$skipDistantItemFrames(ItemFrameRenderState state, PoseStack poseStack,
                                                 SubmitNodeCollector collector, CameraRenderState cameraState,
                                                 CallbackInfo ci) {
        if (!TiOptions.ENTITY_CULLING.getValue()) return;

        TitaniumClientState cs = TitaniumClientState.get();
        if (!cs.isValid()) return;

        double dx = state.x - cs.camX();
        double dy = state.y - cs.camY();
        double dz = state.z - cs.camZ();
        double distSq = dx * dx + dy * dy + dz * dz;

        double maxDist = TiOptions.ENTITY_CULL_DISTANCE.getValue() * 0.5;
        if (distSq > maxDist * maxDist) {
            ci.cancel();
        }
    }
}
