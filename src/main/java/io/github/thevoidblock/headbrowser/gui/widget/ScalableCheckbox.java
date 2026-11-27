package io.github.thevoidblock.headbrowser.gui.widget;

import io.github.thevoidblock.headbrowser.HeadBrowser;
import io.github.thevoidblock.headbrowser.gui.UIConstants;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public class ScalableCheckbox extends AbstractButton {
    private static final Identifier CHECKMARK_SPRITE = HeadBrowser.id("checkmark");
    private static final int CHECKMARK_PADDING = 2;
    private static final int LABEL_GAP = 4;
    private static final int OUTLINE_COLOR = 0xFFFFFFFF;

    private final Component label;
    private final Font font;
    private final OnPress onPress;
    private final int boxWidth;
    private final int boxHeight;
    private boolean checked;

    public ScalableCheckbox(int x, int y, int width, int height, Component label, Font font, boolean checked, OnPress onPress) {
        super(x, y, 0, height, label);

        this.label = label;
        this.font = font;
        this.checked = checked;
        this.onPress = onPress;
        this.boxWidth = width;
        this.boxHeight = height;

        this.setWidth(this.getLabelX() + font.width(label) - this.getX());
    }

    public ScalableCheckbox(Component label, Font font, int size, boolean checked, OnPress onPress) {
        this(0, 0, size, size, label, font, checked, onPress);
    }

    public boolean isChecked() {
        return checked;
    }

    public void setChecked(boolean checked) {
        this.checked = checked;
    }

    private int getLabelX() {
        return this.getX() + boxWidth + LABEL_GAP;
    }

    private int getLabelY() {
        return this.getY() + (boxHeight - this.font.lineHeight) / 2;
    }

    public interface OnPress {
        void onPress(ScalableCheckbox checkbox, InputWithModifiers input);
    }

    @Override
    public void onPress(@NonNull InputWithModifiers input) {
        this.onPress.onPress(this, input);
    }

    @Override
    protected void extractContents(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, UIConstants.SLOT_SPRITE, this.getX(), this.getY(), this.boxWidth, this.boxHeight);

        if(checked) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, CHECKMARK_SPRITE, this.getX() + CHECKMARK_PADDING, this.getY() + CHECKMARK_PADDING, this.boxWidth - CHECKMARK_PADDING * 2, this.boxHeight - CHECKMARK_PADDING * 2);
        }

        if(isHoveredOrFocused()) {
            graphics.outline(this.getX(), this.getY(), boxWidth, boxHeight, OUTLINE_COLOR);
        }

        graphics.text(this.font, label, this.getLabelX(), this.getLabelY(), -1);
    }

    @Override
    protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, this.createNarrationMessage());

        if(!this.active) {
            return;
        }

        if(this.isFocused()) {
            output.add(NarratedElementType.USAGE, Component.translatable(this.checked ? "narration.checkbox.usage.focused.uncheck" : "narration.checkbox.usage.focused.check"));
        } else {
            output.add(NarratedElementType.USAGE, Component.translatable(this.checked ? "narration.checkbox.usage.hovered.uncheck" : "narration.checkbox.usage.hovered.check"));
        }
    }
}
