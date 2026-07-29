package net.fabric.titanium.rendering.buffer;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class PersistentMapper {
    private ByteBuffer persistentBuffer;
    private long mappingAddress;
    private int bufferSize;
    private boolean mapped = false;

    public boolean init(int size) {
        try {
            this.bufferSize = size;
            this.persistentBuffer = ByteBuffer.allocateDirect(size).order(ByteOrder.nativeOrder());
            this.mapped = true;
            return true;
        } catch (Exception e) {
            this.mapped = false;
            return false;
        }
    }

    public ByteBuffer getBuffer() {
        return persistentBuffer;
    }

    public boolean isMapped() {
        return mapped;
    }

    public int getBufferSize() {
        return bufferSize;
    }

    public void upload(int offset, byte[] data, int length) {
        if (!mapped || persistentBuffer == null) return;
        persistentBuffer.position(offset);
        persistentBuffer.put(data, 0, length);
        persistentBuffer.flip();
    }

    public void upload(int offset, int[] data, int length) {
        if (!mapped || persistentBuffer == null) return;
        persistentBuffer.position(offset);
        for (int i = 0; i < length; i++) {
            persistentBuffer.putInt(data[i]);
        }
    }

    public void flush() {
        if (persistentBuffer != null) {
            persistentBuffer.clear();
        }
    }

    public void destroy() {
        persistentBuffer = null;
        mapped = false;
    }
}
