package com.wastelandarsenal.mixin;

import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 针对《TACZ Turrets》（4.6.0）的质心火控修复补丁。
 * <p>
 * 原版 TaczShootAttack.start 强制将炮台视角与 Brain LOOK_TARGET 锁死在目标眼部位置（约 0.90 身高），
 * 导致射击僵尸等标准人形目标时子弹频繁擦过头顶。本 Mixin 改为优先瞄准目标胸腔质心（0.60 身高），
 * 仅当躯干被方块掩体遮挡时回退至头颈实心区（min(eyeHeight, 0.78 * height)），
 * 并使用 BlockPosTracker 替代 EntityTracker 以防止 LookControl 每刻拉回眼部高度。
 */
@Pseudo
@Mixin(targets = "com.entropy.tacz_turrets.turret.ai.TaczShootAttack", remap = false)
public class TaczShootAttackMixin {

    @Shadow(remap = false)
    private LivingEntity target;

    @Redirect(
        method = "start(Lcom/entropy/tacz_turrets/turret/TurretEntity;)V",
        at = @At(
            value = "INVOKE",
            target = "Lcom/entropy/tacz_turrets/turret/TurretEntity;lookAt(Lnet/minecraft/commands/arguments/EntityAnchorArgument$Anchor;Lnet/minecraft/world/phys/Vec3;)V"
        ),
        require = 0
    )
    private void wastelandarsenal$redirectLookAt(@Coerce LivingEntity turret, EntityAnchorArgument.Anchor anchor, Vec3 originalPos) {
        Vec3 aimPos = this.target != null
            ? wastelandarsenal$computeAimPos(turret, this.target)
            : originalPos;
        turret.lookAt(anchor, aimPos);
    }

    @Redirect(
        method = "start(Lcom/entropy/tacz_turrets/turret/TurretEntity;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/ai/behavior/BehaviorUtils;lookAtEntity(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/LivingEntity;)V"
        ),
        require = 0
    )
    private void wastelandarsenal$redirectLookAtEntity(LivingEntity looker, LivingEntity targetEntity) {
        Vec3 aimPos = wastelandarsenal$computeAimPos(looker, targetEntity);
        looker.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new BlockPosTracker(aimPos));
    }

    /**
     * 计算目标的稳态瞄准点：优先胸腔质心 (0.60)，若被方块碰撞箱遮挡则回退至头颈实心区 (<= 0.78)。
     */
    @Unique
    private static Vec3 wastelandarsenal$computeAimPos(LivingEntity turret, LivingEntity targetEntity) {
        double height = targetEntity.getBbHeight();
        Vec3 basePos = targetEntity.position();
        Vec3 chestPos = basePos.add(0.0, height * 0.60, 0.0);

        Vec3 turretEye = turret.getEyePosition();
        BlockHitResult hit = turret.level().clip(new ClipContext(
            turretEye,
            chestPos,
            ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE,
            turret
        ));

        if (hit.getType() == HitResult.Type.MISS) {
            return chestPos;
        }

        double fallbackHeight = Math.min(targetEntity.getEyeHeight(), height * 0.78);
        return basePos.add(0.0, fallbackHeight, 0.0);
    }
}
