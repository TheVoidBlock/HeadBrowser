package io.github.thevoidblock.headbrowser.gui.widget;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

public abstract class AbstractLabeledButton extends AbstractButton {
    protected final int originalWidth;
    protected final int originalHeight;
    private final int labelGap;
    private final Font font;
    private final int labelOffsetY;

    public AbstractLabeledButton(int x, int y, int width, int height, Component label, int labelGap, Font font, int labelOffsetY) {
        super(x, y, 0, height, label);

        this.originalWidth = width;
        this.originalHeight = height;
        this.labelGap = labelGap;
        this.font = font;
        this.labelOffsetY = labelOffsetY;

        this.setWidth(this.getLabelX() + font.width(label) - this.getX());
    }

    private int getLabelX() {
        return this.getX() + this.originalWidth + this.labelGap;
    }

    private int getLabelY() {
        return this.getY() + (this.originalHeight - this.font.lineHeight) / 2 + labelOffsetY;
    }

    @Override
    protected void extractContents(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        graphics.text(this.font, this.getMessage(), this.getLabelX(), this.getLabelY(), -1);
    }
}
