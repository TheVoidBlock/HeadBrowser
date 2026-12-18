package io.github.thevoidblock.headbrowser.gui.screen;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.blaze3d.platform.InputConstants;
import io.github.thevoidblock.headbrowser.*;
import io.github.thevoidblock.headbrowser.api.MinecraftAPI;
import io.github.thevoidblock.headbrowser.api.MinecraftHeadsAPI;
import io.github.thevoidblock.headbrowser.gui.util.UIConstants;
import io.github.thevoidblock.headbrowser.gui.util.UIHelper;
import io.github.thevoidblock.headbrowser.gui.renderer.LayoutRenderer;
import io.github.thevoidblock.headbrowser.gui.widget.ItemSlotButton;
import io.github.thevoidblock.headbrowser.gui.widget.ScalableCheckbox;
import io.github.thevoidblock.headbrowser.gui.widget.SearchBox;
import io.github.thevoidblock.headbrowser.gui.widget.SettingsButton;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.util.*;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import static io.github.thevoidblock.headbrowser.HeadBrowser.MOD_FOLDER;
import static io.github.thevoidblock.headbrowser.HeadBrowser.LOGGER;
import static io.github.thevoidblock.headbrowser.api.MinecraftHeadsAPI.HEADS;
import static io.github.thevoidblock.headbrowser.api.MinecraftHeadsAPI.Heads;
import static io.github.thevoidblock.headbrowser.gui.util.UIConstants.BORDER_PADDING;
import static io.github.thevoidblock.headbrowser.gui.util.UIConstants.HEADBROWSER_TITLE;
import static io.github.thevoidblock.headbrowser.gui.util.UIHelper.UNKNOWN_SIZE;

public class BrowseScreen extends AbstractChildScreen {
    private static final Component SEARCH_ICON = Component.literal("\uD83D\uDD0E");
    private static final Component LOADING_RESOURCES = Component.translatable("screen.headbrowser.browse.loading-resources");
    private static final int HEAD_GRID_ROWS = 7;
    private static final int HEAD_GRID_COLUMNS = 7;
    private static final int CHECKBOX_SIZE = 13;
    private static final int SPACING = 11;
    private static final int SURROUNDING_PAGE_BUTTONS = 1;
    private static final int PAGE_BUTTON_PADDING = 4;
    private static final int PAGE_BUTTON_GAP = 5;
    private static final int FAVORITES_BUTTON_WIDTH = 60;
    private static final int SETTINGS_BUTTON_OFFSET = 2;

    private final Heads heads;
    private List<MinecraftHeadsAPI.Head> filteredHeads;
    private MinecraftHeadsAPI.Head playerLookupHead;
    private final Map<Integer, Boolean> enabledCategories = new HashMap<>();
    private int page = 0;
    private String searchQuery = "";
    private Button searchButton;
    private SearchBox searchBox;
    private boolean favoritesActive = false;
    private final Favorites favorites = new Favorites();

    public BrowseScreen(Heads heads, Screen parent) {
        super(HEADBROWSER_TITLE, parent);

        this.heads = heads;

        favorites.load();
        heads.categories.keySet().forEach(id -> enabledCategories.put(id, true));
        resetFilterHeads();
    }

    private static void openInternal(Minecraft minecraft, MinecraftHeadsAPI.Heads heads, Screen parent) {
        minecraft.gui.setScreen(HEADS.data.isEmpty() ? new DownloadingHeadsScreen(heads, BrowseScreen::new, parent) : new BrowseScreen(heads, parent));
    }

    public static void open(Minecraft minecraft, Heads heads, Screen parent) {
        if(HeadBrowser.componentsBound()) {
            BrowseScreen.openInternal(minecraft, heads, parent);
        } else {
            minecraft.gui.setScreen(new LoadingScreen(LOADING_RESOURCES, parent));
            HeadBrowser.loadResources(minecraft).thenAccept(_ -> BrowseScreen.openInternal(minecraft, heads, parent));
        }
    }

    public static void open(Minecraft minecraft, Heads heads) {
        open(minecraft, heads, minecraft.gui.screen());
    }

