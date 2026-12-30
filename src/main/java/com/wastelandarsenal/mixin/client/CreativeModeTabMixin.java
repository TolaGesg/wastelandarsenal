package com.wastelandarsenal.mixin.client;

import com.wastelandarsenal.client.UnifiedCreativeTabGroups;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 将已配置的超多子栏模组分组（TaCZ、The Last Day、机械动力系、航空学系）收拢为各自唯一的主标签页，
 * 其余子标签页在创造界面中隐藏，但保留其完整物品列表供侧边分类栏与搜索功能读取。
 */
@Mixin(CreativeModeTab.class)
public abstract class CreativeModeTabMixin {

    @Inject(method = "shouldDisplay", at = @At("RETURN"), cancellable = true)
    private void wastelandarsenal$hideGroupedSubTabs(CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()) {
            return;
        }
        CreativeModeTab self = (CreativeModeTab) (Object) this;
        if (UnifiedCreativeTabGroups.shouldHideTab(self)) {
            cir.setReturnValue(false);
        }
    }
}
