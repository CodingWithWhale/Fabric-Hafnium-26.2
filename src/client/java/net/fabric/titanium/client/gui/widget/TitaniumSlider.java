package net.fabric.titanium.client.gui.widget;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class TitaniumSlider extends AbstractWidget {
    private double value;
    private final double minValue;
    private final double maxValue;
    private final String label;
    private final ValueFormatter formatter;
    private final OnValueChanged onValueChanged;
    private boolean dragging;

    public static final int HEIGHT = 26;

    public interface ValueFormatter {
        String format(double value);
    }

    public interface OnValueChanged {
        void onChanged();
    }

    private static final int COLOR_TRACK = 0xFF636366;
    private static final int COLOR_TRACK_FILL = 0xFF007AFF;
    private static final int COLOR_HANDLE = 0xFFFFFFFF;
    private static final int COLOR_LABEL = 0xFFFFFFFF;
    private static final int COLOR_VALUE = 0xFF8E8E93;
    private static final int COLOR_TOOLTIP_BG = 0xE61C1C1E;
    private static final int COLOR_TOOLTIP_TEXT = 0xFFFFFFFF;

    public TitaniumSlider(int x, int y, int width, String label, double value,
                           double min, double max, ValueFormatter formatter, OnValueChanged onValueChanged) {
        super(x, y, width, HEIGHT, Component.empty());
        this.label = label;
        this.value = value;
        this.minValue = min;
        this.maxValue = max;
        this.formatter = formatter;
        this.onValueChanged = onValueChanged;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        int labelX = this.getX();
        int labelY = this.getY() + (this.getHeight() - 8) / 2;
        graphics.text(mc.font, label, labelX, labelY, COLOR_LABEL, false);

        String valueStr = formatter.format(value);
        int valueWidth = mc.font.width(valueStr);
        int valueX = this.getX() + this.getWidth() - valueWidth;
        graphics.text(mc.font, valueStr, valueX, labelY, COLOR_VALUE, false);

        boolean hovered = mouseX >= this.getX() && mouseX <= this.getX() + this.getWidth()
                && mouseY >= this.getY() && mouseY <= this.getY() + this.getHeight();

        if (hovered || dragging) {
            int trackLeft = this.getX();
            int trackRight = this.getX() + this.getWidth();
            int trackY = this.getY() + this.getHeight() - 6;
            int trackHeight = 4;

            graphics.fill(trackLeft, trackY, trackRight, trackY + trackHeight, COLOR_TRACK);

            double normalized = maxValue != minValue ? (value - minValue) / (maxValue - minValue) : 0;
            int fillRight = trackLeft + (int) (normalized * this.getWidth());
            if (fillRight > trackLeft) {
                graphics.fill(trackLeft, trackY, fillRight, trackY + trackHeight, COLOR_TRACK_FILL);
            }

            int handleSize = 10;
            int handleX = (int) (trackLeft + normalized * (this.getWidth() - handleSize));
            int handleY = trackY - (handleSize - trackHeight) / 2;
            graphics.fill(handleX, handleY, handleX + handleSize, handleY + handleSize, COLOR_HANDLE);
        }

        if (dragging) {
            String tipStr = formatter.format(value);
            int tipWidth = mc.font.width(tipStr);
            int tipX = Mth.clamp(mouseX - tipWidth / 2, this.getX(), this.getX() + this.getWidth() - tipWidth);
            int tipY = this.getY() - 12;
            graphics.fill(tipX - 3, tipY - 2, tipX + tipWidth + 3, tipY + 10, COLOR_TOOLTIP_BG);
            graphics.text(mc.font, tipStr, tipX, tipY, COLOR_TOOLTIP_TEXT, false);
        }
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        this.dragging = true;
        setValueFromMouse(event);
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dx, double dy) {
        setValueFromMouse(event);
    }

    @Override
    public void onRelease(MouseButtonEvent event) {
        this.dragging = false;
    }

    private void setValueFromMouse(MouseButtonEvent event) {
        double normalized = Mth.clamp((double) (event.x() - this.getX()) / this.getWidth(), 0.0, 1.0);
        double newValue = minValue + normalized * (maxValue - minValue);
        if (newValue != this.value) {
            this.value = newValue;
            if (this.onValueChanged != null) {
                this.onValueChanged.onChanged();
            }
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == 263 || event.key() == 262) {
            double step = (maxValue - minValue) / 20.0;
            double old = this.value;
            this.value = Mth.clamp(this.value + (event.key() == 263 ? -step : step), minValue, maxValue);
            if (this.value != old && this.onValueChanged != null) {
                this.onValueChanged.onChanged();
            }
            return true;
        }
        return false;
    }

    public double getValue() { return value; }
    public void setValue(double v) { this.value = Mth.clamp(v, minValue, maxValue); }

    @Override
    public void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, Component.literal(label + ": " + formatter.format(value)));
    }
}
