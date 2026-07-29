package net.fabric.titanium.client.mixin;

import net.fabric.titanium.diagnostics.BenchmarkMode;
import net.fabric.titanium.diagnostics.FPSOverlay;
import net.fabric.titanium.diagnostics.ProfilerOverlay;
import net.fabric.titanium.rendering.frame.DynamicFPS;
import net.fabric.titanium.rendering.frame.VRRPacing;
import net.fabric.titanium.core.memory.AllocationTracker;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftClientMixin {
    @Inject(at = @At("HEAD"), method = "tick")
    private void titanium$onTick(CallbackInfo ci) {
        AllocationTracker.get().beginFrame();
    }

    @Inject(at = @At("RETURN"), method = "tick")
    private void titanium$afterTick(CallbackInfo ci) {
        AllocationTracker.get().endFrame();
    }

    @Inject(at = @At("HEAD"), method = "run")
    private void titanium$onRun(CallbackInfo ci) {
        net.fabric.titanium.Titanium.LOGGER.info("Titanium: Minecraft client starting");
    }

    @Inject(at = @At("RETURN"), method = "run")
    private void titanium$onRunEnd(CallbackInfo ci) {
        net.fabric.titanium.threading.TitaniumThreadPool.shutdown();
        net.fabric.titanium.config.TiConfig.get().save();
    }
}
