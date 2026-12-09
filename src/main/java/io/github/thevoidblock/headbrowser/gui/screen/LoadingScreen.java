package io.github.thevoidblock.headbrowser.gui.screen;

import io.github.thevoidblock.headbrowser.gui.renderer.LayoutRenderer;
import io.github.thevoidblock.headbrowser.gui.util.UIHelper;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class LoadingScreen extends AbstractChildScreen {
    private static final int PADDING = 25;

    public LoadingScreen(Component message, Screen parent) {
        super(message, parent);
    }

    @Override
    protected void init() {
        LinearLayout root = new LinearLayout(0, 0, LinearLayout.Orientation.VERTICAL);
        this.addRenderableOnly(new LayoutRenderer(root, PADDING));
        root.addChild(new MultiLineTextWidget(this.getTitle(), this.minecraft.font));
        UIHelper.renderLayout(root, this, this::addRenderableOnly);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
