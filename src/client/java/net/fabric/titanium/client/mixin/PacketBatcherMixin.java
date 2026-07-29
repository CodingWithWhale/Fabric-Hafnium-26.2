package net.fabric.titanium.client.mixin;

import net.fabric.titanium.config.TiOptions;
import net.fabric.titanium.network.PacketBatcher;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientCommonPacketListenerImpl.class)
public class PacketBatcherMixin {
    @Inject(at = @At("HEAD"), method = "send(Lnet/minecraft/network/protocol/Packet;)V", cancellable = true)
    private void titanium$onSendPacket(Packet<?> packet, CallbackInfo ci) {
        if (!TiOptions.PACKET_BATCHING.getValue()) return;
        if (PacketBatcher.get().isBypassing()) return;

        PacketBatcher batcher = PacketBatcher.get();
        if (batcher.getSender() == null) {
            batcher.setSender(p -> {
                ClientCommonPacketListenerImpl self = (ClientCommonPacketListenerImpl) (Object) this;
                self.send((Packet<?>) p);
            });
        }

        String name = packet.getClass().getSimpleName();
        boolean instant = name.contains("Hurt") || name.contains("Disconnect") ||
                name.contains("KeepAlive") || name.contains("Chat") ||
                name.contains("PlayerPosition") || name.contains("PlayerRotation");

        if (instant) {
            return;
        }

        batcher.addPacket(packet);
        ci.cancel();
    }
}
