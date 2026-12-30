package com.wastelandarsenal.mixin;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 针对《机械动力：哨戒动力臂》（Create: Sentry Mechanical Arm 0.4.0）的质心火控修复补丁。
 * <p>
 * 0.4.0 版本已通过 SentryGunSession.moveTo 将射击实体眼高与枪口坐标对齐，
 * 但 SentryTargeting.AIM_HEIGHTS 仍默认优先检测 0.90 身高（紧贴僵尸碰撞箱顶沿），
 * 导致容易擦顶打空。本 Mixin 将可见性检测顺序重构为：
 * 胸腔质心 (0.60) -> 下腹质心 (0.40) -> 头颈实心区 (0.78，掩体兜底) -> 脚踝兜底 (0.15)。
 */
@Pseudo
@Mixin(targets = "euphy.upo.sentrymechanicalarm.sentry.SentryTargeting", remap = false)
public class SentryTargetingMixin {

    /**
     * 战术索敌高度比例序列（按优先级从高到低依次检测视线可见性）。
     */
    @Unique
    private static final double[] WASTELANDARSENAL_AIM_HEIGHTS = new double[]{0.60, 0.40, 0.78, 0.15};

    @Redirect(
        method = "visiblePoint",
        at = @At(
            value = "FIELD",
            target = "Leuphy/upo/sentrymechanicalarm/sentry/SentryTargeting;AIM_HEIGHTS:[D",
            opcode = Opcodes.GETSTATIC
        ),
        require = 0
    )
    private static double[] wastelandarsenal$redirectAimHeights() {
        return WASTELANDARSENAL_AIM_HEIGHTS;
    }
}
