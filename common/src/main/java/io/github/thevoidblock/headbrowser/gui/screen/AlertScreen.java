package io.github.thevoidblock.headbrowser.gui.screen;

import io.github.thevoidblock.headbrowser.gui.renderer.LayoutRenderer;
import io.github.thevoidblock.headbrowser.gui.util.UIHelper;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import static io.github.thevoidblock.headbrowser.gui.util.UIHelper.UNKNOWN_SIZE;

public class AlertScreen extends AbstractChildScreen {
    private static final int PADDING = 25;
    private static final int SPACING = 10;
    private static final int MAX_WIDTH = 250;

    public AlertScreen(Component message, Screen parent) {
        super(message, parent);
    }

    @Override
    protected void init() {
        LinearLayout root = new LinearLayout(0, 0, LinearLayout.Orientation.VERTICAL);
        root.spacing(SPACING);
        this.addRenderableOnly(new LayoutRenderer(root, PADDING));

        root.addChild(buildMessage(UNKNOWN_SIZE));
        root.addChild(buildCloseButton(UNKNOWN_SIZE));

        root.arrangeElements();
        int rootWidth = root.getWidth();

        root.removeChildren();
        root.addChild(buildMessage(rootWidth));
        root.addChild(buildCloseButton(rootWidth));

        UIHelper.renderLayout(root, this, this::addRenderableWidget);
    }

    private LinearLayout buildMessage(int parentWidth) {
        MultiLineTextWidget messageWidget = new MultiLineTextWidget(this.getTitle(), this.minecraft.font);
        messageWidget.setMaxWidth(MAX_WIDTH);
        return UIHelper.centerElement(parentWidth, messageWidget);
    }

    private LinearLayout buildCloseButton(int parentWidth) {
        return UIHelper.closeButton(parentWidth, this);
    }
}
