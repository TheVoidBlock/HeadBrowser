package io.github.thevoidblock.headbrowser;

import com.mojang.blaze3d.platform.InputConstants;
import dev.architectury.event.events.client.ClientLifecycleEvent;
import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.registry.client.keymappings.KeyMappingRegistry;
import io.github.thevoidblock.headbrowser.api.MinecraftHeadsAPI;
import io.github.thevoidblock.headbrowser.config.ModConfig;
import io.github.thevoidblock.headbrowser.gui.util.UIConstants;
import io.github.thevoidblock.headbrowser.gui.screen.BrowseScreen;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.AutoConfigClient;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationContext;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.WorldLoader;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.WorldDataConfiguration;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class HeadBrowser {
    public static final String MOD_ID = "headbrowser";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static File MOD_FOLDER;

    public static void init() {
        AutoConfig.register(ModConfig.class, GsonConfigSerializer::new);
        registerBrowseScreenKeyMapping();

        ClientLifecycleEvent.CLIENT_STARTED.register(HeadBrowser::init);
    }

    public static void init(Minecraft minecraft) {
        MOD_FOLDER = new File(minecraft.gameDirectory, MOD_ID);
        readOrDownloadHeads();
    }

    private static void readOrDownloadHeads() {
        if(!MinecraftHeadsAPI.readHeads()) {
            MinecraftHeadsAPI.downloadAndSaveHeads();
        } else if(System.currentTimeMillis() - MinecraftHeadsAPI.HEADS.downloadTime > config().cacheExpirationTime * 1000L) {
            LOGGER.info("Heads cache expired. Downloading new heads");
            MinecraftHeadsAPI.downloadAndSaveHeads();
        }
    }

    private static void registerBrowseScreenKeyMapping() {
        KeyMapping key = new KeyMapping(
                "key.headbrowser.browse",
                InputConstants.KEY_NUMPAD1,
                new KeyMapping.Category(id("main"))
        );

        KeyMappingRegistry.register(key);

        ClientTickEvent.CLIENT_POST.register(minecraft -> {
            if(key.consumeClick()) {
                BrowseScreen.open(minecraft, MinecraftHeadsAPI.HEADS);
            }
        });
    }

    public static ModConfig config() {
        return AutoConfig.getConfigHolder(ModConfig.class).getConfig();
    }

    public static Screen configScreen(Screen parent) {
        return AutoConfigClient.getConfigScreen(ModConfig.class, parent).get();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static boolean componentsBound() {
        try {
            new ItemStack(() -> Items.PLAYER_HEAD);
        } catch (NullPointerException e) {
            return false;
        }

        return true;
    }

    public static CompletableFuture<Optional<WorldCreationContext>> loadResources(Minecraft minecraft) {
        PackRepository vanillaOnlyPackRepository = new PackRepository(new ServerPacksSource(minecraft.directoryValidator()));
        WorldLoader.PackConfig packConfig = new WorldLoader.PackConfig(vanillaOnlyPackRepository, WorldDataConfiguration.DEFAULT, false, true);
        WorldLoader.InitConfig loadConfig = new WorldLoader.InitConfig(packConfig, Commands.CommandSelection.INTEGRATED, LevelBasedPermissionSet.GAMEMASTER);
        return WorldLoader.load(loadConfig, (context) -> new WorldLoader.DataLoadOutput<>(Optional.empty(), context.datapackDimensions()), (resources, _, _, _) -> {
            resources.close();
            return Optional.empty();
        }, Util.backgroundExecutor(), minecraft);
    }

    public static boolean canGetHeadItem(Player player) {
        return player != null && player.isCreative();
    }

    public static Button createBrowseButton(Minecraft minecraft, @Nullable Screen parent) {
        return SpriteIconButton.builder(Component.empty(), _ -> BrowseScreen.open(minecraft, MinecraftHeadsAPI.HEADS, parent), true)
                .sprite(Identifier.fromNamespaceAndPath(MOD_ID, "headbrowser"), UIConstants.DEFAULT_SIZE, UIConstants.DEFAULT_SIZE)
                .size(UIConstants.DEFAULT_SIZE, UIConstants.DEFAULT_SIZE)
                .build();
    }
}
