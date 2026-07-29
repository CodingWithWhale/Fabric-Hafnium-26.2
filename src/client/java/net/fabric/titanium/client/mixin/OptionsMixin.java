package net.fabric.titanium.client.mixin;

import net.fabric.titanium.config.TiConfig;
import net.fabric.titanium.config.TiOptions;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Options.class)
public class OptionsMixin {
    @Inject(at = @At("RETURN"), method = "load")
    private void titanium$onLoad(CallbackInfo ci) {
        TiConfig.get().load();
    }

    @Inject(at = @At("HEAD"), method = "save")
    private void titanium$onSave(CallbackInfo ci) {
        if (TiOptions.isDirty()) {
            TiConfig.get().save();
        }
    }
}
