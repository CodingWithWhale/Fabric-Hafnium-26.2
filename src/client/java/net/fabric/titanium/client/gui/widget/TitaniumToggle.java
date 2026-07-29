package net.fabric.titanium.client.gui.widget;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class TitaniumToggle extends AbstractWidget {
    private boolean value;
    private float animatedPosition;
    private final Runnable onValueChanged;

    public static final int WIDTH = 40;
    public static final int HEIGHT = 22;

    private static final int COLOR_ON = 0xFF34C759;
    private static final int COLOR_OFF = 0xFF636366;
    private static final int COLOR_HANDLE = 0xFFFFFFFF;
    private static final int COLOR_LABEL = 0xFFFFFFFF;

    public TitaniumToggle(int x, int y, boolean initialValue, Runnable onValueChanged) {
        super(x, y, WIDTH, HEIGHT, Component.empty());
        this.value = initialValue;
        this.animatedPosition = initialValue ? 1.0f : 0.0f;
        this.onValueChanged = onValueChanged;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        float target = this.value ? 1.0f : 0.0f;
        float speed = 0.25f;
        this.animatedPosition = Mth.lerp(speed, this.animatedPosition, target);
        if (Math.abs(this.animatedPosition - target) < 0.01f) {
            this.animatedPosition = target;
        }

        int bgColor = this.value ? COLOR_ON : COLOR_OFF;
        graphics.fill(this.getX(), this.getY(), this.getX() + this.getWidth(), this.getY() + this.getHeight(), bgColor);

        int handleSize = 16;
        int handlePad = 3;
        int trackWidth = this.getWidth() - handlePad * 2 - handleSize;
        int handleX = this.getX() + handlePad + (int) (animatedPosition * trackWidth);
        int handleY = this.getY() + (this.getHeight() - handleSize) / 2;
        graphics.fill(handleX, handleY, handleX + handleSize, handleY + handleSize, COLOR_HANDLE);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        this.value = !this.value;
        if (this.onValueChanged != null) {
            this.onValueChanged.run();
        }
    }

    public boolean getValue() { return value; }
    public void setValue(boolean v) { this.value = v; }

    @Override
    public void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, Component.translatable("narration.toggle", this.value ? "on" : "off"));
    }
}
