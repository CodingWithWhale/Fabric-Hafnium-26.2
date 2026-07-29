package net.fabric.titanium.rendering.buffer;

public class CompactVertexFormat {
    public static final int BYTES_PER_VERTEX = 20;

    public static final int POSITION_X_OFFSET = 0;
    public static final int POSITION_Y_OFFSET = 2;
    public static final int POSITION_Z_OFFSET = 4;
    public static final int UV_U_OFFSET = 6;
    public static final int UV_V_OFFSET = 8;
    public static final int COLOR_OFFSET = 10;
    public static final int LIGHT_OFFSET = 14;
    public static final int NORMAL_OFFSET = 16;
    public static final int DATA_OFFSET = 17;

    private byte[] data;
    private int vertexCount;
    private int capacity;

    public CompactVertexFormat(int initialCapacity) {
        this.capacity = initialCapacity;
        this.data = new byte[capacity * BYTES_PER_VERTEX];
        this.vertexCount = 0;
    }

    public void addVertex(float x, float y, float z,
                          float u, float v,
                          int color,
                          int light,
                          int normalX, int normalY, int normalZ) {
        ensureCapacity(vertexCount + 1);
        int offset = vertexCount * BYTES_PER_VERTEX;

        putShort(offset + POSITION_X_OFFSET, (short) (x * 32767));
        putShort(offset + POSITION_Y_OFFSET, (short) (y * 32767));
        putShort(offset + POSITION_Z_OFFSET, (short) (z * 32767));

        putShort(offset + UV_U_OFFSET, floatToShort(u));
        putShort(offset + UV_V_OFFSET, floatToShort(v));

        data[offset + COLOR_OFFSET] = (byte) ((color >> 16) & 0xFF);
        data[offset + COLOR_OFFSET + 1] = (byte) ((color >> 8) & 0xFF);
        data[offset + COLOR_OFFSET + 2] = (byte) (color & 0xFF);
        data[offset + COLOR_OFFSET + 3] = (byte) ((color >> 24) & 0xFF);

        putShort(offset + LIGHT_OFFSET, (short) light);

        data[offset + NORMAL_OFFSET] = (byte) ((normalX + 1) | ((normalY + 1) << 2) | ((normalZ + 1) << 4));
        data[offset + DATA_OFFSET] = 0;

        vertexCount++;
    }

    public int getVertexCount() { return vertexCount; }
    public byte[] getData() { return data; }
    public int getByteSize() { return vertexCount * BYTES_PER_VERTEX; }

    public void reset() {
        vertexCount = 0;
    }

    private void ensureCapacity(int needed) {
        if (needed * BYTES_PER_VERTEX > data.length) {
            int newCap = Math.max(capacity * 2, needed);
            byte[] newData = new byte[newCap * BYTES_PER_VERTEX];
            System.arraycopy(data, 0, newData, 0, vertexCount * BYTES_PER_VERTEX);
            this.data = newData;
            this.capacity = newCap;
        }
    }

    private void putShort(int offset, short value) {
        data[offset] = (byte) (value & 0xFF);
        data[offset + 1] = (byte) ((value >> 8) & 0xFF);
    }

    private static short floatToShort(float f) {
        return (short) (f * 32767);
    }

    public static float[] getVertexLayout() {
        return new float[] {
                2, 0, 0,  // position: 3x float16 (6 bytes)
                2, 1, 0,  // uv: 2x float16 (4 bytes)
                4, 2, 1,  // color: 4x uint8 (4 bytes)
                2, 3, 0,  // light: 1x uint16 (2 bytes)
                1, 4, 0,  // normal: 1x packed uint8 (1 byte)
                1, 5, 0   // data: 1x uint8 (1 byte)
        };
    }
}
