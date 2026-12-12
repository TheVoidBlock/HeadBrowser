package io.github.thevoidblock.headbrowser.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.thevoidblock.headbrowser.gui.screen.BrowseScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(Tooltip.class)
public class TooltipMixin {
    @WrapOperation(method = "splitTooltip", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;split(Lnet/minecraft/network/chat/FormattedText;I)Ljava/util/List;"))
    private static List<FormattedCharSequence> increaseMaxWidth(Font instance, FormattedText input, int maxWidth, Operation<List<FormattedCharSequence>> original, @Local(argsOnly = true, name = "minecraft") Minecraft minecraft) {
        return original.call(instance, input, minecraft.gui.screen() instanceof BrowseScreen screen ? screen.width : maxWidth);
    }
}
