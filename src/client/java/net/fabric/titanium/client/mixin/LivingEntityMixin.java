package net.fabric.titanium.client.mixin;

import net.fabric.titanium.client.TitaniumClientState;
import net.fabric.titanium.config.TiOptions;
import net.fabric.titanium.entity.EntityTickOptimizer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @Inject(at = @At("HEAD"), method = "aiStep", cancellable = true)
    private void titanium$onAiStep(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!self.level().isClientSide()) return;

        TitaniumClientState state = TitaniumClientState.get();
        if (!state.isValid()) return;

        if (EntityTickOptimizer.get().shouldThrottleAI(
                self.getX(), self.getY(), self.getZ(),
                state.camX(), state.camY(), state.camZ(),
                self.tickCount)) {
            ci.cancel();
        }
    }
}
