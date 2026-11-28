package io.github.thevoidblock.headbrowser.gui.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.LinearLayout.Orientation;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.screens.Screen;

import java.util.function.Consumer;

import static io.github.thevoidblock.headbrowser.gui.util.UIConstants.CLOSE_BUTTON_TEXT;

public class UIHelper {
    public static final int NO_PARENT_SIZE = -1;

    private static int center(int parentSize, int size) {
        if(parentSize == NO_PARENT_SIZE) {
            return 0;
        }

        return (parentSize - size) / 2;
    }

    public static LinearLayout centerElement(int parentWidth, LayoutElement element) {
        LinearLayout layout = new LinearLayout(0, 0, Orientation.HORIZONTAL);

        layout.addChild(SpacerElement.width(center(parentWidth, element.getWidth())));
        layout.addChild(element);

        return layout;
    }

    private static void centerLayout(Layout layout, Screen parent) {
        layout.setX(center(parent.width, layout.getWidth()));
        layout.setY(center(parent.height, layout.getHeight()));
    }

    public static void renderLayout(Layout layout, Screen parent, Consumer<AbstractWidget> widgetVisitor) {
        layout.arrangeElements();
        centerLayout(layout, parent);
        layout.visitWidgets(widgetVisitor);
    }

    public static LinearLayout closeButton(int parentWidth, Screen parent, Minecraft minecraft) {
        return centerElement(parentWidth, Button.builder(CLOSE_BUTTON_TEXT, _ -> minecraft.gui.setScreen(parent)).width(UIConstants.CLOSE_BUTTON_WIDTH).build());
    }
}
