package net.fabric.titanium.rendering.chunk;

public class CompileStats {
    private static final CompileStats INSTANCE = new CompileStats();
    private long compileCount = 0;
    private long totalCompileTimeNs = 0;
    private long slowCompileCount = 0;

    public static CompileStats get() { return INSTANCE; }

    public void recordCompile(long timeNs) {
        compileCount++;
        totalCompileTimeNs += timeNs;
        if (timeNs > 10_000_000L) {
            slowCompileCount++;
        }
    }

    public long getCompileCount() { return compileCount; }
    public long getTotalCompileTimeNs() { return totalCompileTimeNs; }
    public long getSlowCompileCount() { return slowCompileCount; }

    public void reset() {
        compileCount = 0;
        totalCompileTimeNs = 0;
        slowCompileCount = 0;
    }
}
