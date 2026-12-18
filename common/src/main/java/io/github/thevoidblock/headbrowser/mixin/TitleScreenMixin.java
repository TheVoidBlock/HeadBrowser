package io.github.thevoidblock.headbrowser.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import dev.architectury.hooks.client.screen.ScreenHooks;
import io.github.thevoidblock.headbrowser.HeadBrowser;
import io.github.thevoidblock.headbrowser.gui.util.UIConstants;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.gui.screens.TitleScreen;

import static io.github.thevoidblock.headbrowser.HeadBrowser.config;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
    protected TitleScreenMixin(Component title) {
        super(title);
    }

    @Shadow
    protected abstract int getHorizontalPosition(int currentButton, int numberOfButtons, int buttonWidth);

    @Definition(id = "numberOfButtons", local = @Local(type = int.class, name = "numberOfButtons"))
    @Expression("numberOfButtons = ?")
    @Inject(method = "init", at = @At(value = "MIXINEXTRAS:EXPRESSION", shift = At.Shift.AFTER))
    private void updateNumberOfButtons(CallbackInfo ci, @Local(name = "numberOfButtons") LocalIntRef numberOfButtons) {
        if(config().titleButton) {
            numberOfButtons.set(numberOfButtons.get() + 1);
        }
    }

    @WrapOperation(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/TitleScreen;getHorizontalPosition(III)I"))
    private int useNumberOfButtons(TitleScreen instance, int currentButton, int numberOfButtons, int buttonWidth, Operation<Integer> original, @Local(name = "numberOfButtons") int realNumberOfButtons) {
        if(config().titleButton) {
            return original.call(instance, currentButton, realNumberOfButtons, buttonWidth);
        } else {
            return original.call(instance, currentButton, numberOfButtons, buttonWidth);
        }
    }

    @Inject(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/SpriteIconButton;setPosition(II)V", ordinal = 1))
    private void addHeadBrowserButton(CallbackInfo ci,  @Local(name = "currentButton") LocalIntRef currentButton, @Local(name = "topPos") int topPos, @Local(name = "numberOfButtons") int numberOfButtons) {
        if(config().titleButton) {
            currentButton.set(currentButton.get() + 1);
            Button headBrowserButton = HeadBrowser.createBrowseButton(this.minecraft, this);

            TitleScreen self = (TitleScreen) (Object) this;
            ScreenHooks.addRenderableWidget(self, headBrowserButton);

            headBrowserButton.setPosition(getHorizontalPosition(currentButton.get(), numberOfButtons, UIConstants.DEFAULT_SIZE), topPos);
        }
    }
}
