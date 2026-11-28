package io.github.thevoidblock.headbrowser.gui.widget;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

public class InformationBox extends EditBox {
    private static final int TEXT_COLOR = 0xFFFFFFFF;

    public InformationBox(Font font, Component narration, String information) {
        super(font, narration);

        this.setEditable(false);
        this.setValue(information);
        this.setTextColorUneditable(TEXT_COLOR);
        this.setTextColor(TEXT_COLOR);
    }

    @Override
    public void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractWidgetRenderState(graphics, mouseX, mouseY, a);

        if(isHovered()) {
            graphics.requestCursor(CursorTypes.IBEAM);
        }
    }
}
