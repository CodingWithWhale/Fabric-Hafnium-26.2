package net.fabric.titanium.network;

import net.fabric.titanium.config.TiOptions;

import java.util.ArrayDeque;
import java.util.function.Consumer;

public class PacketBatcher {
    private static final PacketBatcher INSTANCE = new PacketBatcher();
    private final ArrayDeque<Object> pendingPackets = new ArrayDeque<>(64);
    private Consumer<Object> sender;
    private long lastFlushTime = 0;
    private int batchedPackets = 0;
    private int flushedBatches = 0;
    private boolean bypassing = false;

    private static final long MAX_FLUSH_INTERVAL_NS = 5_000_000;
    private static final int MAX_BATCH_SIZE = 64;

    public static PacketBatcher get() { return INSTANCE; }

    public void setSender(Consumer<Object> sender) {
        this.sender = sender;
    }

    public boolean isBypassing() { return bypassing; }
    public Consumer<Object> getSender() { return sender; }

    public void addPacket(Object packet) {
        if (bypassing) return;

        if (!TiOptions.PACKET_BATCHING.getValue() || sender == null) return;

        if (isInstantPacket(packet)) {
            return;
        }

        pendingPackets.addLast(packet);
        batchedPackets++;

        long now = System.nanoTime();
        if (pendingPackets.size() >= MAX_BATCH_SIZE || (now - lastFlushTime) > MAX_FLUSH_INTERVAL_NS) {
            flush();
        }
    }

    public void flush() {
        if (pendingPackets.isEmpty()) return;
        if (sender == null) {
            pendingPackets.clear();
            return;
        }

        flushedBatches++;
        lastFlushTime = System.nanoTime();
        bypassing = true;
        try {
            while (!pendingPackets.isEmpty()) {
                sender.accept(pendingPackets.pollFirst());
            }
        } finally {
            bypassing = false;
        }
    }

    private boolean isInstantPacket(Object packet) {
        String name = packet.getClass().getSimpleName();
        return name.contains("Hurt") || name.contains("Disconnect") ||
                name.contains("KeepAlive") || name.contains("Chat") ||
                name.contains("PlayerPosition") || name.contains("PlayerRotation");
    }

    public int getBatchedPackets() { return batchedPackets; }
    public int getFlushedBatches() { return flushedBatches; }

    public void resetCounters() {
        batchedPackets = 0;
        flushedBatches = 0;
    }
}
