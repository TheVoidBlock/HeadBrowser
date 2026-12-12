package io.github.thevoidblock.headbrowser.gui.screen;

import io.github.thevoidblock.headbrowser.mixin.ScreenAccessor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public abstract class AbstractChildScreen extends Screen {
    protected final Screen parent;

    public AbstractChildScreen(Component title, Screen parent) {
        super(title);

        this.parent = parent;
    }

    protected void addRenderableOnly(Renderable renderable) {
        ((ScreenAccessor) this).getRenderables().add(renderable);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(parent);
    }
}
