package net.fabric.titanium.network;

import net.fabric.titanium.config.TiOptions;

public class CompressionTuner {
    private static final CompressionTuner INSTANCE = new CompressionTuner();
    private int skippedCompressions = 0;
    private int totalPackets = 0;

    private static final int COMPRESSION_THRESHOLD = 512;

    public static CompressionTuner get() { return INSTANCE; }

    public boolean shouldSkipCompression(int packetSizeBytes) {
        if (!TiOptions.COMPRESSION_TUNING.getValue()) return false;

        totalPackets++;
        if (packetSizeBytes < COMPRESSION_THRESHOLD) {
            skippedCompressions++;
            return true;
        }
        return false;
    }

    public int getSkippedCompressions() { return skippedCompressions; }
    public int getTotalPackets() { return totalPackets; }
}
