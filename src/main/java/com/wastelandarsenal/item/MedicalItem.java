package com.wastelandarsenal.item;

import com.wastelandarsenal.registry.ModMobEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 末日医疗品统一实现：
 * - 无菌止血绷带（sterile_bandage）
 * - 强效抑菌胶囊（antibiotic_capsules）
 * - 抗尸毒血清（antiviral_serum）
 * - 战地急救箱（field_medkit，支持潜行包扎 3 格内队友）
 */
public class MedicalItem extends Item {

    public static final String ANTIBIOTIC_USES_KEY = "wa_antibiotic_uses";
    private static final int MAX_ANTIBIOTIC_EXTENSIONS = 2;
    private static final int ANTIBIOTIC_EXTENSION_TICKS = 3600;

    public enum MedicalType {
        STERILE_BANDAGE(30, UseAnim.BOW, "按住右键缠绕 1.5 秒：止血并恢复少量生命"),
        ANTIBIOTIC_CAPSULES(24, UseAnim.EAT, "按住右键吞服 1.2 秒：清除中毒与饥饿，延缓尸毒发作 3 分钟（单次感染上限 2 次）"),
        ANTIVIRAL_SERUM(32, UseAnim.DRINK, "按住右键注射 1.6 秒：根治尸毒感染并恢复 4 点生命"),
        FIELD_MEDKIT(50, UseAnim.BOW, "按住右键包扎 2.5 秒（潜行可对 3 格内队友使用）：恢复 8 点生命并清除流血与虚弱");

        public final int useTicks;
        public final UseAnim useAnim;
        public final String desc;

        MedicalType(int useTicks, UseAnim useAnim, String desc) {
            this.useTicks = useTicks;
            this.useAnim = useAnim;
            this.desc = desc;
        }
    }

    private final MedicalType medicalType;

