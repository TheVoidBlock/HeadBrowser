package io.github.thevoidblock.headbrowser.gui.screen;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public abstract class AbstractChildScreen extends Screen {
    protected final Screen parent;

    public AbstractChildScreen(Component title, Screen parent) {
        super(title);

        this.parent = parent;
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(parent);
    }
}