    @Override
    public void init() {
        LinearLayout root = new LinearLayout(0, 0, LinearLayout.Orientation.VERTICAL);
        root.spacing(SPACING);
        this.addRenderableOnly(new LayoutRenderer(root, SPACING));

        root.addChild(buildHeader(UNKNOWN_SIZE));
        root.addChild(buildBody(UNKNOWN_SIZE));
        root.addChild(buildFooter(UNKNOWN_SIZE));

        root.arrangeElements();
        int rootWidth = root.getWidth();

        root.removeChildren();
        root.addChild(buildHeader(rootWidth));
        root.addChild(buildBody(rootWidth));
        root.addChild(buildFooter(rootWidth));

        UIHelper.renderLayout(root, this, this::addRenderableWidget);

        this.addRenderableWidget(new SettingsButton(root.getX() + rootWidth - SettingsButton.SIZE + SETTINGS_BUTTON_OFFSET, root.getY() - SETTINGS_BUTTON_OFFSET, this, this.minecraft));

        this.setInitialFocus(this.searchBox);
    }

    private LinearLayout buildHeader(int parentWidth) {
        return UIHelper.centerElement(parentWidth, new StringWidget(HEADBROWSER_TITLE, minecraft.font));
    }

    private GridLayout buildHeadGrid() {
        GridLayout layout = new GridLayout();

        int offset = headsPerPage() * page;

        if(showPlayerLookupHead()) {
            --offset;
        }

        for(int row = 0; row < HEAD_GRID_ROWS; ++row) {
            for(int column = 0; column < HEAD_GRID_COLUMNS; ++column) {
                if(showPlayerLookupHead() && row == 0 && column == 0) {
                    layout.addChild(getHeadButton(playerLookupHead), row, column);
                    continue;
                }

                int index = row * HEAD_GRID_COLUMNS + column + offset;

                if(index >= filteredHeads.size()) {
                    layout.addChild(ItemSlotButton.getSpacer(), row, column);
                } else {
                    layout.addChild(getHeadButton(filteredHeads.get(index)), row, column);
                }
            }
        }

        return layout;
    }

    private boolean showPlayerLookupHead() {
        return playerLookupHead != null && !favoritesActive;
    }

    private int headsPerPage() {
        int headsPerPage = HEAD_GRID_COLUMNS * HEAD_GRID_ROWS;

        if(showPlayerLookupHead()) {
            --headsPerPage;
        }

        return headsPerPage;
    }

    private LinearLayout buildSearch(GridLayout headGrid) {
        this.searchBox = new SearchBox(minecraft.font, event -> {
            if(this.searchButton != null) {
                this.searchButton.playDownSound(minecraft.getSoundManager());
                this.searchButton.onPress(event);
            }
        });

        this.searchButton = Button.builder(SEARCH_ICON, _ -> {
            this.searchQuery = this.searchBox.getValue();
            this.filter();
            lookupPlayer();
        }).width(UIConstants.SLIM_BUTTON_WIDTH).build();

        this.searchBox.setWidth(headGrid.getWidth() - searchButton.getWidth());
        this.searchBox.setValue(this.searchQuery);

        LinearLayout layout = new LinearLayout(0, 0, LinearLayout.Orientation.HORIZONTAL);
        layout.addChild(this.searchBox);
        layout.addChild(this.searchButton);

        return layout;
    }

    private LinearLayout buildSearchAndHeads(int parentWidth) {
        GridLayout headGrid = buildHeadGrid();
        headGrid.arrangeElements();

        LinearLayout search = buildSearch(headGrid);

        LinearLayout layout = new LinearLayout(0, 0, LinearLayout.Orientation.VERTICAL);
        layout.addChild(search);
        layout.addChild(headGrid);

        layout.spacing(SPACING);

        if(parentWidth != UNKNOWN_SIZE) {
            this.addRenderableOnly(new LayoutRenderer(search, BORDER_PADDING));
            this.addRenderableOnly(new LayoutRenderer(headGrid, BORDER_PADDING));
        }

        return layout;
    }

