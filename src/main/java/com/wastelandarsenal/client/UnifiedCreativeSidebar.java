package com.wastelandarsenal.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * 通用创造物品栏侧边子分类筛选栏。
 * 支持 TaCZ、The Last Day、机械动力及工业附属、机械动力：航空学及附属四个独立分组，
 * 每个分组独立记忆上次选中的分类与滚动位置，并自动避让左侧已有控件（如 TaCZ 多枪包筛选栏）。
 */
public final class UnifiedCreativeSidebar {

    private static final int VISIBLE_SLOTS = 5;
    private static final int TAB_WIDTH = 26;
    private static final int TAB_HEIGHT = 24;
    private static final int TAB_SPACING = 2;
    private static final int TOP_OFFSET = 6;

    /** 按分组 ID 独立记忆上次选中的子分类与滚动偏移 */
    private static final Map<String, String> REMEMBERED_SELECTION = new HashMap<>();
    private static final Map<String, Integer> REMEMBERED_SCROLL = new HashMap<>();

    private final CreativeModeInventoryScreen screen;
    private final Runnable resetScroll;
    private final List<CategoryButton> categoryButtons = new ArrayList<>(VISIBLE_SLOTS);
    private final List<CategoryEntry> categories = new ArrayList<>();

    private Button upButton;
    private Button downButton;
    private UnifiedCreativeTabGroups.TabGroup activeGroup = null;
    private int scrollOffset = 0;
    private int currentSidebarX = 0;

    public UnifiedCreativeSidebar(CreativeModeInventoryScreen screen, Runnable resetScroll) {
        this.screen = screen;
        this.resetScroll = resetScroll;
    }

    /** 在 CreativeModeInventoryScreen.init() 中创建并注册所有侧边控件 */
    public void init(Consumer<AbstractWidget> addWidget, CreativeModeTab currentTab) {
        this.categoryButtons.clear();
        int baseX = computeSidebarX();
        int baseY = screen.getGuiTop() + TOP_OFFSET;

        for (int i = 0; i < VISIBLE_SLOTS; i++) {
            int y = baseY + i * (TAB_HEIGHT + TAB_SPACING);
            CategoryButton btn = new CategoryButton(baseX, y);
            btn.visible = false;
            this.categoryButtons.add(btn);
            addWidget.accept(btn);
        }

        int navX = baseX + (TAB_WIDTH - 20) / 2;
        this.upButton = Button.builder(Component.literal("▲"), b -> scroll(-1))
                .bounds(navX, baseY - 14, 20, 12)
                .tooltip(Tooltip.create(Component.literal("上一页分类")))
                .build();
        this.upButton.visible = false;
        addWidget.accept(this.upButton);

        int bottomY = baseY + VISIBLE_SLOTS * (TAB_HEIGHT + TAB_SPACING);
        this.downButton = Button.builder(Component.literal("▼"), b -> scroll(1))
                .bounds(navX, bottomY, 20, 12)
                .tooltip(Tooltip.create(Component.literal("下一页分类")))
                .build();
        this.downButton.visible = false;
        addWidget.accept(this.downButton);

        onSelectTab(currentTab);
    }

    /** 切换创造栏主标签页时更新显隐与物品列表 */
    public void onSelectTab(CreativeModeTab tab) {
        UnifiedCreativeTabGroups.TabGroup group = UnifiedCreativeTabGroups.findActiveGroupForMaster(tab);
        if (group == null) {
            this.activeGroup = null;
            hideAll();
            return;
        }
        this.activeGroup = group;
        rebuildCategories(group);
        ensureValidSelection(group);
        syncPositions();
        refreshButtons();
        applySelectedCategoryItems();
    }

    /** 每帧渲染前动态同步坐标（自动避让左侧已有控件如 TaCZ 枪包栏） */
    public void syncPositions() {
        if (this.activeGroup == null) {
            return;
        }
        int targetX = computeSidebarX();
        int baseY = screen.getGuiTop() + TOP_OFFSET;
        this.currentSidebarX = targetX;

        for (int i = 0; i < categoryButtons.size(); i++) {
            CategoryButton btn = categoryButtons.get(i);
            btn.setX(targetX);
            btn.setY(baseY + i * (TAB_HEIGHT + TAB_SPACING));
        }

        int navX = targetX + (TAB_WIDTH - 20) / 2;
        if (upButton != null) {
            upButton.setX(navX);
            upButton.setY(baseY - 14);
        }
        if (downButton != null) {
            downButton.setX(navX);
            downButton.setY(baseY + VISIBLE_SLOTS * (TAB_HEIGHT + TAB_SPACING));
        }
    }

