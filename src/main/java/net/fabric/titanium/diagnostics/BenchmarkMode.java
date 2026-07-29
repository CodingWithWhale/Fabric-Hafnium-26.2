package net.fabric.titanium.diagnostics;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.nio.file.Path;

public class BenchmarkMode {
    private static final BenchmarkMode INSTANCE = new BenchmarkMode();
    private boolean running = false;
    private long startTime = 0;
    private int frameCount = 0;
    private double minFrameTime = 999;
    private double maxFrameTime = 0;
    private double sumFrameTime = 0;
    private final double[] allFrameTimes = new double[6000];
    private int index = 0;

    public static BenchmarkMode get() { return INSTANCE; }

    public void start() {
        running = true;
        startTime = System.nanoTime();
        frameCount = 0;
        minFrameTime = 999;
        maxFrameTime = 0;
        sumFrameTime = 0;
        index = 0;
    }

    public void recordFrame(double frameTimeMs) {
        if (!running) return;
        frameCount++;
        minFrameTime = Math.min(minFrameTime, frameTimeMs);
        maxFrameTime = Math.max(maxFrameTime, frameTimeMs);
        sumFrameTime += frameTimeMs;
        if (index < allFrameTimes.length) {
            allFrameTimes[index++] = frameTimeMs;
        }
    }

    public BenchmarkResult stop() {
        running = false;
        long elapsed = System.nanoTime() - startTime;
        double elapsedMs = elapsed / 1_000_000.0;
        double avgFrameTime = frameCount > 0 ? sumFrameTime / frameCount : 0;
        double avgFPS = avgFrameTime > 0 ? 1000.0 / avgFrameTime : 0;

        double[] sorted = new double[index];
        System.arraycopy(allFrameTimes, 0, sorted, 0, index);
        java.util.Arrays.sort(sorted);

        int p1idx = Math.max(0, (int)(index * 0.01));
        int p01idx = Math.max(0, (int)(index * 0.001));

        double p1FrameTime = sorted[p1idx];
        double p01FrameTime = sorted[p01idx];

        BenchmarkResult result = new BenchmarkResult(
                elapsedMs, frameCount, avgFPS, avgFrameTime,
                minFrameTime, maxFrameTime,
                p1FrameTime, p01FrameTime
        );

        saveResult(result);
        return result;
    }

    private void saveResult(BenchmarkResult result) {
        try {
            Path path = Path.of("config", "titanium_benchmark.txt");
            java.nio.file.Files.createDirectories(path.getParent());
            try (PrintWriter writer = new PrintWriter(new FileWriter(path.toFile()))) {
                writer.println("=== Titanium Benchmark Result ===");
                writer.println("Date: " + java.time.LocalDateTime.now());
                writer.println(String.format("Duration: %.1f seconds", result.durationMs / 1000.0));
                writer.println(String.format("Frames: %d", result.frameCount));
                writer.println(String.format("Average FPS: %.1f", result.avgFPS));
                writer.println(String.format("Average Frame Time: %.2fms", result.avgFrameTimeMs));
                writer.println(String.format("Min Frame Time: %.2fms", result.minFrameTimeMs));
                writer.println(String.format("Max Frame Time: %.2fms", result.maxFrameTimeMs));
                writer.println(String.format("1%% Low FPS: %.1f (frame time: %.2fms)",
                        1000.0 / result.percentile1FrameTimeMs, result.percentile1FrameTimeMs));
                writer.println(String.format("0.1%% Low FPS: %.1f (frame time: %.2fms)",
                        1000.0 / result.percentile01FrameTimeMs, result.percentile01FrameTimeMs));
            }
        } catch (Exception e) {
            // silently fail
        }
    }

    public boolean isRunning() { return running; }

    public record BenchmarkResult(
            double durationMs, int frameCount, double avgFPS, double avgFrameTimeMs,
            double minFrameTimeMs, double maxFrameTimeMs,
            double percentile1FrameTimeMs, double percentile01FrameTimeMs
    ) {}
}
