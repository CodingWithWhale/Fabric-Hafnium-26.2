package net.fabric.titanium.client;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;

public class TitaniumClientState {
    private static final TitaniumClientState INSTANCE = new TitaniumClientState();

    private volatile double camX;
    private volatile double camY;
    private volatile double camZ;
    private volatile boolean valid;
    private volatile long tickFrame;

    private TitaniumClientState() {}

    public static TitaniumClientState get() { return INSTANCE; }

    public void update() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gameRenderer == null) {
            valid = false;
            return;
        }
        Camera camera = mc.gameRenderer.mainCamera();
        if (camera == null) {
            valid = false;
            return;
        }
        camX = camera.position().x;
        camY = camera.position().y;
        camZ = camera.position().z;
        valid = true;
        tickFrame++;
    }

    public double camX() { return camX; }
    public double camY() { return camY; }
    public double camZ() { return camZ; }
    public boolean isValid() { return valid; }
}
