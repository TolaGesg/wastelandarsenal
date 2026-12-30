package com.wastelandarsenal.item;

import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * 废土破拆斧类基类（破拆消防斧 / 合金战术破门战斧）：
 * 原生保留破盾与高效劈木特性，支持破门双倍效率与暴击增伤。
 */
public class ArsenalAxeItem extends AxeItem implements IArsenalMelee {
    private final float headshotBonus;
    private final boolean twoHanded;
    private final double attackRange;
    private final boolean breachDoubleSpeed;
    private final float extraCritMultiplier;
    private final String specialHint;
    private final String roleHint;

    public ArsenalAxeItem(
            double totalDamage,
            double totalSpeed,
            double totalRange,
            float headshotBonus,
            boolean twoHanded,
            int maxDurability,
            String specialHint,
            String roleHint
    ) {
        this(totalDamage, totalSpeed, totalRange, headshotBonus, twoHanded, maxDurability,
                false, 0.0F, specialHint, roleHint);
    }

    public ArsenalAxeItem(
            double totalDamage,
            double totalSpeed,
            double totalRange,
            float headshotBonus,
            boolean twoHanded,
            int maxDurability,
            boolean breachDoubleSpeed,
            float extraCritMultiplier,
            String specialHint,
            String roleHint
    ) {
        super(Tiers.IRON, new Item.Properties()
                .stacksTo(1)
                .durability(maxDurability)
                .attributes(IArsenalMelee.buildMeleeAttributes(totalDamage, totalSpeed, totalRange)));
        this.headshotBonus = headshotBonus;
        this.twoHanded = twoHanded;
        this.attackRange = totalRange;
        this.breachDoubleSpeed = breachDoubleSpeed;
        this.extraCritMultiplier = extraCritMultiplier;
        this.specialHint = specialHint;
        this.roleHint = roleHint;
    }

    public float getExtraCritMultiplier() {
        return extraCritMultiplier;
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        float base = super.getDestroySpeed(stack, state);
        if (breachDoubleSpeed && (state.is(BlockTags.MINEABLE_WITH_AXE)
                || state.is(BlockTags.DOORS)
                || state.getBlock() instanceof DoorBlock)) {
            return base * 2.0F;
        }
        return base;
    }

    @Override
    public float getHeadshotBonus() {
        return headshotBonus;
    }

    @Override
    public boolean isTwoHanded() {
        return twoHanded;
    }

    @Override
    public double getAttackRange() {
        return attackRange;
    }

    @Override
    public String getRoleHint() {
        return roleHint;
    }

    @Override
    public String getSpecialHint() {
        return specialHint;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        appendArsenalTooltip(tooltip);
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