    public MedicalItem(MedicalType medicalType, Item.Properties properties) {
        super(properties);
        this.medicalType = medicalType;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return medicalType.useTicks;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return medicalType.useAnim;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (!(user instanceof Player player)) {
            return stack;
        }

        if (!level.isClientSide()) {
            switch (medicalType) {
                case STERILE_BANDAGE -> {
                    player.removeEffect(ModMobEffects.BLEEDING);
                    player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 0));
                    level.playSound(null, player.blockPosition(), SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 0.8F, 1.15F);
                    consumeOne(player, stack);
                }
                case ANTIBIOTIC_CAPSULES -> {
                    player.removeEffect(MobEffects.POISON);
                    player.removeEffect(MobEffects.HUNGER);
                    List<MobEffectInstance> infectedList = findInfectedEffects(player);
                    if (!infectedList.isEmpty()) {
                        int used = player.getPersistentData().getInt(ANTIBIOTIC_USES_KEY);
                        if (used < MAX_ANTIBIOTIC_EXTENSIONS) {
                            for (MobEffectInstance inst : infectedList) {
                                int newDuration = inst.getDuration() + ANTIBIOTIC_EXTENSION_TICKS;
                                player.addEffect(new MobEffectInstance(
                                        inst.getEffect(),
                                        newDuration,
                                        inst.getAmplifier(),
                                        inst.isAmbient(),
                                        inst.isVisible(),
                                        inst.showIcon()
                                ));
                            }
                            int nextUsed = used + 1;
                            player.getPersistentData().putInt(ANTIBIOTIC_USES_KEY, nextUsed);
                            player.displayClientMessage(
                                    Component.literal("已延缓尸毒发作 3 分钟（本轮感染已抑菌 " + nextUsed + "/" + MAX_ANTIBIOTIC_EXTENSIONS + "）")
                                            .withStyle(ChatFormatting.GRAY),
                                    true
                            );
                        } else {
                            player.displayClientMessage(
                                    Component.literal("本轮感染抑菌已达上限，需使用抗尸毒血清根治")
                                            .withStyle(ChatFormatting.YELLOW),
                                    true
                            );
                        }
                    }
                    level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.7F, 1.1F);
                    consumeOne(player, stack);
                }
                case ANTIVIRAL_SERUM -> {
                    for (MobEffectInstance inst : findInfectedEffects(player)) {
                        player.removeEffect(inst.getEffect());
                    }
                    player.getPersistentData().remove(ANTIBIOTIC_USES_KEY);
                    player.heal(4.0F);
                    level.playSound(null, player.blockPosition(), SoundEvents.BREWING_STAND_BREW, SoundSource.PLAYERS, 0.75F, 1.3F);
                    player.displayClientMessage(
                            Component.literal("血清注射完毕，体内尸毒已清除").withStyle(ChatFormatting.GREEN),
                            true
                    );
                    consumeOne(player, stack);
                }
                case FIELD_MEDKIT -> {
                    Player target = player;
                    if (player.isShiftKeyDown()) {
                        Player ally = findLookedAtPlayer(player, 3.0);
                        if (ally != null) {
                            target = ally;
                        }
                    }
                    target.heal(8.0F);
                    target.removeEffect(ModMobEffects.BLEEDING);
                    target.removeEffect(MobEffects.WEAKNESS);
                    level.playSound(null, target.blockPosition(), SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 0.9F, 1.0F);
                    if (target != player) {
                        player.displayClientMessage(
                                Component.literal("已为 " + target.getName().getString() + " 完成战地急救")
                                        .withStyle(ChatFormatting.GREEN),
                                true
                        );
                        target.displayClientMessage(
                                Component.literal(player.getName().getString() + " 为你进行了战地急救")
                                        .withStyle(ChatFormatting.GREEN),
                                true
                        );
                    }
                    if (!player.getAbilities().instabuild) {
                        EquipmentSlot slot = player.getOffhandItem() == stack ? EquipmentSlot.OFFHAND : EquipmentSlot.MAINHAND;
                        stack.hurtAndBreak(1, player, slot);
                    }
                }
            }
        }

        return stack;
    }

    private static void consumeOne(Player player, ItemStack stack) {
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
    }

    /**
     * 零硬耦合检索玩家身上来自 The Hordes（或含 infected 路径）的感染状态效果。
     */
    public static List<MobEffectInstance> findInfectedEffects(Player player) {
        List<MobEffectInstance> result = new ArrayList<>();
        for (MobEffectInstance inst : player.getActiveEffects()) {
            if (isInfectedEffect(inst.getEffect())) {
                result.add(inst);
            }
        }
        return result;
    }

    public static boolean isInfectedEffect(Holder<MobEffect> effectHolder) {
        ResourceLocation id = BuiltInRegistries.MOB_EFFECT.getKey(effectHolder.value());
        if (id == null) {
            return false;
        }
        return (id.getNamespace().equals("hordes") && id.getPath().equals("infected"))
                || id.getPath().contains("infected");
    }

    /**
     * 查找玩家视线方向 maxDist 格内准星指向的其他存活玩家。
     */
    private static Player findLookedAtPlayer(Player user, double maxDist) {
        Vec3 eye = user.getEyePosition();
        Vec3 look = user.getLookAngle();
        Vec3 end = eye.add(look.scale(maxDist));
        AABB searchBox = user.getBoundingBox().expandTowards(look.scale(maxDist)).inflate(1.0);
        Player best = null;
        double bestDistSq = maxDist * maxDist + 1.0;
        for (Player candidate : user.level().getEntitiesOfClass(Player.class, searchBox,
                p -> p != user && p.isAlive() && !p.isSpectator())) {
            AABB box = candidate.getBoundingBox().inflate(0.35);
            Optional<Vec3> hit = box.clip(eye, end);
            if (hit.isPresent()) {
                double dSq = eye.distanceToSqr(hit.get());
                if (dSq < bestDistSq) {
                    bestDistSq = dSq;
                    best = candidate;
                }
            }
        }
        return best;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal(medicalType.desc).withStyle(ChatFormatting.GRAY));
        if (medicalType == MedicalType.FIELD_MEDKIT) {
            int left = stack.getMaxDamage() - stack.getDamageValue();
            tooltip.add(Component.literal("剩余使用次数: ")
                    .withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(left + " / " + stack.getMaxDamage())
                            .withStyle(ChatFormatting.WHITE)));
        }
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
