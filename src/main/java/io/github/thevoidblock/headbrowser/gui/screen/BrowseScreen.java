package io.github.thevoidblock.headbrowser.gui.screen;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.blaze3d.platform.InputConstants;
import io.github.thevoidblock.headbrowser.*;
import io.github.thevoidblock.headbrowser.gui.util.UIConstants;
import io.github.thevoidblock.headbrowser.gui.util.UIHelper;
import io.github.thevoidblock.headbrowser.gui.renderer.LayoutRenderer;
import io.github.thevoidblock.headbrowser.gui.widget.ItemSlotButton;
import io.github.thevoidblock.headbrowser.gui.widget.ScalableCheckbox;
import io.github.thevoidblock.headbrowser.gui.widget.SearchBox;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;

import java.util.*;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import static io.github.thevoidblock.headbrowser.MinecraftHeadsAPI.HEADS;
import static io.github.thevoidblock.headbrowser.MinecraftHeadsAPI.Heads;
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

    private final static Gson GSON = new GsonBuilder().create();

    private final Heads heads;
    private List<MinecraftHeadsAPI.Head> filteredHeads;
    private MinecraftHeadsAPI.Head playerLookupHead;
    private final Map<Integer, Boolean> enabledCategories = new HashMap<>();
    private int page = 0;
    private String searchQuery = "";
    private Button searchButton = null;
    private SearchBox searchBox = null;

    public BrowseScreen(Heads heads, Screen parent) {
        super(HEADBROWSER_TITLE, parent);

        this.heads = heads;

        heads.categories.keySet().forEach(id -> enabledCategories.put(id, true));
        resetFilterHeads();
    }

    private static void openInternal(Minecraft minecraft, MinecraftHeadsAPI.Heads heads, Screen parent) {
        minecraft.gui.setScreen(HEADS.data.isEmpty() ? new DownloadingHeadsScreen(heads, BrowseScreen::new, parent) : new BrowseScreen(heads, parent));
    }

    public static void open(Minecraft minecraft, Heads heads) {
        Screen parent = minecraft.gui.screen();

        if(HeadBrowser.componentsBound()) {
            BrowseScreen.openInternal(minecraft, heads, parent);
        } else {
            minecraft.gui.setScreen(new LoadingScreen(LOADING_RESOURCES));
            HeadBrowser.loadResources().thenAccept(_ -> BrowseScreen.openInternal(minecraft, heads, parent));
        }
    }

    @Override
    public void init() {
        LinearLayout root = new LinearLayout(0, 0, LinearLayout.Orientation.VERTICAL);
        root.spacing(SPACING);
        this.addRenderableOnly(new LayoutRenderer(root, SPACING));

        LinearLayout body = buildBody();

        root.addChild(buildHeader(UNKNOWN_SIZE));
        root.addChild(body);
        root.addChild(buildFooter(UNKNOWN_SIZE));

        root.arrangeElements();
        int rootWidth = root.getWidth();

        root.removeChildren();
        root.addChild(buildHeader(rootWidth));
        root.addChild(body);
        root.addChild(buildFooter(rootWidth));

        UIHelper.renderLayout(root, this, this::addRenderableWidget);

        this.setInitialFocus(this.searchBox);
    }

    private LinearLayout buildHeader(int parentWidth) {
        return UIHelper.centerElement(parentWidth, new StringWidget(HEADBROWSER_TITLE, minecraft.font));
    }

    private GridLayout buildHeadGrid() {
        GridLayout layout = new GridLayout();

        int offset = headsPerPage() * page;

        boolean playerLookupHeadExists = playerLookupHead != null;

        if(playerLookupHeadExists) {
            --offset;
        }

        for(int row = 0; row < HEAD_GRID_ROWS; ++row) {
            for(int column = 0; column < HEAD_GRID_COLUMNS; ++column) {
                if(playerLookupHeadExists && row == 0 && column == 0) {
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

        this.addRenderableOnly(new LayoutRenderer(layout, BORDER_PADDING));

        return layout;
    }

    private int headsPerPage() {
        int headsPerPage = HEAD_GRID_COLUMNS * HEAD_GRID_ROWS;

        if(playerLookupHead != null) {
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
        }).width(UIConstants.SLIM_BUTTON_WIDTH).build();

        this.searchBox.setWidth(headGrid.getWidth() - searchButton.getWidth());
        this.searchBox.setValue(this.searchQuery);

        LinearLayout layout = new LinearLayout(0, 0, LinearLayout.Orientation.HORIZONTAL);
        layout.addChild(this.searchBox);
        layout.addChild(this.searchButton);

        this.addRenderableOnly(new LayoutRenderer(layout, BORDER_PADDING));

        return layout;
    }

    private LinearLayout buildSearchAndHeads() {
        GridLayout headGrid = buildHeadGrid();
        headGrid.arrangeElements();

        LinearLayout layout = new LinearLayout(10, 10, LinearLayout.Orientation.VERTICAL);
        layout.addChild(buildSearch(headGrid));
        layout.addChild(headGrid);

        layout.spacing(SPACING);

        return layout;
    }

    private LinearLayout buildCategories() {
        LinearLayout layout = new LinearLayout(0, 0, LinearLayout.Orientation.VERTICAL);

        heads.categories.keySet().forEach(id -> {
            layout.addChild(new ScalableCheckbox(heads.getCategoryText(id), minecraft.font, CHECKBOX_SIZE, enabledCategories.get(id), (checkbox, input) -> {
                if(input.hasAltDown() || input.hasShiftDown() || input.hasControlDown()) {
                    this.enabledCategories.replaceAll((key, enabled) -> Objects.equals(key, id) == enabled);
                } else {
                    this.enabledCategories.put(id, !checkbox.isChecked());
                }

                this.filter();
                this.rebuildWidgets();
            }));
        });

        this.addRenderableOnly(new LayoutRenderer(layout, BORDER_PADDING));

        return layout;
    }

    private LinearLayout buildBody() {
        LinearLayout layout = new LinearLayout(0, 0, LinearLayout.Orientation.HORIZONTAL);
        layout.addChild(buildSearchAndHeads());
        layout.addChild(buildCategories());

        layout.spacing(SPACING);

        return layout;
    }

    private LinearLayout buildFooter(int parentWidth) {
        LinearLayout pageButtons = buildPageButtons();
        pageButtons.arrangeElements();

        if(parentWidth != -1) {
            this.addRenderableOnly(new LayoutRenderer(pageButtons, BORDER_PADDING));
        }

        return UIHelper.centerElement(parentWidth, pageButtons);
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
        this.filteredHeads = new ArrayList<>(heads.data);
    }

    private void filter() {
        resetFilterHeads();
        filterCategories();
        filterSearch();
        lookupPlayer();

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
        filteredHeads.removeIf(head -> !enabledCategories.get(head.category()));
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
        button.setTooltip(Styler.StyleHeadTooltip(head.name(), head.category(), false));
        return button;
    }

    private void onHeadClicked(InputWithModifiers input, MinecraftHeadsAPI.Head head) {
        if(input.input() == InputConstants.MOUSE_BUTTON_RIGHT) {
            minecraft.gui.setScreen(new HeadInfoScreen(head, this, this.heads));
        } if(input.input() == InputConstants.MOUSE_BUTTON_MIDDLE) {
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
}
