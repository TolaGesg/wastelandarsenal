package com.wastelandarsenal.client;

import com.wastelandarsenal.WastelandArsenal;
import com.wastelandarsenal.item.ArsenalArmorItem;
import com.wastelandarsenal.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * 客户端双层贴身服装护甲模型层与 IClientItemExtensions 注册器（NeoForge 1.21.1）。
 */
@EventBusSubscriber(modid = WastelandArsenal.MODID, value = Dist.CLIENT)
public class ArsenalClientEvents {

    private static final Map<ModelLayerLocation, SlimOutfitArmorModel> MODEL_CACHE = new HashMap<>();

    @SubscribeEvent
    public static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SlimOutfitArmorModel.SLIM_MAIN_LAYER, SlimOutfitArmorModel::createSlimMainLayer);
        event.registerLayerDefinition(SlimOutfitArmorModel.SLIM_BOOTS_LAYER, SlimOutfitArmorModel::createSlimBootsLayer);
        event.registerLayerDefinition(SlimOutfitArmorModel.HEAVY_MAIN_LAYER, SlimOutfitArmorModel::createHeavyMainLayer);
        event.registerLayerDefinition(SlimOutfitArmorModel.HEAVY_BOOTS_LAYER, SlimOutfitArmorModel::createHeavyBootsLayer);
    }

    @SubscribeEvent
    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        IClientItemExtensions armorExtension = new IClientItemExtensions() {
            @Override
            public HumanoidModel<?> getHumanoidArmorModel(
                    LivingEntity livingEntity,
                    ItemStack itemStack,
                    EquipmentSlot equipmentSlot,
                    HumanoidModel<?> original
            ) {
                if (!(itemStack.getItem() instanceof ArsenalArmorItem armorItem)) {
                    return original;
                }
                boolean isHeavy = armorItem.getSetType() == ArsenalArmorItem.SetType.JUGGERNAUT_PLATE;
                boolean isBoots = equipmentSlot == EquipmentSlot.FEET;
                ModelLayerLocation layer = isHeavy
                        ? (isBoots ? SlimOutfitArmorModel.HEAVY_BOOTS_LAYER : SlimOutfitArmorModel.HEAVY_MAIN_LAYER)
                        : (isBoots ? SlimOutfitArmorModel.SLIM_BOOTS_LAYER : SlimOutfitArmorModel.SLIM_MAIN_LAYER);

                SlimOutfitArmorModel model = getOrBakeModel(layer);
                model.configureSlotVisibility(equipmentSlot);
                return model;
            }
        };

        Item[] allArmorItems = {
                // 拾荒者厚帆布套
                ModItems.SCAVENGER_HELMET.get(), ModItems.SCAVENGER_CHESTPLATE.get(),
                ModItems.SCAVENGER_LEGGINGS.get(), ModItems.SCAVENGER_BOOTS.get(),
                // 消防员阻燃防护套
                ModItems.FIREFIGHTER_HELMET.get(), ModItems.FIREFIGHTER_CHESTPLATE.get(),
                ModItems.FIREFIGHTER_LEGGINGS.get(), ModItems.FIREFIGHTER_BOOTS.get(),
                // 安山铆钉工装套
                ModItems.ANDESITE_WORK_HELMET.get(), ModItems.ANDESITE_WORK_CHESTPLATE.get(),
                ModItems.ANDESITE_WORK_LEGGINGS.get(), ModItems.ANDESITE_WORK_BOOTS.get(),
                // 铜制防化密封服
                ModItems.HAZMAT_HELMET.get(), ModItems.HAZMAT_CHESTPLATE.get(),
                ModItems.HAZMAT_LEGGINGS.get(), ModItems.HAZMAT_BOOTS.get(),
                // 黄铜机械技师甲
                ModItems.BRASS_MECHANIST_HELMET.get(), ModItems.BRASS_MECHANIST_CHESTPLATE.get(),
                ModItems.BRASS_MECHANIST_LEGGINGS.get(), ModItems.BRASS_MECHANIST_BOOTS.get(),
                // 特警防暴战术甲
                ModItems.RIOT_HELMET.get(), ModItems.RIOT_CHESTPLATE.get(),
                ModItems.RIOT_LEGGINGS.get(), ModItems.RIOT_BOOTS.get(),
                // 重装净气防卫甲
                ModItems.JUGGERNAUT_HELMET.get(), ModItems.JUGGERNAUT_CHESTPLATE.get(),
                ModItems.JUGGERNAUT_LEGGINGS.get(), ModItems.JUGGERNAUT_BOOTS.get()
        };

        event.registerItem(armorExtension, allArmorItems);
    }

    private static SlimOutfitArmorModel getOrBakeModel(ModelLayerLocation layer) {
        return MODEL_CACHE.computeIfAbsent(layer, loc ->
                new SlimOutfitArmorModel(Minecraft.getInstance().getEntityModels().bakeLayer(loc)));
    }
}
