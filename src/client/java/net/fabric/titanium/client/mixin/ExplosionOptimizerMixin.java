package net.fabric.titanium.client.mixin;

import net.fabric.titanium.network.ExplosionOptimizer;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ExplosionOptimizerMixin {
    @Inject(at = @At("HEAD"), method = "handleExplosion")
    private void titanium$onExplosion(ClientboundExplodePacket packet, CallbackInfo ci) {
        ExplosionOptimizer.get().clearChanges();
    }

    @Inject(at = @At("HEAD"), method = "handleBlockUpdate")
    private void titanium$onBlockUpdate(ClientboundBlockUpdatePacket packet, CallbackInfo ci) {
        ExplosionOptimizer.get().onBlockChange(
                packet.getPos().getX() >> 4,
                packet.getPos().getZ() >> 4
        );
    }
}
