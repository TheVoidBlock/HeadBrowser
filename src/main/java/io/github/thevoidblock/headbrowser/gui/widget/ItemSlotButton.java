package io.github.thevoidblock.headbrowser.gui.widget;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.thevoidblock.headbrowser.gui.util.UIConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.NonNull;

import static io.github.thevoidblock.headbrowser.gui.util.UIConstants.ITEM_SIZE;

public class ItemSlotButton extends Button {
    private static final int SLOT_SIZE = ITEM_SIZE;
    private static final int SLOT_ITEM_SIZE_DIFF = SLOT_SIZE - ITEM_SIZE;
    private static final int HIGHLIGHT_COLOR = 0x80FFFFFF;
    private static final int HIGHLIGHT_PADDING = 1;

    private final ItemStack stack;
    private final OnPressWithInput onPress;

    public ItemSlotButton(int x, int y, ItemStack stack, OnPressWithInput onPress) {
        super(x, y, SLOT_SIZE, SLOT_SIZE, Component.empty(), _ -> {}, Button.DEFAULT_NARRATION);

        this.stack = stack;
        this.onPress = onPress;
    }

    public ItemSlotButton(ItemStack stack, OnPressWithInput onPress) {
        this(0, 0, stack, onPress);
    }

    public static ItemSlotButton getSpacer() {
        ItemSlotButton spacer = new ItemSlotButton(0, 0, Items.AIR.getDefaultInstance(), (_, _) -> {});
        spacer.active = false;
        return spacer;
    }

    @Override
    public boolean isHovered() {
        return super.isHovered() && this.active;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, UIConstants.SLOT_SPRITE, this.getX(), this.getY(), SLOT_SIZE, SLOT_SIZE);

        graphics.item(stack, this.getX() + SLOT_ITEM_SIZE_DIFF / 2, this.getY() + SLOT_ITEM_SIZE_DIFF / 2);

        if(this.isHoveredOrFocused()) {
            graphics.fill(this.getX() + HIGHLIGHT_PADDING, this.getY() + HIGHLIGHT_PADDING, this.getX() + this.getWidth() - HIGHLIGHT_PADDING, this.getY() + this.getHeight() - HIGHLIGHT_PADDING, HIGHLIGHT_COLOR);
        }
    }

    @Override
    protected boolean isValidClickButton(@NonNull MouseButtonInfo buttonInfo) {
        int button = buttonInfo.button();
        return button == InputConstants.MOUSE_BUTTON_LEFT || button == InputConstants.MOUSE_BUTTON_RIGHT || button == InputConstants.MOUSE_BUTTON_MIDDLE;
    }

    @Override
    public void onPress(@NonNull InputWithModifiers input) {
        this.onPress.onPress(this, input);
    }

    public interface OnPressWithInput {
        void onPress(Button button, InputWithModifiers input);
    }
}
