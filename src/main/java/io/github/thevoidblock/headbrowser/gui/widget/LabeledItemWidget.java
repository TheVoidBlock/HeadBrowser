package io.github.thevoidblock.headbrowser.gui.widget;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;

import static io.github.thevoidblock.headbrowser.gui.util.UIConstants.ITEM_SIZE;
import static io.github.thevoidblock.headbrowser.gui.util.UIConstants.LABEL_GAP;

public class LabeledItemWidget extends AbstractLabeledButton {
    private final ItemStack stack;

    public LabeledItemWidget(int x, int y, int width, int height, Component label, int labelGap, Font font, ItemStack stack, int labelOffsetY) {
        super(x, y, width, height, label, labelGap, font, labelOffsetY);

        this.stack = stack;
    }

    public LabeledItemWidget(Component label, Font font, ItemStack stack, int labelOffsetY) {
        this(0, 0, ITEM_SIZE, ITEM_SIZE, label, LABEL_GAP, font, stack, labelOffsetY);
    }

    @Override
    public boolean isHovered() {
        return false;
    }

    @Override
    protected void extractContents(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        graphics.item(this.stack, this.getX(), this.getY());

        super.extractContents(graphics, mouseX, mouseY, a);
    }

    @Override
    public void onPress(@NonNull InputWithModifiers input) {}

    @Override
    protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, Component.translatable("narration.item", this.stack.getHoverName()));
    }
}
