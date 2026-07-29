package net.fabric.titanium.client.mixin;

import net.fabric.titanium.client.TitaniumClientState;
import net.fabric.titanium.config.TiOptions;
import net.fabric.titanium.rendering.particle.ParticleOptimizer;
import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Particle.class)
public class ParticleEngineMixin {
    @Shadow protected double x;
    @Shadow protected double y;
    @Shadow protected double z;

    @Inject(at = @At("HEAD"), method = "tick")
    private void titanium$onParticleTick(CallbackInfo ci) {
        if (!TiOptions.PARTICLE_CULLING.getValue() && !TiOptions.WEATHER_PARTICLE_CULLING.getValue()) return;

        Particle self = (Particle) (Object) this;
        if (!self.isAlive()) return;

        TitaniumClientState state = TitaniumClientState.get();
        if (!state.isValid()) return;

        double camX = state.camX();
        double camY = state.camY();
        double camZ = state.camZ();

        if (TiOptions.PARTICLE_CULLING.getValue() &&
                ParticleOptimizer.get().shouldCullParticle(x, y, z, camX, camY, camZ)) {
            self.remove();
            return;
        }

        if (TiOptions.WEATHER_PARTICLE_CULLING.getValue()) {
            String className = self.getClass().getSimpleName();
            if (ParticleOptimizer.get().shouldCullWeatherParticle(className, camX, camY, camZ, x, y, z)) {
                self.remove();
            }
        }
    }
}
