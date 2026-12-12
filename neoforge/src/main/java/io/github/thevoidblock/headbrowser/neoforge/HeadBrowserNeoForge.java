package io.github.thevoidblock.headbrowser.neoforge;

import io.github.thevoidblock.headbrowser.HeadBrowser;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(HeadBrowser.MOD_ID)
public final class HeadBrowserNeoForge {
    public HeadBrowserNeoForge(ModContainer modContainer) {
        HeadBrowser.init();

        modContainer.registerExtensionPoint(IConfigScreenFactory.class, (_, parent) -> HeadBrowser.configScreen(parent));
    }
}
