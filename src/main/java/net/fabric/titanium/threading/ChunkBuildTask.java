package net.fabric.titanium.threading;

public abstract class ChunkBuildTask implements Comparable<ChunkBuildTask> {
    private final int chunkX;
    private final int chunkZ;
    private final int priority;
    private final long distanceSq;
    private volatile boolean cancelled;
    private volatile boolean completed;

    protected ChunkBuildTask(int chunkX, int chunkZ, int priority, long distanceSq) {
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.priority = priority;
        this.distanceSq = distanceSq;
        this.cancelled = false;
        this.completed = false;
    }

    public abstract void execute();

    public int getChunkX() { return chunkX; }
    public int getChunkZ() { return chunkZ; }
    public int getPriority() { return priority; }
    public long getDistanceSq() { return distanceSq; }
    public boolean isCancelled() { return cancelled; }
    public void cancel() { this.cancelled = true; }
    public boolean isCompleted() { return completed; }
    public void markCompleted() { this.completed = true; }

    @Override
    public int compareTo(ChunkBuildTask other) {
        int cmp = Integer.compare(this.priority, other.priority);
        if (cmp != 0) return cmp;
        return Long.compare(this.distanceSq, other.distanceSq);
    }
}
