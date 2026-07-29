package net.fabric.titanium.diagnostics;

import net.fabric.titanium.config.TiOptions;
import net.fabric.titanium.core.memory.AllocationTracker;
import net.fabric.titanium.core.memory.GCReducer;
import net.fabric.titanium.core.hardware.HardwareDetector;
import net.fabric.titanium.rendering.chunk.ChunkBuildManager;
import net.fabric.titanium.rendering.chunk.DrawCallBatcher;
import net.fabric.titanium.rendering.entity.EntityCuller;
import net.fabric.titanium.rendering.particle.ParticleOptimizer;
import net.fabric.titanium.rendering.immediate.ImmediateModeOptimizer;
import net.fabric.titanium.threading.ChunkBuildScheduler;

import java.util.ArrayList;
import java.util.List;

public class ProfilerOverlay {
    private static final ProfilerOverlay INSTANCE = new ProfilerOverlay();
    private boolean visible = false;
    private long lastUpdate = 0;
    private final List<String> lines = new ArrayList<>();

    private double lastFrameTime = 0;
    private double lastFPS = 0;
    private double minFrameTime = 999;
    private double maxFrameTime = 0;
    private double avgFrameTime = 0;
    private double percentile1FrameTime = 0;
    private final double[] frameTimeHistory = new double[120];
    private int historyIndex = 0;
    private int historyCount = 0;

    public static ProfilerOverlay get() { return INSTANCE; }

    public void updateFrameTime(double frameTimeMs) {
        lastFrameTime = frameTimeMs;
        lastFPS = 1000.0 / Math.max(frameTimeMs, 0.001);

        frameTimeHistory[historyIndex] = frameTimeMs;
        historyIndex = (historyIndex + 1) % frameTimeHistory.length;
        historyCount = Math.min(historyCount + 1, frameTimeHistory.length);

        minFrameTime = Double.MAX_VALUE;
        maxFrameTime = 0;
        double sum = 0;
        for (int i = 0; i < historyCount; i++) {
            double ft = frameTimeHistory[i];
            minFrameTime = Math.min(minFrameTime, ft);
            maxFrameTime = Math.max(maxFrameTime, ft);
            sum += ft;
        }
        avgFrameTime = sum / historyCount;

        double[] sorted = new double[historyCount];
        System.arraycopy(frameTimeHistory, 0, sorted, 0, historyCount);
        java.util.Arrays.sort(sorted);
        int p99idx = (int) (historyCount * 0.01);
        percentile1FrameTime = sorted[Math.min(p99idx, historyCount - 1)];
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public boolean isVisible() { return visible; }

    public List<String> getLines() {
        lines.clear();
        if (!visible) return lines;

        lines.add("=== Titanium Profiler ===");
        lines.add(String.format("FPS: %.0f | Frame: %.1fms", lastFPS, lastFrameTime));
        lines.add(String.format("Min: %.1fms | Avg: %.1fms | Max: %.1fms", minFrameTime, avgFrameTime, maxFrameTime));
        lines.add(String.format("1%% Low: %.1fms", percentile1FrameTime));
        lines.add("--- Memory ---");

        AllocationTracker alloc = AllocationTracker.get();
        lines.add(String.format("Heap: %d/%d MB", alloc.getHeapUsedMB(), alloc.getHeapMaxMB()));
        lines.add(String.format("GC: %d collections, %dms total", alloc.getGcCount(), alloc.getGcTimeMs()));
        lines.add("Alloc Rate: " + alloc.formatAllocRate());

        GCReducer gc = GCReducer.get();
        lines.add("GC Type: " + gc.getDetectedGC());
        lines.add("--- Rendering ---");
        lines.add("Draw Calls: " + DrawCallBatcher.get().getTotalDrawCalls());
        lines.add("Flushes Suppressed: " + DrawCallBatcher.get().getSuppressedFlushes());
        lines.add("Entity Culled: " + EntityCuller.get().getCulledEntities());
        lines.add("Shadow Culled: " + EntityCuller.get().getCulledShadows());
        lines.add("BE Culled: " + EntityCuller.get().getCulledBlockEntities());
        lines.add("Particles Culled: " + ParticleOptimizer.get().getCulledParticles());
        lines.add("Chunk Mesh Cache: " + ChunkBuildManager.get().getCacheSize());
        lines.add("Chunk Build Queue: " + ChunkBuildScheduler.get().getQueueSize());

        return lines;
    }
}
