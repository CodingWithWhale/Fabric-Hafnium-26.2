package net.fabric.titanium.client.mixin;

import net.fabric.titanium.client.TitaniumClientState;
import net.fabric.titanium.config.TiOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.renderer.CloudRenderer")
public class CloudRendererMixin {
    @Inject(at = @At("HEAD"), method = "render", cancellable = true)
    private void titanium$onCloudRender(int cloudLevel, net.minecraft.client.CloudStatus status,
                                         float thickness, int color, net.minecraft.world.phys.Vec3 pos,
                                         long time, float partialTick, CallbackInfo ci) {
        if (!TiOptions.FOG_CULLING.getValue()) return;

        TitaniumClientState state = TitaniumClientState.get();
        if (!state.isValid()) return;

        if (state.camY() < cloudLevel - 20) {
            ci.cancel();
        }
    }
}
