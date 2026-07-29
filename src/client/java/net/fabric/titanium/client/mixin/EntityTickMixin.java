package net.fabric.titanium.client.mixin;

import net.fabric.titanium.client.TitaniumClientState;
import net.fabric.titanium.config.TiOptions;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityTickMixin {
    @Inject(at = @At("HEAD"), method = "tick", cancellable = true)
    private void titanium$onEntityTick(CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (!self.level().isClientSide()) return;
        if (!TiOptions.AI_PATHFINDING_THROTTLING.getValue()) return;

        TitaniumClientState state = TitaniumClientState.get();
        if (!state.isValid()) return;

        double dx = self.getX() - state.camX();
        double dy = self.getY() - state.camY();
        double dz = self.getZ() - state.camZ();
        double distSq = dx * dx + dy * dy + dz * dz;

        double cullDist = TiOptions.ENTITY_CULL_DISTANCE.getValue();
        if (distSq > cullDist * cullDist) {
            self.tickCount++;
            ci.cancel();
        }
    }
}