    /** 鼠标在侧边栏区域滚动时上下翻页分类 */
    public boolean handleMouseScrolled(double mouseX, double mouseY, double scrollY) {
        if (this.activeGroup == null || maxScroll() <= 0) {
            return false;
        }
        int minX = currentSidebarX - 4;
        int maxX = currentSidebarX + TAB_WIDTH + 4;
        int minY = screen.getGuiTop() - 16;
        int maxY = screen.getGuiTop() + TOP_OFFSET + VISIBLE_SLOTS * (TAB_HEIGHT + TAB_SPACING) + 16;
        if (mouseX >= minX && mouseX <= maxX && mouseY >= minY && mouseY <= maxY) {
            scroll(scrollY > 0 ? -1 : 1);
            return true;
        }
        return false;
    }

    private int computeSidebarX() {
        int defaultX = screen.getGuiLeft() - TAB_WIDTH;
        boolean occupiedByOtherWidget = false;
        for (var child : screen.children()) {
            if (child instanceof AbstractWidget widget && widget.visible && !isOwnWidget(widget)) {
                int wx = widget.getX();
                if (wx >= screen.getGuiLeft() - 40 && wx < screen.getGuiLeft()) {
                    occupiedByOtherWidget = true;
                    break;
                }
            }
        }
        return occupiedByOtherWidget ? (screen.getGuiLeft() - TAB_WIDTH - 32) : defaultX;
    }

    private boolean isOwnWidget(AbstractWidget widget) {
        if (widget == upButton || widget == downButton) {
            return true;
        }
        for (CategoryButton btn : categoryButtons) {
            if (btn == widget) {
                return true;
            }
        }
        return false;
    }

    private void rebuildCategories(UnifiedCreativeTabGroups.TabGroup group) {
        this.categories.clear();
        List<UnifiedCreativeTabGroups.TabEntry> tabs = group.collectSortedTabs();

        List<ItemStack> allItems = new ArrayList<>();
        ItemStack allIcon = new ItemStack(Items.CHEST);
        for (var entry : tabs) {
            allItems.addAll(entry.tab().getDisplayItems());
            if (group.preferredAllIconPath() != null
                    && group.preferredAllIconPath().equals(entry.id().getPath())
                    && !entry.tab().getIconItem().isEmpty()) {
                allIcon = entry.tab().getIconItem();
            }
        }
        if (allIcon.is(Items.CHEST) && !tabs.isEmpty()) {
            ItemStack fallback = tabs.get(0).tab().getIconItem();
            if (!fallback.isEmpty()) {
                allIcon = fallback;
            }
        }
        this.categories.add(new CategoryEntry("all", group.allLabel(), allIcon, allItems));

        for (var entry : tabs) {
            CreativeModeTab tab = entry.tab();
            ItemStack icon = tab.getIconItem();
            if (icon.isEmpty()) {
                icon = tab.getDisplayItems().iterator().next();
            }
            List<ItemStack> list = new ArrayList<>(tab.getDisplayItems());
            this.categories.add(new CategoryEntry(entry.id().toString(), tab.getDisplayName(), icon, list));
        }
    }

    private void ensureValidSelection(UnifiedCreativeTabGroups.TabGroup group) {
        String key = REMEMBERED_SELECTION.getOrDefault(group.id(), "all");
        boolean found = false;
        for (CategoryEntry entry : categories) {
            if (entry.key.equals(key)) {
                found = true;
                break;
            }
        }
        if (!found) {
            REMEMBERED_SELECTION.put(group.id(), "all");
        }
        int savedScroll = REMEMBERED_SCROLL.getOrDefault(group.id(), 0);
        this.scrollOffset = Math.max(0, Math.min(savedScroll, maxScroll()));
    }

    private String currentSelectionKey() {
        if (this.activeGroup == null) {
            return "all";
        }
        return REMEMBERED_SELECTION.getOrDefault(this.activeGroup.id(), "all");
    }

    private int maxScroll() {
        return Math.max(0, categories.size() - VISIBLE_SLOTS);
    }

    private void scroll(int delta) {
        int next = Math.max(0, Math.min(scrollOffset + delta, maxScroll()));
        if (next != scrollOffset) {
            scrollOffset = next;
            if (this.activeGroup != null) {
                REMEMBERED_SCROLL.put(this.activeGroup.id(), scrollOffset);
            }
            refreshButtons();
        }
    }

