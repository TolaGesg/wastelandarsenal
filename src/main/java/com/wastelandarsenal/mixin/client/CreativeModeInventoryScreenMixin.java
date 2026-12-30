package com.wastelandarsenal.mixin.client;

import com.wastelandarsenal.client.UnifiedCreativeSidebar;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.common.CreativeModeTabRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * 将统一分类侧边栏挂载至创造模式物品栏界面，并在分页前剔除已收拢的子标签页，消除空白占位。
 * priority = 1100 确保在 TaCZ 自带的 CreativeModeInventoryScreenMixin 之后执行。
 */
@Mixin(value = CreativeModeInventoryScreen.class, priority = 1100)
public abstract class CreativeModeInventoryScreenMixin extends AbstractContainerScreen<CreativeModeInventoryScreen.ItemPickerMenu> {

    @Shadow
    private static CreativeModeTab selectedTab;

    @Shadow
    private float scrollOffs;

    @Unique
    private UnifiedCreativeSidebar wastelandarsenal$sidebar;

    protected CreativeModeInventoryScreenMixin(CreativeModeInventoryScreen.ItemPickerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Redirect(
            method = "init",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/neoforged/neoforge/common/CreativeModeTabRegistry;getSortedCreativeModeTabs()Ljava/util/List;"
            )
    )
    private List<CreativeModeTab> wastelandarsenal$filterHiddenGroupedTabs() {
        return CreativeModeTabRegistry.getSortedCreativeModeTabs().stream()
                .filter(CreativeModeTab::shouldDisplay)
                .toList();
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void wastelandarsenal$initSidebar(CallbackInfo ci) {
        CreativeModeInventoryScreen self = (CreativeModeInventoryScreen) (Object) this;
        this.wastelandarsenal$sidebar = new UnifiedCreativeSidebar(self, () -> this.scrollOffs = 0.0F);
        this.wastelandarsenal$sidebar.init(this::addRenderableWidget, selectedTab);
    }

    @Inject(method = "selectTab", at = @At("TAIL"))
    private void wastelandarsenal$onSelectTab(CreativeModeTab tab, CallbackInfo ci) {
        if (this.wastelandarsenal$sidebar != null) {
            this.wastelandarsenal$sidebar.onSelectTab(tab);
        }
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void wastelandarsenal$syncSidebarBeforeRender(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (this.wastelandarsenal$sidebar != null) {
            this.wastelandarsenal$sidebar.syncPositions();
        }
    }

    @Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
    private void wastelandarsenal$onSidebarMouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY, CallbackInfoReturnable<Boolean> cir) {
        if (this.wastelandarsenal$sidebar != null
                && this.wastelandarsenal$sidebar.handleMouseScrolled(mouseX, mouseY, scrollY)) {
            cir.setReturnValue(true);
        }
    }
}
