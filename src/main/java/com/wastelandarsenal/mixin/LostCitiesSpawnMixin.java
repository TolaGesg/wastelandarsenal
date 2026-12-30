package com.wastelandarsenal.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.neoforged.neoforge.event.level.LevelEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 Lost Cities 在全局 defaultconfigs 启用城市配置时，
 * 拦截超平坦世界（FlatLevelSource）出生点并在 Y=62~124 扫描空气导致崩服的问题。
 */
@Pseudo
@Mixin(targets = "mcjty.lostcities.setup.ForgeEventHandlers", remap = false)
public abstract class LostCitiesSpawnMixin {

    @Inject(method = "onCreateSpawnPoint", at = @At("HEAD"), cancellable = true, require = 0)
    private void wastelandarsenal$skipFlatWorldSpawn(LevelEvent.CreateSpawnPosition event, CallbackInfo ci) {
        if (event.getLevel() instanceof ServerLevel serverLevel
                && serverLevel.getChunkSource().getGenerator() instanceof FlatLevelSource) {
            ci.cancel();
        }
    }
}
