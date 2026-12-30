package com.wastelandarsenal.item;

import com.wastelandarsenal.WastelandArsenal;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import java.util.List;
import java.util.Locale;

/**
 * 废土军械近战武器统一接口，负责向战斗事件与悬浮提示暴露核心战斗属性。
 */
public interface IArsenalMelee {
    ResourceLocation RANGE_MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath(WastelandArsenal.MODID, "weapon_attack_range");

    /** 爆头额外伤害倍率（例如 0.75 表示命中头部总伤害为 1.75 倍） */
    float getHeadshotBonus();

    /** 是否为双手武器（副手非空时施加挖掘疲劳与伤害减半惩罚） */
    boolean isTwoHanded();

    /** 标称攻击范围（格） */
    double getAttackRange();

    /** 职业或用途关联提示（可为 null） */
    String getRoleHint();

    /** 附加特性描述（可为 null） */
    String getSpecialHint();

    /**
     * 构造 1.21.1 原生 ItemAttributeModifiers：
     * totalDamage = 1.0(空手) + damageModifier
     * totalSpeed  = 4.0(基础) + speedModifier
     * totalRange  = 3.0(基础) + rangeDelta
     */
    static ItemAttributeModifiers buildMeleeAttributes(double totalDamage, double totalSpeed, double totalRange) {
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder()
                .add(
                        Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, totalDamage - 1.0, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND
                )
                .add(
                        Attributes.ATTACK_SPEED,
                        new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, totalSpeed - 4.0, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND
                );
        double rangeDelta = totalRange - 3.0;
        if (Math.abs(rangeDelta) > 1.0e-4) {
            builder.add(
                    Attributes.ENTITY_INTERACTION_RANGE,
                    new AttributeModifier(RANGE_MODIFIER_ID, rangeDelta, AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.MAINHAND
            );
        }
        return builder.build();
    }

    /**
     * 统一渲染冷峻硬核末日风格近战武器词条。
     */
    default void appendArsenalTooltip(List<Component> tooltip) {
        tooltip.add(Component.literal("攻击范围: ")
                .withStyle(ChatFormatting.GRAY)
                .append(Component.literal(String.format(Locale.ROOT, "%.1f 格", getAttackRange()))
                        .withStyle(ChatFormatting.WHITE)));

        if (isTwoHanded()) {
            tooltip.add(Component.literal("双手武器")
                    .withStyle(ChatFormatting.GOLD)
                    .append(Component.literal(" · 副手持物将导致动作迟缓与伤害减半")
                            .withStyle(ChatFormatting.DARK_GRAY)));
        } else {
            tooltip.add(Component.literal("单手武器").withStyle(ChatFormatting.DARK_GRAY));
        }

        if (getHeadshotBonus() > 0.0F) {
            tooltip.add(Component.literal(String.format(Locale.ROOT, "+%.2f 爆头伤害加成", getHeadshotBonus()))
                    .withStyle(ChatFormatting.RED));
        }

        if (getSpecialHint() != null && !getSpecialHint().isEmpty()) {
            tooltip.add(Component.literal(getSpecialHint()).withStyle(ChatFormatting.AQUA));
        }

        if (getRoleHint() != null && !getRoleHint().isEmpty()) {
            tooltip.add(Component.literal(getRoleHint()).withStyle(ChatFormatting.GRAY));
        }

        tooltip.add(Component.literal("可拆解").withStyle(ChatFormatting.GREEN));
    }
}
