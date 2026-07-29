package net.fabric.titanium.client.mixin;

import net.fabric.titanium.client.TitaniumClientState;
import net.fabric.titanium.config.TiOptions;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class BlockEffectMixin {

    @Inject(at = @At("HEAD"), method = "applyEffectsFromBlocksForLastMovements", cancellable = true)
    private void titanium$skipDistantBlockEffects(CallbackInfo ci) {
        if (!TiOptions.COLLISION_OPTIMIZATION.getValue()) return;

        TitaniumClientState state = TitaniumClientState.get();
        if (!state.isValid()) return;

        Entity self = (Entity) (Object) this;
        double dx = self.getX() - state.camX();
        double dy = self.getY() - state.camY();
        double dz = self.getZ() - state.camZ();
        double distSq = dx * dx + dy * dy + dz * dz;

        if (distSq > 4096.0) {
            ci.cancel();
        }
    }
}
