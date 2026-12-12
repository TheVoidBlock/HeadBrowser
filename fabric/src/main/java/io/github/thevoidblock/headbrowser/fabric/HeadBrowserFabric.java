package io.github.thevoidblock.headbrowser.fabric;

import io.github.thevoidblock.headbrowser.HeadBrowser;
import net.fabricmc.api.ClientModInitializer;

public final class HeadBrowserFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HeadBrowser.init();
    }
}
