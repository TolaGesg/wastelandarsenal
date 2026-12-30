package com.wastelandarsenal.client;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * 统一创造模式标签页分组配置：
 * 1. TaCZ（永恒枪械工坊）
 * 2. The Last Day（末日建筑与装饰）
 * 3. 机械动力及工业附属（不含航空学体系）
 * 4. 机械动力：航空学及航空学附属（独立于机械动力）
 */
public final class UnifiedCreativeTabGroups {

    public record TabGroup(
            String id,
            Component allLabel,
            Set<String> namespaces,
            List<String> namespaceOrder,
            List<String> pathOrder,
            String preferredMasterId,
            String preferredAllIconPath
    ) {
        public boolean owns(ResourceLocation tabId) {
            return tabId != null && namespaces.contains(tabId.getNamespace());
        }

        /** 收集该分组下所有包含物品的创造标签页并按优先级排序 */
        public List<TabEntry> collectSortedTabs() {
            List<TabEntry> result = new ArrayList<>();
            for (var entry : BuiltInRegistries.CREATIVE_MODE_TAB.entrySet()) {
                ResourceLocation id = entry.getKey().location();
                if (owns(id)) {
                    CreativeModeTab tab = entry.getValue();
                    if (!tab.getDisplayItems().isEmpty()) {
                        result.add(new TabEntry(id, tab));
                    }
                }
            }
            result.sort(Comparator
                    .comparingInt((TabEntry e) -> {
                        int nsIdx = namespaceOrder.indexOf(e.id().getNamespace());
                        return nsIdx >= 0 ? nsIdx : (namespaceOrder.size() + 100);
                    })
                    .thenComparingInt(e -> {
                        int pIdx = pathOrder.indexOf(e.id().getPath());
                        return pIdx >= 0 ? pIdx : (pathOrder.size() + 100);
                    })
                    .thenComparing(e -> e.id().toString()));
            return result;
        }

        /** 动态确定该分组保留在创造栏中的唯一主标签页 */
        public CreativeModeTab resolveMasterTab() {
            if (preferredMasterId != null && !preferredMasterId.isEmpty()) {
                ResourceLocation pref = ResourceLocation.tryParse(preferredMasterId);
                if (pref != null) {
                    CreativeModeTab tab = BuiltInRegistries.CREATIVE_MODE_TAB.get(pref);
                    if (tab != null && !tab.getDisplayItems().isEmpty()) {
                        return tab;
                    }
                }
            }
            List<TabEntry> sorted = collectSortedTabs();
            return sorted.isEmpty() ? null : sorted.get(0).tab();
        }
    }

    public record TabEntry(ResourceLocation id, CreativeModeTab tab) {
    }

    /** 1. TaCZ 永恒枪械工坊 */
    public static final TabGroup TACZ = new TabGroup(
            "tacz",
            Component.literal("全部枪械与配件"),
            Set.of("tacz"),
            List.of("tacz"),
            List.of(
                    "other", "ammo", "pistol", "rifle", "dmr", "sniper",
                    "shotgun", "smg", "mg", "rpg",
                    "scope", "muzzle", "stock", "grip", "extended_mag", "laser"
            ),
            "tacz:other",
            "rifle"
    );

    /** 2. The Last Day 末日建筑与装饰 */
    public static final TabGroup THE_LAST_DAY = new TabGroup(
            "the_last_day",
            Component.literal("全部末日装饰"),
            Set.of("the_last_day"),
            List.of("the_last_day"),
            List.of(),
            null,
            null
    );

    /** 3. 机械动力及常规工业附属（不含航空学与航空学附属） */
    public static final TabGroup CREATE = new TabGroup(
            "create",
            Component.literal("全部机械动力"),
            Set.of(
                    "create",
                    "createaddition",
                    "createdieselgenerators",
                    "createmetallurgy",
                    "createoreexcavation",
                    "createcraftedbeginning",
                    "create_mobile_packages",
                    "createbigcannons",
                    "sentrymechanicalarm",
                    "vintage",
                    "rubberworks",
                    "createcobblestone",
                    "create_connected",
                    "create_power_loader",
                    "createdeco",
                    "interiors",
                    "create_central_kitchen",
                    "sliceanddice",
                    "create_dragons_plus"
            ),
            List.of(
                    "create",
                    "create_connected",
                    "createaddition",
                    "createdieselgenerators",
                    "createmetallurgy",
                    "createoreexcavation",
                    "createcraftedbeginning",
                    "create_mobile_packages",
                    "vintage",
                    "rubberworks",
                    "createcobblestone",
                    "create_power_loader",
                    "createbigcannons",
                    "sentrymechanicalarm",
                    "createdeco",
                    "interiors",
                    "create_central_kitchen",
                    "sliceanddice",
                    "create_dragons_plus"
            ),
            List.of("base", "palettes"),
            "create:base",
            "base"
    );

    /** 4. 机械动力：航空学及航空学/载具物理附属（独立于机械动力） */
    public static final TabGroup AERONAUTICS = new TabGroup(
            "aeronautics",
            Component.literal("全部航空学与载具"),
            Set.of(
                    "aeronautics",
                    "offroad",
                    "simulated",
                    "create_flight_control",
                    "createpropulsion",
                    "let_it_walk",
                    "dashpanels",
                    "sable",
                    "tacz_aero_compat"
            ),
            List.of(
                    "aeronautics",
                    "offroad",
                    "simulated",
                    "create_flight_control",
                    "createpropulsion",
                    "let_it_walk",
                    "dashpanels",
                    "sable",
                    "tacz_aero_compat"
            ),
            List.of(),
            null,
            null
    );

    /** 5. 安全工艺（SecurityCraft） */
    public static final TabGroup SECURITY_CRAFT = new TabGroup(
            "securitycraft",
            Component.literal("全部安全工艺"),
            Set.of("securitycraft"),
            List.of("securitycraft"),
            List.of("technical_tab", "explosives_tab", "decoration_tab"),
            null,
            null
    );

    public static final List<TabGroup> ALL_GROUPS = List.of(TACZ, THE_LAST_DAY, CREATE, AERONAUTICS, SECURITY_CRAFT);

    private UnifiedCreativeTabGroups() {
    }

    /** 查找标签页所属的分组（不属于任何收拢分组则返回 null） */
    public static TabGroup findGroup(CreativeModeTab tab) {
        if (tab == null) {
            return null;
        }
        ResourceLocation id = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab);
        if (id == null) {
            return null;
        }
        for (TabGroup group : ALL_GROUPS) {
            if (group.owns(id)) {
                return group;
            }
        }
        return null;
    }

    /** 判断某个标签页是否应被隐藏（属于某个多标签分组，且不是该分组唯一保留的主标签页） */
    public static boolean shouldHideTab(CreativeModeTab tab) {
        TabGroup group = findGroup(tab);
        if (group == null) {
            return false;
        }
        CreativeModeTab master = group.resolveMasterTab();
        return master != null && master != tab;
    }

    /** 若该标签页是某个分组的主标签页且该分组包含 >=2 个子标签页，则返回对应分组，否则返回 null */
    public static TabGroup findActiveGroupForMaster(CreativeModeTab tab) {
        TabGroup group = findGroup(tab);
        if (group == null) {
            return null;
        }
        CreativeModeTab master = group.resolveMasterTab();
        if (master != tab) {
            return null;
        }
        return group.collectSortedTabs().size() > 1 ? group : null;
    }
}
