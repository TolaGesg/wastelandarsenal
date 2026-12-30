package com.wastelandarsenal.event;

import com.wastelandarsenal.WastelandArsenal;
import com.wastelandarsenal.item.ArsenalArmorItem;
import com.wastelandarsenal.item.ArsenalArmorItem.SetType;
import com.wastelandarsenal.item.ArsenalAxeItem;
import com.wastelandarsenal.item.ArsenalMeleeItem;
import com.wastelandarsenal.item.ArsenalMeleeItem.WeaponAbility;
import com.wastelandarsenal.item.IArsenalMelee;
import com.wastelandarsenal.item.MedicalItem;
import com.wastelandarsenal.registry.ModMobEffects;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 废土军械核心战斗、职业护甲被动与跨模组联动事件处理器：
 * 1. 近战武器专属机制（精准爆头、破盾重锤、横扫锯刃、穿甲链锯、液压冲击波、破门战斧暴击）
 * 2. 7 套职业护甲防咬阻断（联动 The Hordes 尸毒感染）与专属工业被动
 * 3. 防毒面具滤芯损耗减免（零硬耦合通过 DataComponentType 联动 Miasma Front & Curios）
 */
@EventBusSubscriber(modid = WastelandArsenal.MODID)
public class ArsenalCombatEvents {

    private static final ResourceLocation SCAVENGER_SPEED_ID =
            ResourceLocation.fromNamespaceAndPath(WastelandArsenal.MODID, "scavenger_set_speed");
    private static final ResourceLocation JUGGERNAUT_SPEED_ID =
            ResourceLocation.fromNamespaceAndPath(WastelandArsenal.MODID, "juggernaut_set_speed");
    private static final ResourceLocation ANDESITE_REACH_ID =
            ResourceLocation.fromNamespaceAndPath(WastelandArsenal.MODID, "andesite_set_reach");
    private static final ResourceLocation BRASS_REACH_ID =
            ResourceLocation.fromNamespaceAndPath(WastelandArsenal.MODID, "brass_set_reach");
    private static final ResourceLocation RIOT_ATK_SPEED_ID =
            ResourceLocation.fromNamespaceAndPath(WastelandArsenal.MODID, "riot_set_attack_speed");

    private static final ResourceLocation MIASMA_FILTER_CHARGE_ID =
            ResourceLocation.fromNamespaceAndPath("miasmafront", "filter_charge");
    private static final ResourceLocation MIASMA_MAX_CHARGE_ID =
            ResourceLocation.fromNamespaceAndPath("miasmafront", "max_charge");

    private static final String LAST_ATTACK_CHARGE_KEY = "wa_last_attack_charge";
    private static final String LAST_MASK_CHARGE_KEY = "wa_last_mask_charge";

    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private static final ThreadLocal<Boolean> AOE_GUARD = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private static boolean curiosLookupDone = false;
    private static Method curiosGetInventoryMethod = null;