    private void selectCategory(CategoryEntry entry) {
        if (entry == null || this.activeGroup == null) {
            return;
        }
        REMEMBERED_SELECTION.put(this.activeGroup.id(), entry.key);
        refreshButtons();
        applySelectedCategoryItems();
    }

    private void applySelectedCategoryItems() {
        String selectedKey = currentSelectionKey();
        CategoryEntry selected = null;
        for (CategoryEntry entry : categories) {
            if (entry.key.equals(selectedKey)) {
                selected = entry;
                break;
            }
        }
        if (selected == null && !categories.isEmpty()) {
            selected = categories.get(0);
        }
        if (selected == null) {
            return;
        }
        CreativeModeInventoryScreen.ItemPickerMenu menu = screen.getMenu();
        menu.items.clear();
        menu.items.addAll(selected.items);
        resetScroll.run();
        menu.scrollTo(0.0F);
    }

    private void refreshButtons() {
        String selectedKey = currentSelectionKey();
        for (int i = 0; i < categoryButtons.size(); i++) {
            int idx = scrollOffset + i;
            CategoryButton btn = categoryButtons.get(i);
            if (this.activeGroup != null && idx < categories.size()) {
                CategoryEntry entry = categories.get(idx);
                btn.setEntry(entry, entry.key.equals(selectedKey));
                btn.visible = true;
            } else {
                btn.setEntry(null, false);
                btn.visible = false;
            }
        }

        boolean showNav = this.activeGroup != null && maxScroll() > 0;
        if (upButton != null) {
            upButton.visible = showNav;
            upButton.active = scrollOffset > 0;
        }
        if (downButton != null) {
            downButton.visible = showNav;
            downButton.active = scrollOffset < maxScroll();
        }
    }

    private void hideAll() {
        for (CategoryButton btn : categoryButtons) {
            btn.visible = false;
        }
        if (upButton != null) {
            upButton.visible = false;
        }
        if (downButton != null) {
            downButton.visible = false;
        }
    }

    private record CategoryEntry(String key, Component label, ItemStack icon, List<ItemStack> items) {
    }

    private final class CategoryButton extends AbstractWidget {
        private CategoryEntry entry;
        private boolean selected;

        CategoryButton(int x, int y) {
            super(x, y, TAB_WIDTH, TAB_HEIGHT, Component.empty());
        }

        void setEntry(CategoryEntry entry, boolean selected) {
            this.entry = entry;
            this.selected = selected;
            if (entry != null) {
                Component tip = entry.label.copy().append(Component.literal(" (" + entry.items.size() + ")"));
                this.setTooltip(Tooltip.create(tip));
            } else {
                this.setTooltip(null);
            }
        }

        @Override
        public void onClick(double mouseX, double mouseY) {
            if (this.entry != null) {
                selectCategory(this.entry);
            }
        }

        @Override
        protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            if (this.entry == null) {
                return;
            }
            int x = getX();
            int y = getY();
            int w = this.selected ? (TAB_WIDTH + 3) : TAB_WIDTH;
            int drawX = this.selected ? (x - 1) : x;

            int borderColor = this.selected ? 0xFFFFFFFF : (this.isHoveredOrFocused() ? 0xFFE0E0E0 : 0xFF373737);
            int bgColor = this.selected ? 0xFFC6C6C6 : (this.isHoveredOrFocused() ? 0xFFA0A0A0 : 0xFF8B8B8B);
            int innerHighlight = this.selected ? 0xFFFFFFFF : 0xFFB0B0B0;
            int innerShadow = 0xFF555555;

            guiGraphics.fill(drawX, y, drawX + w, y + TAB_HEIGHT, borderColor);
            guiGraphics.fill(drawX + 1, y + 1, drawX + w - (this.selected ? 0 : 1), y + TAB_HEIGHT - 1, bgColor);
            guiGraphics.fill(drawX + 1, y + 1, drawX + w - (this.selected ? 0 : 1), y + 2, innerHighlight);
            guiGraphics.fill(drawX + 1, y + 1, drawX + 2, y + TAB_HEIGHT - 1, innerHighlight);
            guiGraphics.fill(drawX + 1, y + TAB_HEIGHT - 2, drawX + w - (this.selected ? 0 : 1), y + TAB_HEIGHT - 1, innerShadow);

            int iconX = drawX + (TAB_WIDTH - 16) / 2;
            int iconY = y + (TAB_HEIGHT - 16) / 2;
            guiGraphics.renderItem(this.entry.icon, iconX, iconY);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            this.defaultButtonNarrationText(output);
        }
    }
}
