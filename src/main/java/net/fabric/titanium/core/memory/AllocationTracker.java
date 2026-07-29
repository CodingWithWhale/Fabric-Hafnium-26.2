package net.fabric.titanium.core.memory;

import net.fabric.titanium.Titanium;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicInteger;

public class AllocationTracker {
    private static final AllocationTracker INSTANCE = new AllocationTracker();
    private final AtomicLong totalAllocatedBytes = new AtomicLong(0);
    private final AtomicLong frameAllocatedBytes = new AtomicLong(0);
    private final AtomicInteger frameCount = new AtomicInteger(0);
    private long lastGcBytes = 0;
    private long lastGcTime = 0;
    private long lastFrameAllocated = 0;

    private AllocationTracker() {}

    public static AllocationTracker get() { return INSTANCE; }

    public void onAllocation(long bytes) {
        totalAllocatedBytes.addAndGet(bytes);
        frameAllocatedBytes.addAndGet(bytes);
    }

    public void beginFrame() {
        frameAllocatedBytes.set(0);
    }

    public void endFrame() {
        lastFrameAllocated = frameAllocatedBytes.get();
        frameCount.incrementAndGet();
    }

    public long getTotalAllocatedBytes() { return totalAllocatedBytes.get(); }
    public long getLastFrameAllocated() { return lastFrameAllocated; }
    public double getAllocationsPerSecond() {
        long bytes = totalAllocatedBytes.get();
        long elapsed = System.nanoTime();
        return bytes / (elapsed / 1_000_000_000.0 + 0.001);
    }

    public long getGcCount() {
        List<GarbageCollectorMXBean> gcBeans = ManagementFactory.getGarbageCollectorMXBeans();
        long total = 0;
        for (var bean : gcBeans) {
            long count = bean.getCollectionCount();
            if (count > 0) total += count;
        }
        return total;
    }

    public long getGcTimeMs() {
        List<GarbageCollectorMXBean> gcBeans = ManagementFactory.getGarbageCollectorMXBeans();
        long total = 0;
        for (var bean : gcBeans) {
            long time = bean.getCollectionTime();
            if (time > 0) total += time;
        }
        return total;
    }

    public long getHeapUsedMB() {
        Runtime rt = Runtime.getRuntime();
        return (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
    }

    public long getHeapMaxMB() {
        return Runtime.getRuntime().maxMemory() / (1024 * 1024);
    }

    public long getNativeUsedMB() {
        try {
            com.sun.management.OperatingSystemMXBean osBean =
                    (com.sun.management.OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
            return osBean.getCommittedVirtualMemorySize() / (1024 * 1024);
        } catch (Exception e) {
            return 0;
        }
    }

    public void reset() {
        totalAllocatedBytes.set(0);
        frameAllocatedBytes.set(0);
        frameCount.set(0);
    }

    public String formatAllocRate() {
        double bytesPerSec = getAllocationsPerSecond();
        if (bytesPerSec > 1024 * 1024 * 1024) {
            return String.format("%.1f GB/s", bytesPerSec / (1024 * 1024 * 1024));
        } else if (bytesPerSec > 1024 * 1024) {
            return String.format("%.1f MB/s", bytesPerSec / (1024 * 1024));
        } else {
            return String.format("%.0f KB/s", bytesPerSec / 1024);
        }
    }
}
