package io.github.thevoidblock.headbrowser.gui.renderer;

import io.github.thevoidblock.headbrowser.gui.util.UIConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.renderer.RenderPipelines;
import org.jspecify.annotations.NonNull;

public class LayoutRenderer implements Renderable {
    final Layout layout;
    final int padding;

    public LayoutRenderer(Layout layout, int padding) {
        this.layout = layout;
        this.padding = padding;
    }

    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, UIConstants.SURFACE_SPRITE, layout.getX() - padding, layout.getY() - padding, layout.getWidth() + padding * 2, layout.getHeight() + padding * 2);
    }
}
