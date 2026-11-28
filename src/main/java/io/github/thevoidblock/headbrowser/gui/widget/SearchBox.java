package io.github.thevoidblock.headbrowser.gui.widget;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

public class SearchBox extends EditBox {
    private static final Component NARRATION = Component.translatable("screen.headbrowser.browse.search");

    private final OnSearch onSearch;

    public SearchBox(Font font, OnSearch onSearch) {
        super(font, NARRATION);

        this.onSearch = onSearch;
    }

    public interface OnSearch {
        void onSearch(KeyEvent event);
    }

    @Override
    public boolean keyPressed(@NonNull KeyEvent event) {
        if(event.key() == InputConstants.KEY_RETURN) {
            this.onSearch.onSearch(event);
        }

        return super.keyPressed(event);
    }
}
