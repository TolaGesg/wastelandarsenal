package com.wastelandarsenal.registry;

import com.wastelandarsenal.WastelandArsenal;
import net.minecraft.Util;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.List;

/**
 * 7 套灾后职业护甲材质注册表（全部对接 64x64 双层贴身服装渲染）。
 */
public class ModArmorMaterials {
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, WastelandArsenal.MODID);

    // 1. 拾荒者厚帆布套：护甲总值 11，韧性 0
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SCAVENGER =
            register("scavenger", 2, 3, 4, 2, 12, SoundEvents.ARMOR_EQUIP_LEATHER,
                    () -> Ingredient.of(Items.LEATHER), 0.0F, 0.0F);

    // 2. 消防员阻燃防护套：护甲总值 14，韧性总值 4（单件 1.0），抗击退 +20%（单件 0.05）
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> FIREFIGHTER =
            register("firefighter", 2, 4, 5, 3, 10, SoundEvents.ARMOR_EQUIP_CHAIN,
                    () -> Ingredient.of(Items.IRON_INGOT, Items.LEATHER), 1.0F, 0.05F);

    // 3. 安山铆钉工装套：护甲总值 15，韧性总值 4（单件 1.0）
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> ANDESITE_WORK =
            register("andesite_work", 3, 4, 5, 3, 11, SoundEvents.ARMOR_EQUIP_IRON,
                    () -> Ingredient.of(Items.IRON_INGOT), 1.0F, 0.0F);

    // 4. 铜制防化密封服：护甲总值 14，韧性总值 4（单件 1.0）
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> HAZMAT_SUIT =
            register("hazmat_suit", 2, 4, 5, 3, 12, SoundEvents.ARMOR_EQUIP_LEATHER,
                    () -> Ingredient.of(Items.COPPER_INGOT, Items.LEATHER), 1.0F, 0.0F);

    // 5. 黄铜机械技师甲：护甲总值 17，韧性总值 6（单件 1.5）
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> BRASS_MECHANIST =
            register("brass_mechanist", 3, 5, 6, 3, 14, SoundEvents.ARMOR_EQUIP_GOLD,
                    () -> Ingredient.of(Items.GOLD_INGOT, Items.IRON_INGOT), 1.5F, 0.05F);

    // 6. 特警防暴战术甲：护甲总值 20，韧性总值 8（单件 2.0），抗击退 +30%（单件 0.075）
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> RIOT_TACTICAL =
            register("riot_tactical", 3, 6, 7, 4, 12, SoundEvents.ARMOR_EQUIP_DIAMOND,
                    () -> Ingredient.of(Items.IRON_INGOT), 2.0F, 0.075F);

    // 7. 重装净气防卫甲：护甲总值 23，韧性总值 12（单件 3.0），抗击退 +80%（单件 0.20）
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> JUGGERNAUT_PLATE =
            register("juggernaut_plate", 4, 6, 8, 5, 15, SoundEvents.ARMOR_EQUIP_NETHERITE,
                    () -> Ingredient.of(Items.NETHERITE_INGOT, Items.IRON_INGOT), 3.0F, 0.20F);

    private static DeferredHolder<ArmorMaterial, ArmorMaterial> register(
            String name,
            int boots, int leggings, int chestplate, int helmet,
            int enchantability,
            net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent> equipSound,
            java.util.function.Supplier<Ingredient> repairIngredient,
            float toughness,
            float knockbackResistance
    ) {
        return ARMOR_MATERIALS.register(name, () -> new ArmorMaterial(
                Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                    map.put(ArmorItem.Type.BOOTS, boots);
                    map.put(ArmorItem.Type.LEGGINGS, leggings);
                    map.put(ArmorItem.Type.CHESTPLATE, chestplate);
                    map.put(ArmorItem.Type.HELMET, helmet);
                    map.put(ArmorItem.Type.BODY, chestplate);
                }),
                enchantability,
                equipSound,
                repairIngredient,
                List.of(new ArmorMaterial.Layer(
                        ResourceLocation.fromNamespaceAndPath(WastelandArsenal.MODID, name)
                )),
                toughness,
                knockbackResistance
        ));
    }
}
