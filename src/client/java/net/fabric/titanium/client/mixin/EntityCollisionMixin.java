package net.fabric.titanium.client.mixin;

import net.fabric.titanium.client.TitaniumClientState;
import net.fabric.titanium.config.TiOptions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collections;
import java.util.List;

@Mixin(Entity.class)
public class EntityCollisionMixin {

    @Inject(at = @At("HEAD"), method = "collectAllColliders", cancellable = true)
    private static void titanium$skipStationaryEntityColliders(
            Entity entity, net.minecraft.world.level.Level level,
            net.minecraft.world.phys.AABB aabb,
            CallbackInfoReturnable<List<VoxelShape>> cir) {
        if (!TiOptions.COLLISION_OPTIMIZATION.getValue()) return;

        Vec3 velocity = entity.getDeltaMovement();
        double velSq = velocity.x * velocity.x + velocity.y * velocity.y + velocity.z * velocity.z;
        if (velSq < 0.0001) {
            TitaniumClientState state = TitaniumClientState.get();
            if (state.isValid()) {
                double dx = entity.getX() - state.camX();
                double dy = entity.getY() - state.camY();
                double dz = entity.getZ() - state.camZ();
                if (dx * dx + dy * dy + dz * dz > 4096.0) {
                    cir.setReturnValue(Collections.emptyList());
                }
            }
        }
    }
}
