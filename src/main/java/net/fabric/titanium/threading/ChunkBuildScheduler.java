package net.fabric.titanium.threading;

import net.fabric.titanium.config.TiOptions;

import java.util.Comparator;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class ChunkBuildScheduler {
    private static final ChunkBuildScheduler INSTANCE = new ChunkBuildScheduler();
    private final PriorityBlockingQueue<ChunkBuildTask> taskQueue;
    private final AtomicInteger tasksThisFrame = new AtomicInteger(0);
    private final AtomicLong totalTasksCompleted = new AtomicLong(0);
    private final AtomicLong totalBuildTimeNanos = new AtomicLong(0);
    private volatile int maxTasksPerFrame = 4;
    private volatile boolean enabled = true;

    private ChunkBuildScheduler() {
        taskQueue = new PriorityBlockingQueue<>(256,
                Comparator.comparingInt(ChunkBuildTask::getPriority)
                        .thenComparingLong(ChunkBuildTask::getDistanceSq));
    }

    public static ChunkBuildScheduler get() { return INSTANCE; }

    public void submit(ChunkBuildTask task) {
        if (!enabled) return;
        taskQueue.offer(task);
    }

    public void submitBatch(java.util.List<ChunkBuildTask> tasks) {
        if (!enabled) return;
        taskQueue.addAll(tasks);
    }

    public int processFrame() {
        if (!enabled) return 0;

        int budget = getAdaptiveBudget();
        int processed = 0;

        while (processed < budget && !taskQueue.isEmpty()) {
            ChunkBuildTask task = taskQueue.poll();
            if (task == null) break;
            if (task.isCancelled()) continue;

            long start = System.nanoTime();
            try {
                task.execute();
                processed++;
            } catch (Exception e) {
                // silently skip failed tasks
            }
            long elapsed = System.nanoTime() - start;
            totalBuildTimeNanos.addAndGet(elapsed);
            totalTasksCompleted.incrementAndGet();
        }

        tasksThisFrame.set(processed);
        return processed;
    }

    private int getAdaptiveBudget() {
        int configured = TiOptions.DYNAMIC_CHUNK_BUDGET.getValue();
        if (configured > 0) return configured;
        return maxTasksPerFrame;
    }

    public void setMaxTasksPerFrame(int max) {
        this.maxTasksPerFrame = max;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getQueueSize() { return taskQueue.size(); }
    public long getTotalCompleted() { return totalTasksCompleted.get(); }
    public int getTasksThisFrame() { return tasksThisFrame.get(); }

    public double getAverageBuildTimeMs() {
        long completed = totalTasksCompleted.get();
        if (completed == 0) return 0;
        return totalBuildTimeNanos.get() / (double) completed / 1_000_000.0;
    }

    public void clear() {
        taskQueue.clear();
    }

    public void adjustBudget(double frameTimeMs, double targetFrameTimeMs) {
        if (frameTimeMs < targetFrameTimeMs * 0.7) {
            maxTasksPerFrame = Math.min(maxTasksPerFrame + 1, 16);
        } else if (frameTimeMs > targetFrameTimeMs * 1.2) {
            maxTasksPerFrame = Math.max(maxTasksPerFrame - 1, 1);
        }
    }
}
