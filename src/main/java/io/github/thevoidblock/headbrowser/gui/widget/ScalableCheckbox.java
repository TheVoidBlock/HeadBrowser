package io.github.thevoidblock.headbrowser.gui.widget;

import io.github.thevoidblock.headbrowser.HeadBrowser;
import io.github.thevoidblock.headbrowser.gui.util.UIConstants;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

import static io.github.thevoidblock.headbrowser.gui.util.UIConstants.LABEL_GAP;

public class ScalableCheckbox extends AbstractLabeledButton {
    private static final Identifier CHECKMARK_SPRITE = HeadBrowser.id("checkmark");
    private static final int CHECKMARK_PADDING = 2;
    private static final int OUTLINE_COLOR = 0xFFFFFFFF;

    private final OnPress onPress;
    private final boolean checked;

    public ScalableCheckbox(int x, int y, int width, int height, Component label, int labelGap, Font font, boolean checked, OnPress onPress) {
        super(x, y, width, height, label, labelGap, font, 0);

        this.checked = checked;
        this.onPress = onPress;
    }

    public ScalableCheckbox(Component label, Font font, int size, boolean checked, OnPress onPress) {
        this(0, 0, size, size, label, LABEL_GAP, font, checked, onPress);
    }

    public boolean isChecked() {
        return checked;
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
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, UIConstants.SLOT_SPRITE, this.getX(), this.getY(), this.originalWidth, this.originalHeight);

        if(checked) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, CHECKMARK_SPRITE, this.getX() + CHECKMARK_PADDING, this.getY() + CHECKMARK_PADDING, this.originalWidth - CHECKMARK_PADDING * 2, this.originalWidth - CHECKMARK_PADDING * 2);
        }

        if(isHoveredOrFocused()) {
            graphics.outline(this.getX(), this.getY(), this.originalWidth, this.originalHeight, OUTLINE_COLOR);
        }

        super.extractContents(graphics, mouseX, mouseY, a);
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
