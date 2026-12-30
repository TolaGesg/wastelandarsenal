package com.wastelandarsenal.item;

import com.wastelandarsenal.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;

import java.util.List;
import java.util.Locale;

/**
 * 军用便携汽油桶（8,000 mB / 16,000 mB）：
 * - 仅限盛装燃料类流体，防止在加油站或基地误抽水源
 * - 原生实现 NeoForge IFluidHandlerItem，兼容机械动力分液池与注液器
 * - 普通右键储罐抽油；右键柴油机或潜行右键储罐灌油
 */
public class JerrycanItem extends Item {

    private static final TagKey<Fluid> TAG_DIESEL = fluidTag("c", "diesel");
    private static final TagKey<Fluid> TAG_GASOLINE = fluidTag("c", "gasoline");
    private static final TagKey<Fluid> TAG_BIODIESEL = fluidTag("c", "biodiesel");
    private static final TagKey<Fluid> TAG_CRUDE_OIL = fluidTag("c", "crude_oil");
    private static final TagKey<Fluid> TAG_ETHANOL = fluidTag("c", "ethanol");

    private final int capacity;

    public JerrycanItem(int capacity, Properties properties) {
        super(properties.stacksTo(1));
        this.capacity = capacity;
    }

    private static TagKey<Fluid> fluidTag(String ns, String path) {
        return TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath(ns, path));
    }

    public int getCapacity() {
        return capacity;
    }

    /**
     * 严格校验是否为允许盛装的燃料流体（禁止装水、水泥、混凝土等非燃料流体）
     */
    public static boolean isAllowedFuel(FluidStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        if (stack.is(TAG_DIESEL)
                || stack.is(TAG_GASOLINE)
                || stack.is(TAG_BIODIESEL)
                || stack.is(TAG_CRUDE_OIL)
                || stack.is(TAG_ETHANOL)) {
            return true;
        }
        ResourceLocation id = BuiltInRegistries.FLUID.getKey(stack.getFluid());
        if ("createdieselgenerators".equals(id.getNamespace())) {
            String p = id.getPath().toLowerCase(Locale.ROOT);
            return !p.contains("concrete") && !p.contains("cement") && !p.contains("water");
        }
        return false;
    }

    public static FluidStack getFluid(ItemStack stack) {
        SimpleFluidContent content = stack.getOrDefault(ModDataComponents.JERRYCAN_FLUID.get(), SimpleFluidContent.EMPTY);
        return content.copy();
    }

    public IFluidHandlerItem createFluidHandler(ItemStack stack) {
        return new FluidHandlerItemStack(ModDataComponents.JERRYCAN_FLUID, stack, capacity) {
            @Override
            public boolean canFillFluidType(FluidStack fluid) {
                return JerrycanItem.isAllowedFuel(fluid);
            }
        };
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction face = context.getClickedFace();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();

        if (player == null) {
            return InteractionResult.PASS;
        }

        IFluidHandler blockHandler = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, face);
        if (blockHandler == null) {
            blockHandler = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, null);
        }
        if (blockHandler == null) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        IFluidHandlerItem itemHandler = stack.getCapability(Capabilities.FluidHandler.ITEM);
        if (itemHandler == null) {
            itemHandler = createFluidHandler(stack);
        }

        ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock());
        boolean isEngineTarget = blockId.getPath().toLowerCase(Locale.ROOT).contains("engine");
        boolean pourMode = isEngineTarget || player.isShiftKeyDown();

        if (pourMode) {
            FluidStack current = getFluid(stack);
            if (current.isEmpty()) {
                player.displayClientMessage(
                        Component.literal("油桶为空，无可灌注燃料").withStyle(ChatFormatting.YELLOW),
                        true);
                return InteractionResult.CONSUME;
            }
            FluidStack transferred = FluidUtil.tryFluidTransfer(blockHandler, itemHandler, capacity, true);
            if (!transferred.isEmpty()) {
                FluidStack after = getFluid(stack);
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.PLAYERS, 0.8f, 1.0f);
                player.displayClientMessage(
                        Component.literal("已灌注 ").withStyle(ChatFormatting.GRAY)
                                .append(transferred.getHoverName().copy().withStyle(ChatFormatting.GOLD))
                                .append(Component.literal(" " + formatNum(transferred.getAmount()) + " mB（剩余 "
                                        + formatNum(after.getAmount()) + " / " + formatNum(capacity) + " mB）")
                                        .withStyle(ChatFormatting.WHITE)),
                        true);
                return InteractionResult.CONSUME;
            }
            player.displayClientMessage(
                    Component.literal("目标容器已满或无法接收当前油种").withStyle(ChatFormatting.YELLOW),
                    true);
            return InteractionResult.CONSUME;
        } else {
            // 普通右键储罐/油桶：优先抽油进桶
            FluidStack transferred = FluidUtil.tryFluidTransfer(itemHandler, blockHandler, capacity, true);
            if (!transferred.isEmpty()) {
                FluidStack after = getFluid(stack);
                level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.PLAYERS, 0.8f, 1.0f);
                player.displayClientMessage(
                        Component.literal("已抽取 ").withStyle(ChatFormatting.GRAY)
                                .append(transferred.getHoverName().copy().withStyle(ChatFormatting.GOLD))
                                .append(Component.literal(" " + formatNum(transferred.getAmount()) + " mB（当前 "
                                        + formatNum(after.getAmount()) + " / " + formatNum(capacity) + " mB）")
                                        .withStyle(ChatFormatting.WHITE)),
                        true);
                return InteractionResult.CONSUME;
            }
            FluidStack current = getFluid(stack);
            if (current.getAmount() >= capacity) {
                player.displayClientMessage(
                        Component.literal("油桶已满（潜行右键储罐可向内灌油）").withStyle(ChatFormatting.YELLOW),
                        true);
            } else {
                player.displayClientMessage(
                        Component.literal("目标内无兼容燃料或油种不匹配").withStyle(ChatFormatting.YELLOW),
                        true);
            }
            return InteractionResult.CONSUME;
        }
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return !getFluid(stack).isEmpty();
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        FluidStack fluid = getFluid(stack);
        if (fluid.isEmpty()) {
            return 0;
        }
        float ratio = Mth.clamp((float) fluid.getAmount() / (float) capacity, 0.0f, 1.0f);
        return Math.round(13.0f * ratio);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        FluidStack fluid = getFluid(stack);
        if (fluid.isEmpty()) {
            return 0x808080;
        }
        if (fluid.is(TAG_GASOLINE)) return 0xE06832;
        if (fluid.is(TAG_BIODIESEL)) return 0x9EB84A;
        if (fluid.is(TAG_CRUDE_OIL)) return 0x5A4F46;
        if (fluid.is(TAG_ETHANOL)) return 0x9ED2DA;
        return 0xD49B38; // 柴油默认琥珀金
    }

    private static String formatNum(int n) {
        return String.format(Locale.US, "%,d", n);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        FluidStack fluid = getFluid(stack);
        if (fluid.isEmpty()) {
            tooltip.add(Component.literal("油料：").withStyle(ChatFormatting.GRAY)
                    .append(Component.literal("空（0 / " + formatNum(capacity) + " mB）").withStyle(ChatFormatting.DARK_GRAY)));
        } else {
            tooltip.add(Component.literal("油料：").withStyle(ChatFormatting.GRAY)
                    .append(fluid.getHoverName().copy().withStyle(ChatFormatting.GOLD))
                    .append(Component.literal("（" + formatNum(fluid.getAmount()) + " / " + formatNum(capacity) + " mB）")
                            .withStyle(ChatFormatting.WHITE)));
        }

        if (Screen.hasShiftDown()) {
            tooltip.add(Component.literal("右键储油桶/流体储罐：抽油入桶").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.literal("右键柴油引擎 / 潜行右键储罐：灌油输出").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.literal("仅限柴油、汽油、生物柴油、原油与乙醇，兼容分液池与注液器").withStyle(ChatFormatting.DARK_GRAY));
        } else {
            tooltip.add(Component.literal("按住 [").withStyle(ChatFormatting.DARK_GRAY)
                    .append(Component.literal("Shift").withStyle(ChatFormatting.GRAY))
                    .append(Component.literal("] 查看操作说明").withStyle(ChatFormatting.DARK_GRAY)));
        }
    }
}
