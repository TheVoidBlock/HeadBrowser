package io.github.thevoidblock.headbrowser.gui.widget;

import io.github.thevoidblock.headbrowser.HeadBrowser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public class SettingsButton extends Button {
    private static final Identifier COG_SPRITE = HeadBrowser.id("cog");
    private static final Identifier COG_HIGHLIGHTED_SPRITE = HeadBrowser.id("cog_highlighted");
    public static final int SIZE = 12;

    public SettingsButton(int x, int y, Screen parent, Minecraft minecraft) {
        super(x, y, SIZE, SIZE, Component.empty(), _ -> minecraft.gui.setScreen(HeadBrowser.configScreen(parent)), Button.DEFAULT_NARRATION);
    }

    private Identifier getSprite() {
        if(this.isHoveredOrFocused()) {
            return COG_HIGHLIGHTED_SPRITE;
        } else {
            return COG_SPRITE;
        }
    }

    @Override
    protected void extractContents(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, getSprite(), this.getX(), this.getY(), this.getWidth(), this.getHeight());
    }
}
