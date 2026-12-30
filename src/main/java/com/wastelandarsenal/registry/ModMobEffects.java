package com.wastelandarsenal.registry;

import com.wastelandarsenal.WastelandArsenal;
import com.wastelandarsenal.effect.BleedingMobEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 模组自定义状态效果注册表。
 */
public class ModMobEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, WastelandArsenal.MODID);

    public static final DeferredHolder<MobEffect, MobEffect> BLEEDING =
            MOB_EFFECTS.register("bleeding", BleedingMobEffect::new);
}
