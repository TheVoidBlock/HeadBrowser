package io.github.thevoidblock.headbrowser.gui.util;

import io.github.thevoidblock.headbrowser.HeadBrowser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class UIConstants {
    public static final Identifier SURFACE_SPRITE = HeadBrowser.id("surface");
    public static final Identifier SLOT_SPRITE = HeadBrowser.id("slot");

    public static int DEFAULT_SIZE = 20;
    public static int SLIM_BUTTON_WIDTH = 15;
    public static final int BORDER_PADDING = 4;
    public static final int ITEM_SIZE = 16;
    public static final int LABEL_GAP = 2;
    public static final int CLOSE_BUTTON_WIDTH = 50;
    public static final Component CLOSE_BUTTON_TEXT = Component.translatable("ui.headbrowser.close");
    public static final Component HEADBROWSER_TITLE = Component.translatable("ui.headbrowser.title");
}