    private LinearLayout buildCategories(int parentWidth) {
        LinearLayout layout = new LinearLayout(0, 0, LinearLayout.Orientation.VERTICAL);

        heads.categories.keySet().forEach(id -> layout.addChild(new ScalableCheckbox(heads.getCategoryText(id), minecraft.font, CHECKBOX_SIZE, enabledCategories.get(id), (checkbox, input) -> {
            if(input.hasAltDown() || input.hasShiftDown() || input.hasControlDown()) {
                this.enabledCategories.replaceAll((key, enabled) -> Objects.equals(key, id) == enabled);
            } else {
                this.enabledCategories.put(id, !checkbox.isChecked());
            }

            this.filter();
            this.rebuildWidgets();
        })));

        if(parentWidth != UNKNOWN_SIZE) {
            this.addRenderableOnly(new LayoutRenderer(layout, BORDER_PADDING));
        }

        return layout;
    }

    private LinearLayout buildBody(int parentWidth) {
        LinearLayout layout = new LinearLayout(0, 0, LinearLayout.Orientation.HORIZONTAL);
        layout.addChild(buildSearchAndHeads(parentWidth));
        layout.addChild(buildCategories(parentWidth));

        layout.spacing(SPACING);

        layout.arrangeElements();

        return UIHelper.centerElement(parentWidth, layout);
    }

    private LinearLayout buildFooter(int parentWidth) {
        LinearLayout pageButtons = buildPageButtons();

        pageButtons.addChild(SpacerElement.width(SPACING));
        pageButtons.addChild(buildFavoritesButton());

        pageButtons.arrangeElements();

        if(parentWidth != -1) {
            this.addRenderableOnly(new LayoutRenderer(pageButtons, BORDER_PADDING));
        }

        return UIHelper.centerElement(parentWidth, pageButtons);
    }

    private Button buildFavoritesButton() {
        return Button.builder(favoritesActive ? Component.translatable("screen.headbrowser.browse.browser") : Component.translatable("screen.headbrowser.browse.favorites"), _ -> {
            this.favoritesActive = !this.favoritesActive;
            this.filter();
        }).width(FAVORITES_BUTTON_WIDTH).build();
    }

    private LinearLayout buildPageButtons() {
        int lastPage = this.getLastPage();
        int firstPage = this.getFirstPage();

        SpacerElement spacer = SpacerElement.width(PAGE_BUTTON_GAP);

        LinearLayout layout = new LinearLayout(0, 0, LinearLayout.Orientation.HORIZONTAL);
        layout.addChild(pageButton("<", this.page - 1));

        layout.addChild(spacer);

        layout.addChild(pageButton(this.getFirstPage()));

        for(int pageAddition = -SURROUNDING_PAGE_BUTTONS; pageAddition <= SURROUNDING_PAGE_BUTTONS; ++pageAddition) {
            int pageButtonNumber = this.page + pageAddition;
            if(pageButtonNumber > getFirstPage() && pageButtonNumber < lastPage) {
                layout.addChild(pageButton(pageButtonNumber));
            }
        }

        if(firstPage != lastPage) {
            layout.addChild(pageButton(lastPage));
        }

        layout.addChild(spacer);

        layout.addChild(pageButton(">", this.page + 1));

        return layout;
    }

    private int getLastPage() {
        return (this.filteredHeads.size() - 1) / headsPerPage();
    }

    private int getFirstPage() {
        return 0;
    }

    private Button pageButton(String label, int page) {
        Component text = Component.literal(label);

        Button button = Button.builder(text, _ -> {
            this.page = page;
            this.rebuildWidgets();
        }).width(minecraft.font.width(text) + PAGE_BUTTON_PADDING * 2).build();

        button.active = page != this.page && page >= 0 && page <= getLastPage();

        return button;
    }

    private Button pageButton(int page) {
        return pageButton(String.valueOf(page + 1), page);
    }

    private void resetFilterHeads() {
        if(favoritesActive) {
            this.filteredHeads = new ArrayList<>(favorites.heads);
        } else {
            this.filteredHeads = new ArrayList<>(heads.data);
        }
    }

    private void filter() {
        resetFilterHeads();
        filterCategories();
        filterSearch();

        this.page = 0;
        this.rebuildWidgets();
    }

