package com.wastelandarsenal.mixin;

import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;

/**
 * 针对 TaCZ Tweaks（3.0.0-alpha.12）在 Sable 兼容路径下的实体漏检 Bug 修复补丁。
 * <p>
 * TaCZ Tweaks 的 EntityKineticBulletMixin 在 BlockRayTrace.rayTraceBlocks 后取消了原版实体检测，
 * 改由 BulletRayTracer.handle 统一处理沿途实体命中；但在启用 sableCompat 时，
 * BulletRayTracer.rayTraceBlocksSable 仅在命中方块时调用 handle，当射线全程未撞击方块（MISS）时
 * 直接 return hit 而漏掉了 handle(context, hit, null)，导致空旷地带子弹穿过实体却零伤害。
 * 本补丁在 rayTraceBlocksSable 返回 MISS 前补调一次 handle，彻底修复该穿透无伤问题。
 */
@Pseudo
@Mixin(targets = "me.muksc.tacztweaks.feature.raytracer.BulletRayTracer", remap = false)
public abstract class BulletRayTracerMixin {

    @Unique
    private static volatile Field wastelandarsenal$contextField;

    @Shadow(remap = false)
    private BlockHitResult handle(ClipContext context, BlockHitResult original, BlockState blockState) {
        throw new AssertionError();
    }

    @Inject(
        method = "rayTraceBlocksSable",
        at = @At("RETURN"),
        cancellable = true,
        require = 0
    )
    private void wastelandarsenal$handleMissInSableRayTrace(
        @Coerce Object args,
        @Coerce Object operation,
        CallbackInfoReturnable<BlockHitResult> cir
    ) {
        BlockHitResult hit = cir.getReturnValue();
        if (hit == null || hit.getType() != HitResult.Type.MISS || args == null) {
            return;
        }
        ClipContext context = wastelandarsenal$extractContext(args);
        if (context == null) {
            return;
        }
        BlockHitResult handled = this.handle(context, hit, null);
        if (handled != null) {
            cir.setReturnValue(handled);
        }
    }

    /**
     * 通过缓存反射从 RayTraceBlocksArgs 中提取 ClipContext，避免对 TaCZ Tweaks 产生硬编译依赖。
     */
    @Unique
    private static ClipContext wastelandarsenal$extractContext(Object args) {
        try {
            Field field = wastelandarsenal$contextField;
            if (field == null) {
                field = args.getClass().getDeclaredField("context");
                field.setAccessible(true);
                wastelandarsenal$contextField = field;
            }
            Object value = field.get(args);
            return value instanceof ClipContext ctx ? ctx : null;
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }
}
