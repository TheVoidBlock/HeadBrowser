package io.github.thevoidblock.headbrowser.gui.screen;

import io.github.thevoidblock.headbrowser.MinecraftHeadsAPI;
import io.github.thevoidblock.headbrowser.gui.renderer.LayoutRenderer;
import io.github.thevoidblock.headbrowser.gui.util.UIHelper;
import io.github.thevoidblock.headbrowser.gui.widget.ProgressBarWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Function;

import static io.github.thevoidblock.headbrowser.MinecraftHeadsAPI.*;
import static io.github.thevoidblock.headbrowser.gui.util.UIConstants.BORDER_PADDING;
import static io.github.thevoidblock.headbrowser.gui.util.UIConstants.HEADBROWSER_TITLE;
import static io.github.thevoidblock.headbrowser.gui.util.UIHelper.UNKNOWN_SIZE;

public class DownloadingHeadsScreen extends Screen {
    private static final Component MESSAGE = Component.translatable("screen.headbrowser.downloading.message");
    private static final Component DOWNLOAD_FAILED_TEXT = Component.translatable("alert.headbrowser.download-failed");
    private static final int SPACING = 5;

    private final MinecraftHeadsAPI.Heads heads;
    private final Function<Heads, Screen> onFinishedDownloading;

    public DownloadingHeadsScreen(MinecraftHeadsAPI.Heads heads, Function<Heads, Screen> onFinishedDownloading) {
        super(MESSAGE);

        this.heads = heads;
        this.onFinishedDownloading = onFinishedDownloading;
    }

    private ProgressBarWidget progressBar = null;

    @Override
    protected void init() {
        LinearLayout root = new LinearLayout(0, 0, LinearLayout.Orientation.VERTICAL);
        root.spacing(SPACING);
        this.addRenderableOnly(new LayoutRenderer(root, BORDER_PADDING + SPACING));

        root.addChild(buildMessage(UNKNOWN_SIZE));
        root.addChild(buildProgressBar(UNKNOWN_SIZE));

        root.arrangeElements();
        int rootWidth = root.getWidth();

        root.removeChildren();
        root.addChild(buildMessage(rootWidth));
        root.addChild(buildProgressBar(rootWidth));

        UIHelper.renderLayout(root, this, this::addRenderableOnly);
    }

    private LinearLayout buildMessage(int parentWidth) {
        return UIHelper.centerElement(parentWidth, new StringWidget(MESSAGE, this.minecraft.font));
    }

    private LinearLayout buildProgressBar(int parentWidth) {
        this.progressBar = new ProgressBarWidget();
        return UIHelper.centerElement(parentWidth, this.progressBar);
    }

    @Override
    public void tick() {
        super.tick();

        if(DOWNLOADING_STEPS_COMPLETED == DOWNLOADING_STEPS) {
            this.minecraft.gui.setScreen(this.onFinishedDownloading.apply(heads));
        }

        if(DOWNLOADING_STEPS_COMPLETED == DOWNLOAD_FAILED) {
            this.minecraft.gui.setScreen(new AlertScreen(() -> {
                Screen screen = this.minecraft.gui.screen();
                if(screen != null) {
                    screen.onClose();
                }
            }, HEADBROWSER_TITLE, DOWNLOAD_FAILED_TEXT));
        }

        if(DOWNLOADING_STEPS == 0 || progressBar == null) {
            return;
        }

        progressBar.setProgress((float) DOWNLOADING_STEPS_COMPLETED / DOWNLOADING_STEPS);
    }
}