    private void lookupPlayer() {
        MinecraftAPI.downloadSkin(searchQuery).thenAccept(skin ->
                this.setPlayerLookupHead(new MinecraftHeadsAPI.Head(skin.gameProfile().name() + "'s Head", skin.value(), -1))
        ).exceptionally(_ -> {
            this.setPlayerLookupHead(null);
            return null;
        });
    }

    private void setPlayerLookupHead(MinecraftHeadsAPI.Head head) {
        this.minecraft.execute(() -> {
            this.playerLookupHead = head;
            this.rebuildWidgets();
        });
    }

    private void filterCategories() {
        filteredHeads.removeIf(head -> enabledCategories.containsKey(head.category()) && !enabledCategories.get(head.category()));
    }

    private void filterSearch() {
        filteredHeads.removeIf(head -> {
            String[] keywords = searchQuery.toLowerCase().split(" ");

            for(String keyword : keywords) {
                if(!head.name().toLowerCase().contains(keyword)) {
                    return true;
                }
            }

            return false;
        });
    }

    private ItemSlotButton getHeadButton(MinecraftHeadsAPI.Head head) {
        ItemStack stack = head.toItem();
        ItemSlotButton button = new ItemSlotButton(stack, (_, input) -> onHeadClicked(input, head));
        button.setTooltip(Styler.StyleHeadTooltip(head.name(), head.category(), this.favoritesActive, this.minecraft.player));
        return button;
    }

    private void onHeadClicked(InputWithModifiers input, MinecraftHeadsAPI.Head head) {
        if(input.input() == InputConstants.MOUSE_BUTTON_RIGHT) {
            if(input.hasShiftDown()) {
                addToOrRemoveFromFavorites(head);
            } else {
                minecraft.gui.setScreen(new HeadInfoScreen(head, this, this.heads));
            }
        } else if(input.input() == InputConstants.MOUSE_BUTTON_MIDDLE) {
            this.confirmSkinChange(head);
        } else {
            getHead(head);
        }
    }

    private void getHead(MinecraftHeadsAPI.Head head) {
        LocalPlayer player = this.minecraft.player;

        if(!HeadBrowser.canGetHeadItem(player)) {
            return;
        }

        minecraft.gui.setScreen(new BrowserChildCreativeInventoryScreen(minecraft, this));
        player.containerMenu.setCarried(head.toItem());
    }

    private void confirmSkinChange(MinecraftHeadsAPI.Head head) {
        this.minecraft.gui.setScreen(new ConfirmScreen(Component.translatable("confirm.headbrowser.equip-skin", head.name()), this, () -> MinecraftAPI.changeSkin(head, this, this.minecraft)));
    }

    private void addToOrRemoveFromFavorites(MinecraftHeadsAPI.Head head) {
        if(favoritesActive) {
            favorites.deleteHead(head);
            this.filter();
        } else {
            favorites.saveHead(head);
        }
    }

    private static class Favorites {
        private static final Gson GSON = new GsonBuilder().create();
        private static final File FILE = new File(MOD_FOLDER, "favorites.json");

        public List<MinecraftHeadsAPI.Head> heads = new ArrayList<>();

        private void save() {
            //noinspection ResultOfMethodCallIgnored
            MOD_FOLDER.mkdirs();

            try(FileWriter writer = new FileWriter(FILE)) {
                writer.write(GSON.toJson(heads));
            } catch (IOException e) {
                LOGGER.error("Failed to save favorite heads", e);
            }
        }

        private void load() {
            try {
                List<MinecraftHeadsAPI.Head> heads = GSON.fromJson(Files.readString(FILE.toPath()), new TypeToken<List<MinecraftHeadsAPI.Head>>(){}.getType());
                if(heads != null) this.heads = heads;
            } catch (NoSuchFileException ignored) {
            } catch (IOException e) {
                LOGGER.error("Failed to read favorite heads", e);
            }
        }

        public void saveHead(MinecraftHeadsAPI.Head head) {
            load();
            heads.add(head);
            save();
        }

        public void deleteHead(MinecraftHeadsAPI.Head head) {
            heads.remove(head);
            save();
        }
    }
}
