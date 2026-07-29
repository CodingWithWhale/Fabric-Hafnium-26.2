package net.fabric.titanium.client.mixin;

import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(TitleScreen.class)
public class TitleScreenMixin {
    private static final Component TITANIUM_COPYRIGHT = Component.literal("26.2 with Titanium 0.1.0");

    @ModifyArg(
        method = "init",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Font;width(Lnet/minecraft/network/chat/FormattedText;)I"
        ),
        index = 0
    )
    private FormattedText measureOurText(FormattedText original) {
        return TITANIUM_COPYRIGHT;
    }

    @ModifyArg(
        method = "init",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/PlainTextButton;<init>(IIIILnet/minecraft/network/chat/Component;Lnet/minecraft/client/gui/components/Button$OnPress;Lnet/minecraft/client/gui/Font;)V"
        ),
        index = 4
    )
    private Component replaceCopyright(Component original) {
        return TITANIUM_COPYRIGHT;
    }
}
