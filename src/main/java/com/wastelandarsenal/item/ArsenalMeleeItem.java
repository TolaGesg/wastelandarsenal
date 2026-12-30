package com.wastelandarsenal.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * 废土近战武器通用实现（支持破门撬棍、震荡电击、破盾重锤、横扫锯刃、穿甲链锯剑、液压冲击波）。
 */
public class ArsenalMeleeItem extends Item implements IArsenalMelee {

    public enum WeaponAbility {
        NONE,
        STUN_SHOCK,        // 黄铜高频电击棍：30 ticks 缓慢 IV + 虚弱 I + 电流啪嗒声
        SHIELD_CRUSHER,    // 重型工字钢破障锤：破盾重击 + 额外 50% 钝击伤害
        SWEEP_CLEAVE,      // 链式切割锯刃刀：横扫清群
        ARMOR_PIERCE_SAW,  // 柴油动力链锯剑：宽幅横扫 + 无视 30% 护甲
        HYDRAULIC_SHOCK    // 液压冲击重锤：满蓄力命中触发 2.5 格锥形冲击波（5.0 伤害 + 强力击飞）
    }

    private final float headshotBonus;
    private final boolean twoHanded;
    private final double attackRange;
    private final boolean crowbarPry;
    private final double extraKnockback;
    private final int slownessTicks;
    private final WeaponAbility ability;
    private final String specialHint;
    private final String roleHint;

    public ArsenalMeleeItem(
            double totalDamage,
            double totalSpeed,
            double totalRange,
            float headshotBonus,
            boolean twoHanded,
            int maxDurability,
            boolean crowbarPry,
            double extraKnockback,
            int slownessTicks,
            String specialHint,
            String roleHint
    ) {
        this(totalDamage, totalSpeed, totalRange, headshotBonus, twoHanded, maxDurability,
                crowbarPry, extraKnockback, slownessTicks, WeaponAbility.NONE, specialHint, roleHint);
    }

    public ArsenalMeleeItem(
            double totalDamage,
            double totalSpeed,
            double totalRange,
            float headshotBonus,
            boolean twoHanded,
            int maxDurability,
            boolean crowbarPry,
            double extraKnockback,
            int slownessTicks,
            WeaponAbility ability,
            String specialHint,
            String roleHint
    ) {
        super(new Item.Properties()
                .stacksTo(1)
                .durability(maxDurability)
                .attributes(IArsenalMelee.buildMeleeAttributes(totalDamage, totalSpeed, totalRange)));
        this.headshotBonus = headshotBonus;
        this.twoHanded = twoHanded;
        this.attackRange = totalRange;
        this.crowbarPry = crowbarPry;
        this.extraKnockback = extraKnockback;
        this.slownessTicks = slownessTicks;
        this.ability = ability;
        this.specialHint = specialHint;
        this.roleHint = roleHint;
    }

    public WeaponAbility getAbility() {
        return ability;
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
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return !player.isCreative();
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (crowbarPry && isPryTarget(state)) {
            return 6.5F;
        }
        return super.getDestroySpeed(stack, state);
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        if (crowbarPry && isPryTarget(state)) {
            return true;
        }
        return super.isCorrectToolForDrops(stack, state);
    }

    private static boolean isPryTarget(BlockState state) {
        return state.is(BlockTags.DOORS)
                || state.is(Blocks.IRON_DOOR)
                || state.getBlock() instanceof DoorBlock
                || state.getBlock() instanceof ChestBlock
                || state.getBlock() instanceof BarrelBlock;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (extraKnockback > 0.0) {
            double dx = attacker.getX() - target.getX();
            double dz = attacker.getZ() - target.getZ();
            target.knockback(extraKnockback, dx, dz);
        }
        if (slownessTicks > 0) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, slownessTicks, 1));
        }
        if (ability == WeaponAbility.STUN_SHOCK) {
            // 高频电击：30 ticks 缓慢 IV (amplifier=3) 与虚弱 I (amplifier=0) + 清脆电流啪嗒声
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 3));
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 30, 0));
            if (target.level() instanceof ServerLevel serverLevel) {
                serverLevel.playSound(null, target.getX(), target.getY() + 1.0, target.getZ(),
                        SoundEvents.COPPER_BULB_TURN_ON, SoundSource.PLAYERS, 1.0F, 1.9F);
                serverLevel.playSound(null, target.getX(), target.getY() + 1.0, target.getZ(),
                        SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.35F, 2.0F);
                serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        target.getX(), target.getY() + 1.0, target.getZ(),
                        4, 0.25, 0.3, 0.25, 0.05);
            }
        }
        return true;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entity) {
        if (!level.isClientSide && state.getDestroySpeed(level, pos) != 0.0F) {
            stack.hurtAndBreak(crowbarPry && isPryTarget(state) ? 1 : 2, entity, EquipmentSlot.MAINHAND);
        }
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        appendArsenalTooltip(tooltip);
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
