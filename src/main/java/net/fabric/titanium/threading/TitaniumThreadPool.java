package net.fabric.titanium.threading;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class TitaniumThreadPool {
    private static final AtomicInteger THREAD_COUNTER = new AtomicInteger(0);
    private static ForkJoinPool workerPool;
    private static ExecutorService ioPool;
    private static boolean initialized;

    public static void init(int workerThreads, int ioThreads) {
        if (initialized) shutdown();
        initialized = true;

        workerPool = new ForkJoinPool(
                workerThreads > 0 ? workerThreads : Runtime.getRuntime().availableProcessors() - 1,
                pool -> {
                    ForkJoinWorkerThread t = new ForkJoinWorkerThread(pool) {};
                    t.setName("Titanium-Worker-" + THREAD_COUNTER.incrementAndGet());
                    t.setDaemon(true);
                    return t;
                },
                null, true
        );

        ioPool = Executors.newFixedThreadPool(
                ioThreads > 0 ? ioThreads : 2,
                r -> {
                    Thread t = new Thread(r);
                    t.setName("Titanium-IO-" + THREAD_COUNTER.incrementAndGet());
                    t.setDaemon(true);
                    return t;
                }
        );
    }

    public static void init() {
        int cores = Runtime.getRuntime().availableProcessors();
        init(Math.max(1, cores - 1), 2);
    }

    public static ForkJoinPool workers() {
        if (!initialized) init();
        return workerPool;
    }

    public static ExecutorService io() {
        if (!initialized) init();
        return ioPool;
    }

    public static void submitWorker(Runnable task) {
        workers().execute(task);
    }

    public static <T> Future<T> submitWorker(Callable<T> task) {
        return workers().submit(task);
    }

    public static void submitIO(Runnable task) {
        io().execute(task);
    }

    public static <T> Future<T> submitIO(Callable<T> task) {
        return io().submit(task);
    }

    public static void shutdown() {
        if (workerPool != null) {
            workerPool.shutdownNow();
            workerPool = null;
        }
        if (ioPool != null) {
            ioPool.shutdownNow();
            ioPool = null;
        }
        initialized = false;
    }

    public static int getWorkerThreadCount() {
        return workerPool != null ? workerPool.getParallelism() : 0;
    }
}