    /**
     * 在攻击冷却清零前捕获玩家当前的攻击蓄力比例（供液压冲击重锤满蓄力判定使用）。
     */
    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide()) {
            player.getPersistentData().putFloat(LAST_ATTACK_CHARGE_KEY, player.getAttackStrengthScale(0.5F));
        }
    }

    /**
     * 合金战术破门战斧暴击增伤 +20%。
     */
    @SubscribeEvent
    public static void onCriticalHit(CriticalHitEvent event) {
        if (!event.isCriticalHit()) {
            return;
        }
        ItemStack mainHand = event.getEntity().getMainHandItem();
        if (mainHand.getItem() instanceof ArsenalAxeItem axe && axe.getExtraCritMultiplier() > 0.0F) {
            event.setDamageMultiplier(event.getDamageMultiplier() * (1.0F + axe.getExtraCritMultiplier()));
        }
    }

    /**
     * 伤害入账前结算：护甲减伤/免疫 + 武器破盾/穿甲/爆头/横扫/液压冲击波。
     */
    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        DamageSource source = event.getSource();
        float amount = event.getAmount();

        // ==================== 防御侧：护甲 4 件套伤害免疫与减免 ====================
        if (target instanceof Player victim) {
            // 消防员 4 件套：免疫火焰与岩浆块灼烧伤害
            if (source.is(DamageTypeTags.IS_FIRE) && ArsenalArmorItem.hasFullSet(victim, SetType.FIREFIGHTER)) {
                victim.clearFire();
                event.setCanceled(true);
                return;
            }
            // 安山工装 4 件套：爆炸伤害减免 25%
            if (source.is(DamageTypeTags.IS_EXPLOSION) && ArsenalArmorItem.hasFullSet(victim, SetType.ANDESITE_WORK)) {
                amount *= 0.75F;
            }
            // 重装防卫 4 件套：爆炸伤害减免 40%
            if (source.is(DamageTypeTags.IS_EXPLOSION) && ArsenalArmorItem.hasFullSet(victim, SetType.JUGGERNAUT_PLATE)) {
                amount *= 0.60F;
            }
            // 黄铜技师 4 件套：摔落伤害减免 40%
            if (source.is(DamageTypeTags.IS_FALL) && ArsenalArmorItem.hasFullSet(victim, SetType.BRASS_MECHANIST)) {
                amount *= 0.60F;
            }
        }

        // ==================== 攻击侧：玩家近战武器专属机制 ====================
        if (!AOE_GUARD.get() && source.getDirectEntity() instanceof Player attacker && source.getEntity() == attacker) {
            ItemStack mainHand = attacker.getMainHandItem();

            // 消防员 4 件套：斧类近战武器伤害 +15%
            if ((mainHand.getItem() instanceof AxeItem || mainHand.is(ItemTags.AXES))
                    && ArsenalArmorItem.hasFullSet(attacker, SetType.FIREFIGHTER)) {
                amount *= 1.15F;
            }

            if (mainHand.getItem() instanceof IArsenalMelee melee) {
                // 双手武器副手占用惩罚
                if (melee.isTwoHanded() && !attacker.getOffhandItem().isEmpty()) {
                    amount *= 0.5F;
                }

                // 精准近战爆头射线判定
                float hsBonus = melee.getHeadshotBonus();
                if (hsBonus > 0.0F && isMeleeHeadshot(attacker, target, melee.getAttackRange())) {
                    amount *= (1.0F + hsBonus);
                    if (target.level() instanceof ServerLevel serverLevel) {
                        serverLevel.playSound(null, target.getX(), target.getEyeY(), target.getZ(),
                                SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 0.9F, 0.85F);
                        serverLevel.sendParticles(ParticleTypes.CRIT,
                                target.getX(), target.getEyeY(), target.getZ(),
                                5, 0.22, 0.16, 0.22, 0.08);
                    }
                }
            }

            if (mainHand.getItem() instanceof ArsenalMeleeItem meleeItem) {
                WeaponAbility ability = meleeItem.getAbility();

                // 重型工字钢破障锤：破盾重击 + 对举盾/重甲防暴单位额外造成 50% 钝击伤害
                if (ability == WeaponAbility.SHIELD_CRUSHER) {
                    boolean armoredOrBlocking = target.isBlocking() || target.getArmorValue() >= 6;
                    if (target.isBlocking() && target instanceof Player shieldedPlayer) {
                        shieldedPlayer.disableShield();
                    }
                    if (armoredOrBlocking) {
                        amount *= 1.50F;
                        if (target.level() instanceof ServerLevel serverLevel) {
                            serverLevel.playSound(null, target.blockPosition(),
                                    SoundEvents.SHIELD_BREAK, SoundSource.PLAYERS, 0.9F, 0.75F);
                        }
                    }
                }

                // 柴油动力链锯剑：无视目标 30% 护甲值（通过精确补偿原版护甲减伤曲线实现）
                if (ability == WeaponAbility.ARMOR_PIERCE_SAW) {
                    float armor = target.getArmorValue();
                    if (armor > 0.0F) {
                        float fullReduction = Math.min(20.0F, armor) * 0.04F;
                        float piercedReduction = Math.min(20.0F, armor * 0.70F) * 0.04F;
                        if (fullReduction < 0.95F) {
                            float mult = (1.0F - piercedReduction) / (1.0F - fullReduction);
                            amount *= Mth.clamp(mult, 1.0F, 1.65F);
                        }
                    }
                }

                // 横扫切割清群（链式切割锯刃刀 / 柴油动力链锯剑）
                if ((ability == WeaponAbility.SWEEP_CLEAVE || ability == WeaponAbility.ARMOR_PIERCE_SAW)
                        && target.level() instanceof ServerLevel serverLevel) {
                    double radius = (ability == WeaponAbility.ARMOR_PIERCE_SAW) ? 2.2 : 1.8;
                    float ratio = (ability == WeaponAbility.ARMOR_PIERCE_SAW) ? 0.60F : 0.55F;
                    triggerSweepAttack(attacker, target, serverLevel, amount * ratio, radius);
                }

                // 液压冲击重锤：满蓄力释放 2.5 格锥形活塞冲击波（5.0 伤害 + 强力击飞，不破坏方块）
                if (ability == WeaponAbility.HYDRAULIC_SHOCK
                        && target.level() instanceof ServerLevel serverLevel) {
                    float charge = attacker.getPersistentData().getFloat(LAST_ATTACK_CHARGE_KEY);
                    if (charge >= 0.9F) {
                        triggerHydraulicShockwave(attacker, target, serverLevel);
                    }
                }
            }
        }

        event.setAmount(amount);
    }

    private static void triggerSweepAttack(Player attacker, LivingEntity primary, ServerLevel level,
                                           float sweepDamage, double radius) {
        AABB box = primary.getBoundingBox().inflate(radius, 0.5, radius);
        List<LivingEntity> nearby = level.getEntitiesOfClass(LivingEntity.class, box,
                e -> e != attacker && e != primary && e.isAlive() && !e.isAlliedTo(attacker));
        if (nearby.isEmpty()) {
            return;
        }
        AOE_GUARD.set(Boolean.TRUE);
        try {
            DamageSource dmg = attacker.damageSources().playerAttack(attacker);
            for (LivingEntity e : nearby) {
                e.hurt(dmg, sweepDamage);
                e.knockback(0.35, attacker.getX() - e.getX(), attacker.getZ() - e.getZ());
            }
        } finally {
            AOE_GUARD.set(Boolean.FALSE);
        }
        level.playSound(null, attacker.blockPosition(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.85F, 1.05F);
        level.sendParticles(ParticleTypes.SWEEP_ATTACK,
                primary.getX(), primary.getY(0.5), primary.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
    }

    private static void triggerHydraulicShockwave(Player attacker, LivingEntity primary, ServerLevel level) {
        Vec3 forward = attacker.getLookAngle().normalize();
        Vec3 origin = primary.position();
        AABB box = primary.getBoundingBox().inflate(2.5, 1.2, 2.5);
        List<LivingEntity> hits = level.getEntitiesOfClass(LivingEntity.class, box,
                e -> e != attacker && e.isAlive() && !e.isAlliedTo(attacker));

        AOE_GUARD.set(Boolean.TRUE);
        try {
            DamageSource dmg = attacker.damageSources().playerAttack(attacker);
            for (LivingEntity e : hits) {
                Vec3 rel = e.position().subtract(attacker.position());
                double dist = rel.length();
                if (dist > 4.8) {
                    continue;
                }
                // 锥形前方夹角判定（cos >= 0.35，约前方 140° 锥角；主目标必定受冲击）
                if (e == primary || rel.normalize().dot(forward) >= 0.35) {
                    if (e != primary) {
                        e.hurt(dmg, 5.0F);
                    }
                    e.knockback(1.15, attacker.getX() - e.getX(), attacker.getZ() - e.getZ());
                    e.setDeltaMovement(e.getDeltaMovement().add(0.0, 0.26, 0.0));
                    e.hurtMarked = true;
                }
            }
        } finally {
            AOE_GUARD.set(Boolean.FALSE);
        }
        level.playSound(null, primary.blockPosition(),
                SoundEvents.PISTON_EXTEND, SoundSource.PLAYERS, 1.0F, 0.65F);
        level.playSound(null, primary.blockPosition(),
                SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.45F, 1.25F);
        level.sendParticles(ParticleTypes.CLOUD,
                origin.x, origin.y + 0.8, origin.z, 6, 0.6, 0.25, 0.6, 0.08);
    }

    private static boolean isMeleeHeadshot(Player attacker, LivingEntity target, double weaponRange) {
        Vec3 eye = attacker.getEyePosition();
        Vec3 look = attacker.getLookAngle();
        double reach = Math.max(weaponRange, attacker.entityInteractionRange()) + 1.5;
        Vec3 end = eye.add(look.scale(reach));
        AABB box = target.getBoundingBox().inflate(0.2);
        Optional<Vec3> hit = box.clip(eye, end);
        if (hit.isEmpty()) {
            return false;
        }
        double headThresholdY = target.getY() + target.getBbHeight() * 0.72;
        return hit.get().y >= headThresholdY;
    }

    /**
     * 伤害生效后结算：亡灵/丧尸近战击中玩家时基础 25% 概率造成 12 秒创伤流血（随防咬抗性等比降低）。
     */
    @SubscribeEvent
    public static void onLivingDamagePost(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        if (event.getNewDamage() <= 0.0F) {
            return;
        }
        Entity direct = event.getSource().getDirectEntity();
        if (direct instanceof LivingEntity attacker && isUndeadMeleeThreat(attacker)) {
            int biteResist = ArsenalArmorItem.getTotalBiteResistancePercent(player);
            double chance = 0.25 * (1.0 - biteResist / 100.0);
            if (chance > 0.0 && player.getRandom().nextDouble() < chance) {
                player.addEffect(new MobEffectInstance(ModMobEffects.BLEEDING, 240, 0));
            }
        }
    }

    private static boolean isUndeadMeleeThreat(LivingEntity entity) {
        if (entity.getType().is(EntityTypeTags.UNDEAD)) {
            return true;
        }
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        if (id == null) {
            return false;
        }
        String path = id.getPath();
        return path.contains("zombie") || path.contains("husk") || path.contains("drowned") || path.contains("miasma_carrier");
    }

    /**
     * 状态效果拦截：
     * 1. 铜制防化密封服 4 件套免疫中毒、凋零与酸蚀减速
     * 2. 7 套护甲防咬阻断率（按单件累计，上限 90%）拦截 The Hordes 尸毒感染
     */
    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        MobEffectInstance effect = event.getEffectInstance();
        if (effect == null) {
            return;
        }

        // 1. 铜制防化密封服 4 件套：免疫中毒、凋零与酸蚀减速
        if (ArsenalArmorItem.hasFullSet(player, SetType.HAZMAT_SUIT)) {
            if (effect.getEffect().is(MobEffects.POISON)
                    || effect.getEffect().is(MobEffects.WITHER)
                    || effect.getEffect().is(MobEffects.MOVEMENT_SLOWDOWN)) {
                event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
                return;
            }
        }

        // 2. 防咬阻断率拦截尸毒感染（联动 The Hordes: thehordes:infected 及所有路径含 infected 的尸毒效果）
        if (MedicalItem.isInfectedEffect(effect.getEffect())) {
            int biteResist = ArsenalArmorItem.getTotalBiteResistancePercent(player);
            if (biteResist > 0 && player.getRandom().nextInt(100) < biteResist) {
                event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
                damageRandomArsenalArmor(player, 2);
                player.level().playSound(
                        null, player.blockPosition(),
                        SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.85F, 0.85F
                );
            }
        }
    }

    private static void damageRandomArsenalArmor(Player player, int damage) {
        List<EquipmentSlot> worn = new ArrayList<>(4);
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = player.getItemBySlot(slot);
            if (!stack.isEmpty() && stack.getItem() instanceof ArsenalArmorItem) {
                worn.add(slot);
            }
        }
        if (!worn.isEmpty()) {
            EquipmentSlot chosen = worn.get(player.getRandom().nextInt(worn.size()));
            player.getItemBySlot(chosen).hurtAndBreak(damage, player, chosen);
        }
    }

    /**
     * 黄铜机械技师甲 4 件套：挖掘速度 +12%。
     */
    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        if (ArsenalArmorItem.hasFullSet(player, SetType.BRASS_MECHANIST)) {
            event.setNewSpeed(event.getNewSpeed() * 1.12F);
        }
    }

    /**
     * 玩家每 tick 维护：
     * 1. 双手武器副手占用惩罚
     * 2. 7 套职业护甲动态属性（移速 / 建造距离 / 攻击速度）
     * 3. 零硬耦合联动 Miasma Front 防毒面具滤芯损耗减免（防化套 35% / 重装防卫套 50%）
     * 4. 感染清除后重置抑菌胶囊使用计数
     */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) {
            return;
        }

        // 1. 双手武器副手占用惩罚
        if (player.getMainHandItem().getItem() instanceof IArsenalMelee melee
                && melee.isTwoHanded()
                && !player.getOffhandItem().isEmpty()) {
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 12, 2, true, false, true));
        }

        // 2. 动态属性维护
        boolean hasScavenger = ArsenalArmorItem.hasFullSet(player, SetType.SCAVENGER);
        boolean hasAndesite = ArsenalArmorItem.hasFullSet(player, SetType.ANDESITE_WORK);
        boolean hasHazmat = ArsenalArmorItem.hasFullSet(player, SetType.HAZMAT_SUIT);
        boolean hasBrass = ArsenalArmorItem.hasFullSet(player, SetType.BRASS_MECHANIST);
        boolean hasRiot = ArsenalArmorItem.hasFullSet(player, SetType.RIOT_TACTICAL);
        boolean hasJuggernaut = ArsenalArmorItem.hasFullSet(player, SetType.JUGGERNAUT_PLATE);

        syncAttribute(player.getAttribute(Attributes.MOVEMENT_SPEED), SCAVENGER_SPEED_ID,
                hasScavenger, 0.08, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        syncAttribute(player.getAttribute(Attributes.MOVEMENT_SPEED), JUGGERNAUT_SPEED_ID,
                hasJuggernaut, -0.05, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        syncAttribute(player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE), ANDESITE_REACH_ID,
                hasAndesite, 0.5, AttributeModifier.Operation.ADD_VALUE);
        syncAttribute(player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE), BRASS_REACH_ID,
                hasBrass, 1.0, AttributeModifier.Operation.ADD_VALUE);
        syncAttribute(player.getAttribute(Attributes.ATTACK_SPEED), RIOT_ATK_SPEED_ID,
                hasRiot, 0.08, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);

        // 3. 联动 Miasma Front 防毒面具滤芯损耗减免（防化套 35% / 重装防卫套 50%）
        float filterSaveRatio = hasJuggernaut ? 0.50F : (hasHazmat ? 0.35F : 0.0F);
        if (filterSaveRatio > 0.0F) {
            applyMiasmaFilterConservation(player, filterSaveRatio);
        } else if (player.getPersistentData().contains(LAST_MASK_CHARGE_KEY)) {
            player.getPersistentData().remove(LAST_MASK_CHARGE_KEY);
        }

        // 4. 每秒检查一次：若尸毒感染已消失则自动重置抑菌胶囊使用计数
        if (player.tickCount % 20 == 0 && player.getPersistentData().getInt(MedicalItem.ANTIBIOTIC_USES_KEY) > 0) {
            if (MedicalItem.findInfectedEffects(player).isEmpty()) {
                player.getPersistentData().remove(MedicalItem.ANTIBIOTIC_USES_KEY);
            }
        }
    }

    private static void syncAttribute(AttributeInstance attr, ResourceLocation id,
                                      boolean active, double amount, AttributeModifier.Operation op) {
        if (attr == null) {
            return;
        }
        boolean has = attr.hasModifier(id);
        if (active && !has) {
            attr.addTransientModifier(new AttributeModifier(id, amount, op));
        } else if (!active && has) {
            attr.removeModifier(id);
        }
    }

    /**
     * 零硬耦合检测玩家 Curios 槽或头盔槽佩戴的 miasmafront 防毒面具，
     * 每当 filter_charge 发生损耗时，按比例补偿返还滤芯点数。
     */
    @SuppressWarnings("unchecked")
    private static void applyMiasmaFilterConservation(Player player, float saveRatio) {
        DataComponentType<?> rawCharge = BuiltInRegistries.DATA_COMPONENT_TYPE.get(MIASMA_FILTER_CHARGE_ID);
        DataComponentType<?> rawMax = BuiltInRegistries.DATA_COMPONENT_TYPE.get(MIASMA_MAX_CHARGE_ID);
        if (rawCharge == null || rawMax == null) {
            return;
        }
        DataComponentType<Float> chargeComp = (DataComponentType<Float>) rawCharge;
        DataComponentType<Integer> maxComp = (DataComponentType<Integer>) rawMax;

        ItemStack mask = findWornGasMask(player);
        if (mask.isEmpty()) {
            player.getPersistentData().remove(LAST_MASK_CHARGE_KEY);
            return;
        }
        Float curObj = mask.get(chargeComp);
        Integer maxObj = mask.get(maxComp);
        if (curObj == null || maxObj == null || maxObj <= 0) {
            return;
        }
        float cur = curObj;
        if (player.getPersistentData().contains(LAST_MASK_CHARGE_KEY)) {
            float last = player.getPersistentData().getFloat(LAST_MASK_CHARGE_KEY);
            float loss = last - cur;
            // 仅在正常消耗区间补偿（避免更换滤芯或卸下面具造成误判）
            if (loss > 0.0001F && loss < 200.0F && cur > 0.0F) {
                float restored = Math.min((float) maxObj, cur + loss * saveRatio);
                mask.set(chargeComp, restored);
                cur = restored;
            }
        }
        player.getPersistentData().putFloat(LAST_MASK_CHARGE_KEY, cur);
    }

    private static ItemStack findWornGasMask(Player player) {
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        if (isMiasmaGasMask(head)) {
            return head;
        }
        // 反射查询 Curios 槽位（无编译期硬依赖）
        try {
            if (!curiosLookupDone) {
                curiosLookupDone = true;
                Class<?> api = Class.forName("top.theillusivec4.curios.api.CuriosApi");
                curiosGetInventoryMethod = api.getMethod("getCuriosInventory", LivingEntity.class);
            }
            if (curiosGetInventoryMethod != null) {
                Object optObj = curiosGetInventoryMethod.invoke(null, player);
                if (optObj instanceof Optional<?> opt && opt.isPresent()) {
                    Object handler = opt.get();
                    Method getEquipped = handler.getClass().getMethod("getEquippedCurios");
                    Object inv = getEquipped.invoke(handler);
                    Method getSlots = inv.getClass().getMethod("getSlots");
                    Method getStack = inv.getClass().getMethod("getStackInSlot", int.class);
                    int slots = (int) getSlots.invoke(inv);
                    for (int i = 0; i < slots; i++) {
                        ItemStack s = (ItemStack) getStack.invoke(inv, i);
                        if (isMiasmaGasMask(s)) {
                            return s;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return ItemStack.EMPTY;
    }

    private static boolean isMiasmaGasMask(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id != null && "miasmafront".equals(id.getNamespace()) && id.getPath().startsWith("gas_mask");
    }
}
