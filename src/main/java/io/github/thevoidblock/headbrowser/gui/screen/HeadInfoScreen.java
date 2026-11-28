package io.github.thevoidblock.headbrowser.gui.screen;

import io.github.thevoidblock.headbrowser.api.MinecraftHeadsAPI;
import io.github.thevoidblock.headbrowser.gui.util.UIHelper;
import io.github.thevoidblock.headbrowser.gui.renderer.LayoutRenderer;
import io.github.thevoidblock.headbrowser.gui.widget.InformationBox;
import io.github.thevoidblock.headbrowser.gui.widget.LabeledItemWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import static io.github.thevoidblock.headbrowser.gui.util.UIConstants.BORDER_PADDING;
import static io.github.thevoidblock.headbrowser.gui.util.UIHelper.UNKNOWN_SIZE;

public class HeadInfoScreen extends AbstractChildScreen {
    private static final Component TITLE = Component.translatable("screen.headbrowser.head-info.title");
    private static final Component COPY_TEXT = Component.translatable("screen.headbrowser.head-info.copy");
    private static final int TITLE_LABEL_VERTICAL_OFFSET = 1;
    private static final int COPY_BUTTON_WIDTH = 40;
    private static final int SPACING = 5;

    private final MinecraftHeadsAPI.Head head;
    private final MinecraftHeadsAPI.Heads heads;

    public HeadInfoScreen(MinecraftHeadsAPI.Head head, Screen parent, MinecraftHeadsAPI.Heads heads) {
        super(TITLE, parent);
        this.head = head;
        this.heads = heads;
    }

    @Override
    protected void init() {
        LinearLayout root = new LinearLayout(0, 0, LinearLayout.Orientation.VERTICAL);
        root.spacing(SPACING);
        this.addRenderableOnly(new LayoutRenderer(root, BORDER_PADDING + SPACING));

        root.addChild(buildHeader(UNKNOWN_SIZE));
        root.addChild(buildBody());
        root.addChild(buildFooter(UNKNOWN_SIZE));

        root.arrangeElements();
        int rootWidth = root.getWidth();

        root.removeChildren();
        root.addChild(buildHeader(rootWidth));
        root.addChild(buildBody());
        root.addChild(buildFooter(rootWidth));

        UIHelper.renderLayout(root, this, widget -> {
            if(widget instanceof LabeledItemWidget) {
                this.addRenderableOnly(widget);
            } else {
                this.addRenderableWidget(widget);
            }
        });
    }

    private LinearLayout buildHeader(int parentWidth) {
        return UIHelper.centerElement(parentWidth, new LabeledItemWidget(Component.literal(head.name()), this.minecraft.font, this.head.toItem(), TITLE_LABEL_VERTICAL_OFFSET));
    }

    private LinearLayout buildBody() {
        LinearLayout layout = new LinearLayout(0, 0, LinearLayout.Orientation.VERTICAL);
        layout.spacing(SPACING);

        layout.addChild(getField("name", this.head.name()));
        layout.addChild(getField("texture", this.head.value()));
        layout.addChild(getField("category", this.heads.getCategoryText(head.category()).getString()));
        layout.addChild(getField("category-id", String.valueOf(this.head.category())));

        return layout;
    }

    private LinearLayout getField(String field, String value) {
        LinearLayout layout = new LinearLayout(0, 0, LinearLayout.Orientation.VERTICAL);

        Component labelText = Component.translatableWithFallback("screen.headbrowser.head-info." + field, field);
        layout.addChild(new StringWidget(labelText, this.minecraft.font));

        LinearLayout valueAndCopy = new LinearLayout(0, 0, LinearLayout.Orientation.HORIZONTAL);
        valueAndCopy.addChild(new InformationBox(this.minecraft.font, labelText, value));
        valueAndCopy.addChild(Button.builder(COPY_TEXT, _ -> this.minecraft.keyboardHandler.setClipboard(value)).width(COPY_BUTTON_WIDTH).build());

        layout.addChild(valueAndCopy);

        return layout;
    }

    private LinearLayout buildFooter(int parentWidth) {
        return UIHelper.closeButton(parentWidth, this);
    }
}
