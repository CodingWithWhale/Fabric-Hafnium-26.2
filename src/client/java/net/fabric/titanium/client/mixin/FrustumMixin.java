package net.fabric.titanium.client.mixin;

import net.fabric.titanium.config.TiOptions;
import net.fabric.titanium.rendering.culling.TitaniumFrustum;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Frustum.class)
public class FrustumMixin {
    @Inject(at = @At("HEAD"), method = "isVisible", cancellable = true)
    private void titanium$onVisibleTest(AABB aabb, CallbackInfoReturnable<Boolean> cir) {
        if (!TiOptions.ADVANCED_FRUSTUM.getValue()) return;

        cir.setReturnValue(TitaniumFrustum.get().isVisible(aabb));
    }
}
