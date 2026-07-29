package net.fabric.titanium.client.gui.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class TabButton extends AbstractWidget {
    private boolean selected;
    private final String label;
    private final Runnable onClickAction;

    public static final int WIDTH = 100;
    public static final int HEIGHT = 28;

    private static final int COLOR_SELECTED = 0xFF007AFF;
    private static final int COLOR_NORMAL = 0xFF1C1C1E;
    private static final int COLOR_HOVERED = 0xFF2C2C2E;
    private static final int COLOR_TEXT_SELECTED = 0xFFFFFFFF;
    private static final int COLOR_TEXT_NORMAL = 0xFF8E8E93;

    public TabButton(int x, int y, String label, boolean selected, Runnable onClickAction) {
        super(x, y, WIDTH, HEIGHT, Component.empty());
        this.label = label;
        this.selected = selected;
        this.onClickAction = onClickAction;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        int bgColor;
        int textColor;
        if (this.selected) {
            bgColor = COLOR_SELECTED;
            textColor = COLOR_TEXT_SELECTED;
        } else if (this.isHovered()) {
            bgColor = COLOR_HOVERED;
            textColor = COLOR_TEXT_NORMAL;
        } else {
            bgColor = COLOR_NORMAL;
            textColor = COLOR_TEXT_NORMAL;
        }
        graphics.fill(this.getX(), this.getY(), this.getX() + this.getWidth(), this.getY() + this.getHeight(), bgColor);
        Minecraft mc = Minecraft.getInstance();
        String text = label;
        int textWidth = mc.font.width(text);
        int textX = this.getX() + (this.getWidth() - textWidth) / 2;
        int textY = this.getY() + (this.getHeight() - 8) / 2;
        graphics.text(mc.font, text, textX, textY, textColor, true);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        if (this.onClickAction != null) {
            this.onClickAction.run();
        }
    }

    public boolean isSelected() { return selected; }
    public void setSelected(boolean s) { this.selected = s; }

    @Override
    public void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, Component.literal(label));
    }
}
