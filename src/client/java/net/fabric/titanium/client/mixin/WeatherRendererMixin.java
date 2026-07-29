package net.fabric.titanium.client.mixin;

import net.fabric.titanium.client.TitaniumClientState;
import net.fabric.titanium.config.TiOptions;
import net.minecraft.client.renderer.state.level.WeatherRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.renderer.WeatherEffectRenderer")
public class WeatherRendererMixin {
    @Inject(at = @At("HEAD"), method = "render", cancellable = true)
    private void titanium$onWeatherRender(net.minecraft.world.phys.Vec3 cameraPos,
                                           WeatherRenderState weatherState, CallbackInfo ci) {
        if (!TiOptions.WEATHER_PARTICLE_CULLING.getValue()) return;

        TitaniumClientState state = TitaniumClientState.get();
        if (!state.isValid()) return;

        if (state.camY() < -5) {
            ci.cancel();
        }
    }
}
