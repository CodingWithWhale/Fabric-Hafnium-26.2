package net.fabric.titanium.client.mixin;

import net.fabric.titanium.config.TiOptions;
import net.fabric.titanium.rendering.lighting.LightmapCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Lightmap;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Lightmap.class)
public class LightEngineMixin {
    @Unique
    private double titanium$lastUpdateX = Double.NaN;
    @Unique
    private double titanium$lastUpdateY = Double.NaN;
    @Unique
    private double titanium$lastUpdateZ = Double.NaN;

    @Inject(at = @At("HEAD"), method = "render", cancellable = true)
    private void titanium$onLightmapRender(LightmapRenderState state, CallbackInfo ci) {
        if (!TiOptions.LIGHTMAP_CACHING.getValue()) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        double px = mc.player.getX();
        double py = mc.player.getY();
        double pz = mc.player.getZ();

        double dx = px - titanium$lastUpdateX;
        double dy = py - titanium$lastUpdateY;
        double dz = pz - titanium$lastUpdateZ;

        if (dx * dx + dy * dy + dz * dz < 0.5) {
            ci.cancel();
            return;
        }

        titanium$lastUpdateX = px;
        titanium$lastUpdateY = py;
        titanium$lastUpdateZ = pz;
    }
}
