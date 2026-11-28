package io.github.thevoidblock.headbrowser.gui.widget;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

public class ProgressBarWidget extends AbstractWidget {
    private static final Component TITLE = Component.translatable("screen.headbrowser.downloading.message");
    private static final int DEFAULT_BACKGROUND_COLOR = 0xFF1B1B1B;
    private static final int DEFAULT_FOREGROUND_COLOR = 0xFF00FF00;
    private static final int DEFAULT_WIDTH = 100;
    private static final int DEFAULT_HEIGHT = 10;

    private final int backgroundColor;
    private final int foregroundColor;

    private float progress = 0;

    public ProgressBarWidget(int x, int y, int width, int height, int backgroundColor, int foregroundColor) {
        super(x, y, width, height, TITLE);

        this.backgroundColor = backgroundColor;
        this.foregroundColor = foregroundColor;
    }

    public ProgressBarWidget(int width, int height) {
        this(0, 0, width, height, DEFAULT_BACKGROUND_COLOR, DEFAULT_FOREGROUND_COLOR);
    }

    public ProgressBarWidget() {
        this(DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    public void setProgress(float progress) {
        this.progress = progress;
    }

    @Override
    protected void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        graphics.fill(this.getX(), this.getY(), this.getX() + this.getWidth(), this.getY() + this.getHeight(), this.backgroundColor);
        graphics.fill(this.getX(), this.getY(), (int) (this.getX() + this.getWidth() * progress), this.getY() + this.getHeight(), this.foregroundColor);
    }

    @Override
    protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, this.message);
    }
}
