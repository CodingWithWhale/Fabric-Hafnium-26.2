package net.fabric.titanium.client.mixin;

import net.fabric.titanium.rendering.chunk.CompileBudgetTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.renderer.chunk.SectionRenderDispatcher")
public class SectionRenderDispatcherMixin {
    @Inject(at = @At("HEAD"), method = "runTask", cancellable = true)
    private void titanium$limitCompileBudget(CallbackInfo ci) {
        CompileBudgetTracker budget = CompileBudgetTracker.get();
        if (!budget.canCompile()) {
            ci.cancel();
        } else {
            budget.onCompileStart();
        }
    }
}
