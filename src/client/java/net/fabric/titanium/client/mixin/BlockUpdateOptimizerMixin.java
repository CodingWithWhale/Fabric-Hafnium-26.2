package net.fabric.titanium.client.mixin;

import net.fabric.titanium.config.TiOptions;
import net.fabric.titanium.network.BlockUpdateOptimizer;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class BlockUpdateOptimizerMixin {
    @Inject(at = @At("HEAD"), method = "handleBlockUpdate", cancellable = true)
    private void titanium$onBlockUpdate(ClientboundBlockUpdatePacket packet, CallbackInfo ci) {
        if (!TiOptions.EXPLOSION_OPTIMIZATION.getValue()) return;

        var pos = packet.getPos();
        if (BlockUpdateOptimizer.get().shouldSuppressUpdate(pos.getX(), pos.getY(), pos.getZ())) {
            ci.cancel();
        }
    }
}
