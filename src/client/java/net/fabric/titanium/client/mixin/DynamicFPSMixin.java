package net.fabric.titanium.client.mixin;

import net.fabric.titanium.rendering.frame.DynamicFPS;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class DynamicFPSMixin {
    @Inject(at = @At("HEAD"), method = "setScreenAndShow")
    private void titanium$onScreenChanged(net.minecraft.client.gui.screens.Screen screen, CallbackInfo ci) {
        DynamicFPS.get().onMenuOpened(screen != null);
    }
}
