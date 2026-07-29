package net.fabric.titanium.client.mixin;

import net.fabric.titanium.config.TiOptions;
import net.fabric.titanium.rendering.entity.EntityCuller;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.client.renderer.entity.EntityRenderDispatcher")
public class EntityRenderDispatcherMixin {
    @Inject(at = @At("HEAD"), method = "shouldRender", cancellable = true)
    private <E extends Entity> void titanium$shouldRender(E entity, Frustum frustum,
                                                           double camX, double camY, double camZ,
                                                           CallbackInfoReturnable<Boolean> cir) {
        if (EntityCuller.get().shouldCullEntity(entity, camX, camY, camZ)) {
            cir.setReturnValue(false);
        }
    }
}
