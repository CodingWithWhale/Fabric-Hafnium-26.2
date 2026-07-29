package net.fabric.titanium.client.mixin;

import net.fabric.titanium.client.TitaniumClientState;
import net.fabric.titanium.config.TiConfig;
import net.fabric.titanium.config.TiOptions;
import net.fabric.titanium.rendering.particle.ParticleSpawnLimiter;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public class ParticleEngineAddMixin {
    @Unique private static final ThreadLocal<String> titanium$currentParticleId = new ThreadLocal<>();

    @Inject(at = @At("HEAD"), method = "createParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)Lnet/minecraft/client/particle/Particle;", cancellable = true)
    private void titanium$onCreateParticle(ParticleOptions options, double x, double y, double z,
                                           double xa, double ya, double za,
                                           CallbackInfoReturnable<Particle> cir) {
        TiConfig config = TiConfig.get();
        if (config.isCustomParticlesMode()) {
            var key = BuiltInRegistries.PARTICLE_TYPE.getKey(options.getType());
            if (key != null) {
                String id = key.toString();
                titanium$currentParticleId.set(id);
                if (config.isParticleDisabled(id)) {
                    titanium$currentParticleId.set(null);
                    cir.setReturnValue(null);
                }
            } else {
                titanium$currentParticleId.set(null);
            }
        } else {
            titanium$currentParticleId.set(null);
        }
    }

    @Inject(at = @At("HEAD"), method = "add(Lnet/minecraft/client/particle/Particle;)V", cancellable = true)
    private void titanium$onAddParticle(Particle particle, CallbackInfo ci) {
        String particleId = titanium$currentParticleId.get();
        titanium$currentParticleId.remove();

        TiConfig config = TiConfig.get();
        if (config.isCustomParticlesMode() && particleId != null && config.isParticleDisabled(particleId)) {
            ci.cancel();
            return;
        }

        if (!TiOptions.PARTICLE_CULLING.getValue()) return;

        TitaniumClientState state = TitaniumClientState.get();
        if (!state.isValid()) return;

        AABB bb = particle.getBoundingBox();
        double px = (bb.minX + bb.maxX) * 0.5;
        double py = (bb.minY + bb.maxY) * 0.5;
        double pz = (bb.minZ + bb.maxZ) * 0.5;

        if (ParticleSpawnLimiter.get().shouldDropParticleFar(px, py, pz, state.camX(), state.camY(), state.camZ())) {
            ci.cancel();
        }
    }
}
