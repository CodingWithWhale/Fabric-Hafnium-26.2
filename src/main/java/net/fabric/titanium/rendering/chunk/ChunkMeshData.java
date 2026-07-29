package net.fabric.titanium.rendering.chunk;

import net.fabric.titanium.rendering.buffer.CompactVertexFormat;

public class ChunkMeshData {
    private final int chunkX;
    private final int chunkZ;
    private final CompactVertexFormat solidMesh;
    private final CompactVertexFormat cutoutMesh;
    private final CompactVertexFormat translucentMesh;
    private final long timestamp;
    private volatile boolean uploaded;

    public ChunkMeshData(int chunkX, int chunkZ) {
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.solidMesh = new CompactVertexFormat(4096);
        this.cutoutMesh = new CompactVertexFormat(1024);
        this.translucentMesh = new CompactVertexFormat(512);
        this.timestamp = System.nanoTime();
        this.uploaded = false;
    }

    public int getChunkX() { return chunkX; }
    public int getChunkZ() { return chunkZ; }
    public CompactVertexFormat getSolidMesh() { return solidMesh; }
    public CompactVertexFormat getCutoutMesh() { return cutoutMesh; }
    public CompactVertexFormat getTranslucentMesh() { return translucentMesh; }
    public long getTimestamp() { return timestamp; }
    public boolean isUploaded() { return uploaded; }
    public void markUploaded() { this.uploaded = true; }

    public int getTotalVertices() {
        return solidMesh.getVertexCount() + cutoutMesh.getVertexCount() + translucentMesh.getVertexCount();
    }

    public int getTotalBytes() {
        return solidMesh.getByteSize() + cutoutMesh.getByteSize() + translucentMesh.getByteSize();
    }

    public boolean isEmpty() {
        return getTotalVertices() == 0;
    }
}
