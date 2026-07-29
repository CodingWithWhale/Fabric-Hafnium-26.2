package net.fabric.titanium.client.mixin;

import net.fabric.titanium.rendering.culling.TitaniumFrustum;
import net.fabric.titanium.rendering.lighting.LightmapCache;
import net.fabric.titanium.rendering.lighting.SkyColorCache;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public class CameraMixin {
    @Inject(at = @At("RETURN"), method = "update")
    private void titanium$onCameraUpdate(DeltaTracker deltaTracker, CallbackInfo ci) {
        Camera self = (Camera) (Object) this;
        TitaniumFrustum.get().updateCameraAngles(self.xRot(), self.yRot());
    }
}
