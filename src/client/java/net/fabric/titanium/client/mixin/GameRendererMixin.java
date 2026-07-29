package net.fabric.titanium.client.mixin;

import net.fabric.titanium.rendering.culling.TitaniumFrustum;
import net.fabric.titanium.rendering.frame.DynamicFPS;
import net.fabric.titanium.rendering.frame.VRRPacing;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(at = @At("HEAD"), method = "renderLevel")
    private void titanium$onRenderLevel(DeltaTracker deltaTracker, CallbackInfo ci) {
        VRRPacing.get().onFramePresent();
    }
}
