package com.wastelandarsenal;

import com.wastelandarsenal.item.JerrycanItem;
import com.wastelandarsenal.registry.ModArmorMaterials;
import com.wastelandarsenal.registry.ModCreativeTabs;
import com.wastelandarsenal.registry.ModDataComponents;
import com.wastelandarsenal.registry.ModItems;
import com.wastelandarsenal.registry.ModMobEffects;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * 废土军械（Wasteland Arsenal）主入口类。
 * 负责注册近战武器、职业护甲、创伤流血状态效果、医疗品与专属创造模式物品栏。
 */
@Mod(WastelandArsenal.MODID)
public class WastelandArsenal {
    public static final String MODID = "wastelandarsenal";

    public WastelandArsenal(IEventBus modEventBus) {
        ModMobEffects.MOB_EFFECTS.register(modEventBus);
        ModArmorMaterials.ARMOR_MATERIALS.register(modEventBus);
        ModDataComponents.DATA_COMPONENTS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        modEventBus.addListener(this::registerCapabilities);
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(
                Capabilities.FluidHandler.ITEM,
                (stack, ctx) -> ((JerrycanItem) stack.getItem()).createFluidHandler(stack),
                ModItems.JERRYCAN.get(),
                ModItems.HEAVY_JERRYCAN.get()
        );
    }
}
