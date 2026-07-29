package net.fabric.titanium.client.mixin;

import net.minecraft.client.gui.components.debug.DebugEntryVersion;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(DebugEntryVersion.class)
public class DebugEntryVersionMixin {
    @ModifyArg(
        method = "display",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/debug/DebugScreenDisplayer;addPriorityLine(Ljava/lang/String;)V"
        ),
        index = 0
    )
    private String addTitaniumVersion(String original) {
        return original + " Titanium 0.1.0";
    }
}
