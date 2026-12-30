package com.wastelandarsenal.registry;

import com.wastelandarsenal.WastelandArsenal;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 专属创造模式物品栏：废土军械（Wasteland Arsenal）。
 * 按近战武器、职业护甲与末日医疗品分组有序排列。
 */
public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, WastelandArsenal.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ARSENAL_TAB =
            CREATIVE_MODE_TABS.register("arsenal_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.wastelandarsenal"))
                    .icon(() -> new ItemStack(ModItems.DIESEL_CHAINSWORD.get()))
                    .displayItems((params, output) -> {
                        // 近战武器（按工业演进顺序排列）
                        output.accept(ModItems.SHARPENED_SCREWDRIVER.get());
                        output.accept(ModItems.STEEL_CROWBAR.get());
                        output.accept(ModItems.FIRE_AXE.get());
                        output.accept(ModItems.PIPE_SPEAR.get());
                        output.accept(ModItems.HEAVY_PIPE_WRENCH.get());

                        output.accept(ModItems.STUN_BATON.get());
                        output.accept(ModItems.GIRDER_SLEDGE.get());
                        output.accept(ModItems.PNEUMATIC_PIKE.get());
                        output.accept(ModItems.RIPPER_MACHETE.get());

                        output.accept(ModItems.TACTICAL_TOMAHAWK.get());
                        output.accept(ModItems.DIESEL_CHAINSWORD.get());
                        output.accept(ModItems.HYDRAULIC_HAMMER.get());
                        output.accept(ModItems.TRENCH_BAYONET.get());

                        // 拾荒者厚帆布套
                        output.accept(ModItems.SCAVENGER_HELMET.get());
                        output.accept(ModItems.SCAVENGER_CHESTPLATE.get());
                        output.accept(ModItems.SCAVENGER_LEGGINGS.get());
                        output.accept(ModItems.SCAVENGER_BOOTS.get());

                        // 消防员阻燃防护套
                        output.accept(ModItems.FIREFIGHTER_HELMET.get());
                        output.accept(ModItems.FIREFIGHTER_CHESTPLATE.get());
                        output.accept(ModItems.FIREFIGHTER_LEGGINGS.get());
                        output.accept(ModItems.FIREFIGHTER_BOOTS.get());

                        // 安山铆钉工装套
                        output.accept(ModItems.ANDESITE_WORK_HELMET.get());
                        output.accept(ModItems.ANDESITE_WORK_CHESTPLATE.get());
                        output.accept(ModItems.ANDESITE_WORK_LEGGINGS.get());
                        output.accept(ModItems.ANDESITE_WORK_BOOTS.get());

                        // 铜制防化密封服
                        output.accept(ModItems.HAZMAT_HELMET.get());
                        output.accept(ModItems.HAZMAT_CHESTPLATE.get());
                        output.accept(ModItems.HAZMAT_LEGGINGS.get());
                        output.accept(ModItems.HAZMAT_BOOTS.get());

                        // 黄铜机械技师甲
                        output.accept(ModItems.BRASS_MECHANIST_HELMET.get());
                        output.accept(ModItems.BRASS_MECHANIST_CHESTPLATE.get());
                        output.accept(ModItems.BRASS_MECHANIST_LEGGINGS.get());
                        output.accept(ModItems.BRASS_MECHANIST_BOOTS.get());

                        // 特警防暴战术甲
                        output.accept(ModItems.RIOT_HELMET.get());
                        output.accept(ModItems.RIOT_CHESTPLATE.get());
                        output.accept(ModItems.RIOT_LEGGINGS.get());
                        output.accept(ModItems.RIOT_BOOTS.get());

                        // 重装净气防卫甲
                        output.accept(ModItems.JUGGERNAUT_HELMET.get());
                        output.accept(ModItems.JUGGERNAUT_CHESTPLATE.get());
                        output.accept(ModItems.JUGGERNAUT_LEGGINGS.get());
                        output.accept(ModItems.JUGGERNAUT_BOOTS.get());

                        // 末日医疗品
                        output.accept(ModItems.STERILE_BANDAGE.get());
                        output.accept(ModItems.ANTIBIOTIC_CAPSULES.get());
                        output.accept(ModItems.ANTIVIRAL_SERUM.get());
                        output.accept(ModItems.FIELD_MEDKIT.get());

                        // 军用便携油桶
                        output.accept(ModItems.JERRYCAN.get());
                        output.accept(ModItems.HEAVY_JERRYCAN.get());
                    })
                    .build());
}
