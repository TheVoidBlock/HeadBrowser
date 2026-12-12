package io.github.thevoidblock.headbrowser;

import static io.github.thevoidblock.headbrowser.HeadBrowser.MINECRAFT;
import static io.github.thevoidblock.headbrowser.HeadBrowser.config;
import static io.github.thevoidblock.headbrowser.api.MinecraftHeadsAPI.HEADS;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

public class Styler {
    public static Tooltip StyleHeadTooltip(String name, int categoryId, boolean favoritesActive) {
        MutableComponent nameText = (MutableComponent) Component.nullToEmpty(name);
        nameText.setStyle(Style.EMPTY.withColor(ChatFormatting.YELLOW).withBold(true));

        MutableComponent hints = Component.empty().setStyle(Style.EMPTY.withBold(false).withColor(ChatFormatting.WHITE));

        if(HeadBrowser.canGetHeadItem(MINECRAFT.player)) {
            hints.append(Component.translatable("tooltip.headbrowser.head.left-click-option", Component.translatable("tooltip.headbrowser.head.get-head-option")));
            hints.append("\n");
        }

        hints.append(Component.translatable("tooltip.headbrowser.head.middle-click-option", Component.translatable("tooltip.headbrowser.head.equip-as-skin-option")));

        hints.append("\n");
        hints.append(Component.translatable("tooltip.headbrowser.head.right-click-option", Component.translatable("tooltip.headbrowser.head.view-head-info-option")));

        hints.append("\n");
        hints.append(Component.translatable("tooltip.headbrowser.head.shift-right-click-option", favoritesActive ? Component.translatable("tooltip.headbrowser.head.remove-from-favorites-option") : Component.translatable("tooltip.headbrowser.head.add-to-favorites-option")));

        MutableComponent categoryInfoText = (MutableComponent) HEADS.getCategoryText(categoryId);
        categoryInfoText.setStyle(Style.EMPTY.withBold(false).withColor(ChatFormatting.DARK_GRAY));

        MutableComponent text = Component.empty();
        text.append(nameText);

        if(config().tooltipHints) {
            text.append("\n");
            text.append(hints);
        }

        text.append("\n");
        text.append(categoryInfoText);

        return Tooltip.create(text);
    }
}
