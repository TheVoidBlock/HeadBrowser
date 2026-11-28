package io.github.thevoidblock.headbrowser;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.thevoidblock.headbrowser.gui.util.UIConstants;
import io.github.thevoidblock.headbrowser.gui.screen.BrowseScreen;
import io.github.thevoidblock.headbrowser.gui.screen.BrowserChildCreativeInventoryScreen;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationContext;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.WorldLoader;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.WorldDataConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static java.lang.String.format;

public class HeadBrowser implements ClientModInitializer {
    public static final String MOD_ID = "headbrowser";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final Minecraft MINECRAFT = Minecraft.getInstance();
    public static final String ISSUES_URL = "https://github.com/TheVoidBlock/HeadBrowser/issues/new";
//    public static final io.github.thevoidblock.headbrowser.HeadBrowserConfig CONFIG = io.github.thevoidblock.headbrowser.HeadBrowserConfig.createAndLoad(); TODO
    public static final File MOD_FOLDER = new File(MINECRAFT.gameDirectory, MOD_ID);

    @Override
    public void onInitializeClient() {
//        if(CONFIG.modEnabled()) { TODO: Read config
            if(!MinecraftHeadsAPI.readHeads()) {
                MinecraftHeadsAPI.downloadAndSaveHeads();
            }
//            } else if(currentTimeMillis() - MinecraftHeadsAPI.HEADS.downloadTime > CONFIG.cacheExpirationTime() * 1000L) {
//                LOGGER.info("Heads cache expired. Downloading new heads");
//                MinecraftHeadsAPI.downloadAndSaveHeads();
//            }
//        }

        KeyBindings.registerBindFunctions();
        ClientTickScheduler.register();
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

    public static CompletableFuture<Optional<WorldCreationContext>> loadResources() {
        PackRepository vanillaOnlyPackRepository = new PackRepository(new ServerPacksSource(MINECRAFT.directoryValidator()));
        WorldLoader.PackConfig packConfig = new WorldLoader.PackConfig(vanillaOnlyPackRepository, WorldDataConfiguration.DEFAULT, false, true);
        WorldLoader.InitConfig loadConfig = new WorldLoader.InitConfig(packConfig, Commands.CommandSelection.INTEGRATED, LevelBasedPermissionSet.GAMEMASTER);
        return WorldLoader.load(loadConfig, (context) -> new WorldLoader.DataLoadOutput<>(Optional.empty(), context.datapackDimensions()), (resources, _, _, _) -> {
            resources.close();
            return Optional.empty();
        }, Util.backgroundExecutor(), MINECRAFT);
    }

    private static void presentError(String message, String error) {
//        CLIENT.gui.setScreen(new ErrorScreen(message, error)); TODO
    }

    public static void error(String message, Exception e) {
        LOGGER.error(message, e);
        if(MINECRAFT.isGameLoadFinished()) presentError(message, e.toString());
    }

    public static boolean canGetHeadItem(Player player) {
        return player != null && player.isCreative();
    }

    public static void getItem(ItemStack item) {
        LocalPlayer player = MINECRAFT.player;
        if(player == null) return;
        if(InputConstants.isKeyDown(InputConstants.MOD_ALT)) MINECRAFT.gui.setScreen(new BrowserChildCreativeInventoryScreen(MINECRAFT, MINECRAFT.gui.screen()));
        else MINECRAFT.gui.setScreen(new InventoryScreen(player));
        player.containerMenu.setCarried(item);

        if(MINECRAFT.hasSingleplayerServer()) {
            MinecraftServer server = MINECRAFT.getSingleplayerServer();
            assert server != null;
            ServerPlayer serverPlayer = server.getPlayerList().getPlayer(player.getUUID());
            assert serverPlayer != null;
            serverPlayer.containerMenu.setCarried(item);
        }
    }

    public static Button createBrowseButton() {
        return SpriteIconButton.builder(Component.empty(), _ -> BrowseScreen.open(MINECRAFT, MinecraftHeadsAPI.HEADS), true)
                .sprite(Identifier.fromNamespaceAndPath(MOD_ID, "headbrowser"), UIConstants.DEFAULT_SIZE, UIConstants.DEFAULT_SIZE)
                .size(UIConstants.DEFAULT_SIZE, UIConstants.DEFAULT_SIZE)
                .build();
    }
}
