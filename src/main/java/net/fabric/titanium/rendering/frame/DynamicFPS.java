package net.fabric.titanium.rendering.frame;

import net.fabric.titanium.config.TiOptions;

public class DynamicFPS {
    private static final DynamicFPS INSTANCE = new DynamicFPS();
    private boolean windowFocused = true;
    private boolean inMenu = false;
    private int originalFPSLimit = -1;
    private boolean overridingFPS = false;

    public static DynamicFPS get() { return INSTANCE; }

    public void onWindowFocusChanged(boolean focused) {
        this.windowFocused = focused;
    }

    public void onMenuOpened(boolean inMenu) {
        this.inMenu = inMenu;
    }

    public int getEffectiveFPSLimit() {
        if (!windowFocused && TiOptions.DYNAMIC_FPS_LIMIT.getValue()) {
            int limit = TiOptions.UNFOCUSED_FPS.getValue();
            return limit > 0 ? limit : -1;
        }
        if (inMenu && TiOptions.MENU_FPS_LIMIT.getValue()) {
            int limit = TiOptions.MENU_FPS.getValue();
            return limit > 0 ? limit : -1;
        }
        return -1;
    }

    public void setOriginalFPSLimit(int limit) {
        if (!overridingFPS) {
            this.originalFPSLimit = limit;
        }
    }

    public int getOriginalFPSLimit() { return originalFPSLimit; }

    public void setOverridingFPS(boolean overriding) { this.overridingFPS = overriding; }
    public boolean isOverridingFPS() { return overridingFPS; }
    public boolean isWindowFocused() { return windowFocused; }
    public boolean isInMenu() { return inMenu; }
}
