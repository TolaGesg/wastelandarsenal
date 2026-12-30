package com.wastelandarsenal.item;

import com.wastelandarsenal.WastelandArsenal;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 废土职业护甲基类：记录单件防咬阻断率与所属套装类型，
 * 路由至 64x64 槽位隔离双层贴身服装贴图（_upper / _legs / _boots）。
 */
public class ArsenalArmorItem extends ArmorItem {

    public enum SetType {
        SCAVENGER("scavenger", "拾荒者厚帆布套", 35,
                "移速 +8%"),
        FIREFIGHTER("firefighter", "消防员阻燃防护套", 50,
                "免疫火焰与岩浆块灼烧伤害，斧类近战伤害 +15%"),
        ANDESITE_WORK("andesite_engineer", "安山铆钉工装套", 45,
                "建造交互距离 +0.5 格，爆炸伤害减免 25%"),
        HAZMAT_SUIT("hazmat_suit", "铜制防化密封服", 55,
                "免疫中毒、凋零与酸蚀减速，防毒面具滤芯损耗降低 35%"),
        BRASS_MECHANIST("brass_mechanist", "黄铜机械技师甲", 60,
                "建造交互距离 +1.0 格，挖掘速度 +12%，摔落伤害减免 40%"),
        RIOT_TACTICAL("riot_tactical", "特警防暴战术甲", 85,
                "近战攻击速度 +8%，高额抗击退"),
        JUGGERNAUT_PLATE("juggernaut_plate", "重装净气防卫甲", 90,
                "防毒面具滤芯损耗降低 50%，爆炸减伤 40%，移速 -5%");

        public final String texturePrefix;
        public final String displayName;
        public final int fullSetBitePercent;
        public final String bonusDesc;
        public final ResourceLocation upperTex;
        public final ResourceLocation legsTex;
        public final ResourceLocation bootsTex;

        SetType(String texturePrefix, String displayName, int fullSetBitePercent, String bonusDesc) {
            this.texturePrefix = texturePrefix;
            this.displayName = displayName;
            this.fullSetBitePercent = fullSetBitePercent;
            this.bonusDesc = bonusDesc;
            this.upperTex = ResourceLocation.fromNamespaceAndPath(
                    WastelandArsenal.MODID, "textures/models/outfit/" + texturePrefix + "_upper.png");
            this.legsTex = ResourceLocation.fromNamespaceAndPath(
                    WastelandArsenal.MODID, "textures/models/outfit/" + texturePrefix + "_legs.png");
            this.bootsTex = ResourceLocation.fromNamespaceAndPath(
                    WastelandArsenal.MODID, "textures/models/outfit/" + texturePrefix + "_boots.png");
        }
    }

    private final SetType setType;
    private final int biteResistancePercent;

    public ArsenalArmorItem(
            Holder<ArmorMaterial> material,
            Type type,
            int durabilityMultiplier,
            SetType setType,
            int biteResistancePercent
    ) {
        super(material, type, new Item.Properties().durability(type.getDurability(durabilityMultiplier)));
        this.setType = setType;
        this.biteResistancePercent = biteResistancePercent;
    }

    public SetType getSetType() {
        return setType;
    }

    public int getBiteResistancePercent() {
        return biteResistancePercent;
    }

    /**
     * 检查玩家是否穿齐指定职业护甲 4 件套。
     */
    public static boolean hasFullSet(Player player, SetType targetSet) {
        int matched = 0;
        for (ItemStack armor : player.getArmorSlots()) {
            if (armor.getItem() instanceof ArsenalArmorItem item && item.getSetType() == targetSet) {
                matched++;
            }
        }
        return matched >= 4;
    }

    /**
     * 汇总玩家 4 个护甲槽的防咬阻断总百分比（上限 90%）。
     */
    public static int getTotalBiteResistancePercent(Player player) {
        int total = 0;
        for (ItemStack armor : player.getArmorSlots()) {
            if (armor.getItem() instanceof ArsenalArmorItem item) {
                total += item.getBiteResistancePercent();
            }
        }
        return Math.min(90, total);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("单件防咬阻断: ")
                .withStyle(ChatFormatting.GRAY)
                .append(Component.literal("+" + biteResistancePercent + "%")
                        .withStyle(ChatFormatting.GOLD))
                .append(Component.literal("（整套防咬阻断率 " + setType.fullSetBitePercent + "%）")
                        .withStyle(ChatFormatting.DARK_GRAY)));

        tooltip.add(Component.literal("[" + setType.displayName + "] 4 件套: ")
                .withStyle(ChatFormatting.DARK_AQUA)
                .append(Component.literal(setType.bonusDesc)
                        .withStyle(ChatFormatting.GRAY)));

        super.appendHoverText(stack, context, tooltip, flag);
    }

    /**
     * 按装备槽位路由至严格隔离的 64x64 双层贴身服装贴图（HEAD/CHEST -> _upper, LEGS -> _legs, FEET -> _boots）。
     */
    @Override
    public @Nullable ResourceLocation getArmorTexture(
            ItemStack stack,
            Entity entity,
            EquipmentSlot slot,
            ArmorMaterial.Layer layer,
            boolean innerModel
    ) {
        return switch (slot) {
            case HEAD, CHEST -> this.setType.upperTex;
            case LEGS -> this.setType.legsTex;
            case FEET -> this.setType.bootsTex;
            default -> this.setType.upperTex;
        };
    }
}
