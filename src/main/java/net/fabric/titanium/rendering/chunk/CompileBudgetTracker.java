package net.fabric.titanium.rendering.chunk;

import net.fabric.titanium.config.TiOptions;

public class CompileBudgetTracker {
    private static final CompileBudgetTracker INSTANCE = new CompileBudgetTracker();
    private volatile int compilesThisFrame = 0;
    private int prevFrameCompiles = 0;
    private volatile int adaptiveBudget = 16;
    private double avgFrameTimeMs = 16.67;

    private int framesAtBudget = 0;
    private boolean loadingBurst = false;
    private int burstCooldown = 0;

    public static CompileBudgetTracker get() { return INSTANCE; }

    public void beginFrame() {
        prevFrameCompiles = compilesThisFrame;
        compilesThisFrame = 0;
        adjustBudget();
    }

    public boolean canCompile() {
        if (!TiOptions.ASYNC_CHUNK_BUILDING.getValue()) return true;
        return compilesThisFrame < adaptiveBudget;
    }

    public void onCompileStart() {
        compilesThisFrame++;
    }

    public void updateFrameTime(double frameTimeMs) {
        avgFrameTimeMs = avgFrameTimeMs * 0.95 + frameTimeMs * 0.05;
    }

    private void adjustBudget() {
        int configured = TiOptions.DYNAMIC_CHUNK_BUDGET.getValue();
        if (configured > 0) {
            adaptiveBudget = configured;
            return;
        }

        updateLoadingState();

        if (loadingBurst) {
            adaptiveBudget = Math.min(adaptiveBudget + 4, 48);
            return;
        }

        boolean demandHigh = prevFrameCompiles >= adaptiveBudget / 2;
        boolean demandLow = prevFrameCompiles < 4;

        if (demandLow) {
            adaptiveBudget = Math.max(adaptiveBudget - 3, 4);
        } else if (demandHigh && avgFrameTimeMs < 14.0) {
            adaptiveBudget = Math.min(adaptiveBudget + 2, 32);
        } else if (avgFrameTimeMs > 20.0) {
            adaptiveBudget = Math.max(adaptiveBudget - 2, 4);
        } else if (avgFrameTimeMs > 17.0) {
            adaptiveBudget = Math.max(adaptiveBudget - 1, 4);
        }
    }

    private void updateLoadingState() {
        if (burstCooldown > 0) {
            burstCooldown--;
            loadingBurst = false;
            return;
        }

        if (prevFrameCompiles >= adaptiveBudget && avgFrameTimeMs < 14.0) {
            framesAtBudget++;
        } else {
            framesAtBudget = Math.max(0, framesAtBudget - 2);
        }

        if (framesAtBudget >= 8 && !loadingBurst) {
            loadingBurst = true;
            framesAtBudget = 0;
        }

        if (loadingBurst && (avgFrameTimeMs > 18.0 || prevFrameCompiles < adaptiveBudget / 2)) {
            loadingBurst = false;
            framesAtBudget = 0;
            burstCooldown = 60;
        }
    }

    public int getCompilesThisFrame() { return compilesThisFrame; }
    public int getAdaptiveBudget() { return adaptiveBudget; }
    public boolean isLoadingBurst() { return loadingBurst; }
}
