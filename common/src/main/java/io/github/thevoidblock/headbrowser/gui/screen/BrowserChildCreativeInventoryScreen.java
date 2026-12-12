package io.github.thevoidblock.headbrowser.gui.screen;

import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.ContainerInput;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class BrowserChildCreativeInventoryScreen extends CreativeModeInventoryScreen {
    private final Screen parent;

    public BrowserChildCreativeInventoryScreen(Minecraft client, Screen parent) {
        super(Objects.requireNonNull(client.player), client.player.connection.enabledFeatures(), client.options.operatorItemsTab().get());
        this.parent = parent;
    }

    @Override
    protected void slotClicked(@Nullable SlotWidget slotWidget, int slotId, int buttonNum, @NonNull ContainerInput containerInput) {
        super.slotClicked(slotWidget, slotId, buttonNum, containerInput);
        this.onClose();
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(parent);
    }
}
