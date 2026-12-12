package io.github.thevoidblock.headbrowser.config;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;

import static io.github.thevoidblock.headbrowser.HeadBrowser.MOD_ID;

@Config(name = MOD_ID)
public class ModConfig implements ConfigData {
    public boolean tooltipHints = true;
    public boolean pauseButton = true;
    public boolean titleButton = true;
    public long cacheExpirationTime = 86400;
}
