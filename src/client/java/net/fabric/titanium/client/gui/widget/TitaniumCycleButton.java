package net.fabric.titanium.client.gui.widget;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class TitaniumCycleButton extends AbstractWidget {
    private final String label;
    private final String[] values;
    private int currentIndex;
    private final Runnable onValueChanged;

    public static final int HEIGHT = 26;

    private static final int COLOR_LABEL = 0xFFFFFFFF;
    private static final int COLOR_VALUE = 0xFF007AFF;
    private static final int COLOR_ARROW = 0xFF8E8E93;

    public TitaniumCycleButton(int x, int y, int width, String label,
                                String[] values, int initialIndex, Runnable onValueChanged) {
        super(x, y, width, HEIGHT, Component.empty());
        this.label = label;
        this.values = values;
        this.currentIndex = initialIndex;
        this.onValueChanged = onValueChanged;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        int textY = this.getY() + (this.getHeight() - 8) / 2;

        graphics.text(mc.font, label, this.getX(), textY, COLOR_LABEL, false);

        String valStr = values[currentIndex] + " <";
        int valWidth = mc.font.width(valStr);
        int valX = this.getX() + this.getWidth() - valWidth;
        graphics.text(mc.font, values[currentIndex], valX, textY, COLOR_VALUE, false);

        int arrowX = this.getX() + this.getWidth() - mc.font.width(" <");
        graphics.text(mc.font, "<", arrowX, textY, COLOR_ARROW, false);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            currentIndex = (currentIndex + 1) % values.length;
        } else if (event.button() == 1) {
            currentIndex = (currentIndex - 1 + values.length) % values.length;
        }
        if (this.onValueChanged != null) {
            this.onValueChanged.run();
        }
    }

    public int getCurrentIndex() { return currentIndex; }
    public String getCurrentValue() { return values[currentIndex]; }
    public void setCurrentIndex(int i) { this.currentIndex = i; }

    @Override
    public void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, Component.literal(label + ": " + values[currentIndex]));
    }
}
