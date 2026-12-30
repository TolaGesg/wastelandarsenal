package com.wastelandarsenal.registry;

import com.wastelandarsenal.WastelandArsenal;
import com.wastelandarsenal.item.ArsenalArmorItem;
import com.wastelandarsenal.item.ArsenalAxeItem;
import com.wastelandarsenal.item.ArsenalMeleeItem;
import com.wastelandarsenal.item.ArsenalMeleeItem.WeaponAbility;
import com.wastelandarsenal.item.JerrycanItem;
import com.wastelandarsenal.item.MedicalItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 废土军械物品注册表：13 把近战武器 + 7 套（28 件）职业护甲 + 4 种末日医疗品。
 */
public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(WastelandArsenal.MODID);

    // ==================== 常规拾荒与破拆近战武器 ====================

    public static final DeferredItem<Item> SHARPENED_SCREWDRIVER = ITEMS.register("sharpened_screwdriver",
            () -> new ArsenalMeleeItem(
                    5.0, 2.4, 2.5, 0.75F, false, 220,
                    false, 0.0, 0,
                    "极速刺击 · 近身弱点处决",
                    "适用定位: 拾荒防身与狭窄室内刺杀"
            ));

    public static final DeferredItem<Item> STEEL_CROWBAR = ITEMS.register("steel_crowbar",
            () -> new ArsenalMeleeItem(
                    7.0, 1.6, 3.1, 0.35F, false, 420,
                    true, 0.0, 0,
                    "破拆工具 · 对木门、铁门与木箱挖掘提速",
                    "适用定位: 废墟破门搜刮与均衡近战"
            ));

    public static final DeferredItem<Item> FIRE_AXE = ITEMS.register("fire_axe",
            () -> new ArsenalAxeItem(
                    11.0, 1.3, 3.7, 0.50F, true, 480,
                    "重型破拆 · 具备斧类破盾与高效劈木性能",
                    "联动职业: 消防员阻燃防护套 4 件套提供 +15% 斧类伤害"
            ));

    public static final DeferredItem<Item> PIPE_SPEAR = ITEMS.register("pipe_spear",
            () -> new ArsenalMeleeItem(
                    7.5, 1.4, 4.3, 0.40F, true, 320,
                    false, 0.0, 0,
                    "长杆突刺 · 4.3 格安全距离压制尸群",
                    "适用定位: 依托防线与障碍物中距离点杀"
            ));

    public static final DeferredItem<Item> HEAVY_PIPE_WRENCH = ITEMS.register("heavy_pipe_wrench",
            () -> new ArsenalMeleeItem(
                    10.0, 1.0, 3.0, 0.50F, false, 520,
                    false, 0.6, 40,
                    "震荡钝击 · 额外击退并施加 2 秒迟缓",
                    "适用定位: 单手硬控与重甲破阵"
            ));

    // ==================== 工业改装战术近战武器 ====================

    public static final DeferredItem<Item> STUN_BATON = ITEMS.register("stun_baton",
            () -> new ArsenalMeleeItem(
                    6.5, 2.0, 3.0, 0.25F, false, 650,
                    false, 0.15, 0, WeaponAbility.STUN_SHOCK,
                    "高频电击 · 命中施加 1.5 秒强力致瘫减速与肌力虚弱",
                    "适用定位: 压制高速变异体与打断破拆动作"
            ));

    public static final DeferredItem<Item> GIRDER_SLEDGE = ITEMS.register("girder_sledge",
            () -> new ArsenalMeleeItem(
                    12.0, 0.85, 3.2, 0.35F, true, 780,
                    false, 0.9, 0, WeaponAbility.SHIELD_CRUSHER,
                    "破防重锤 · 极高击退，命中举盾或重甲单位破防并追加 50% 钝击伤害",
                    "适用定位: 攻坚重甲破拆丧尸与正面击退"
            ));

    public static final DeferredItem<Item> PNEUMATIC_PIKE = ITEMS.register("pneumatic_pike",
            () -> new ArsenalMeleeItem(
                    8.5, 1.3, 4.5, 0.45F, true, 720,
                    false, 0.25, 0, WeaponAbility.NONE,
                    "加长气动刺杆 · 提供 +1.5 格近战攻击距离",
                    "适用定位: 隔铁丝网与防线掩体远距点刺"
            ));

    public static final DeferredItem<Item> RIPPER_MACHETE = ITEMS.register("ripper_machete",
            () -> new ArsenalMeleeItem(
                    9.0, 1.4, 3.2, 0.30F, false, 680,
                    false, 0.0, 0, WeaponAbility.SWEEP_CLEAVE,
                    "锯齿横扫 · 命中附带弧形横扫切割清群",
                    "适用定位: 贴脸清理密集普通尸群"
            ));

    // ==================== 军工重装近战武器 ====================

    public static final DeferredItem<Item> TACTICAL_TOMAHAWK = ITEMS.register("tactical_tomahawk",
            () -> new ArsenalAxeItem(
                    10.5, 1.6, 3.0, 0.45F, false, 860,
                    true, 0.20F,
                    "破门战斧 · 木质与门窗挖掘效率翻倍，暴击伤害额外 +20%",
                    "适用定位: 高机动近身副武器与快速破门"
            ));

    public static final DeferredItem<Item> DIESEL_CHAINSWORD = ITEMS.register("diesel_chainsword",
            () -> new ArsenalMeleeItem(
                    13.5, 1.3, 3.4, 0.30F, true, 1100,
                    false, 0.2, 0, WeaponAbility.ARMOR_PIERCE_SAW,
                    "柴油链锯 · 宽幅横扫切割并无视目标 30% 护甲值",
                    "适用定位: 尸潮防线主力撕裂与重甲收割"
            ));

    public static final DeferredItem<Item> HYDRAULIC_HAMMER = ITEMS.register("hydraulic_hammer",
            () -> new ArsenalMeleeItem(
                    16.0, 0.8, 3.3, 0.35F, true, 1250,
                    false, 1.0, 0, WeaponAbility.HYDRAULIC_SHOCK,
                    "液压冲击波 · 满蓄力命中释放 2.5 格锥形气浪，造成 5.0 冲击伤害并强力击飞",
                    "适用定位: 防线缺口爆破控场（不破坏方块）"
            ));

    public static final DeferredItem<Item> TRENCH_BAYONET = ITEMS.register("trench_bayonet",
            () -> new ArsenalMeleeItem(
                    8.0, 2.2, 2.8, 0.65F, false, 820,
                    false, 0.0, 0, WeaponAbility.NONE,
                    "指虎战壕刺刀 · 极速近身连刺与高额弱点处决",
                    "适用定位: 枪械换弹间隙与贴身应急反杀"
            ));

    // ==================== 护甲套：拾荒者厚帆布套（整套防咬 35%: 5/14/11/5） ====================

    public static final DeferredItem<Item> SCAVENGER_HELMET = ITEMS.register("scavenger_helmet",
            () -> new ArsenalArmorItem(ModArmorMaterials.SCAVENGER, ArmorItem.Type.HELMET, 14,
                    ArsenalArmorItem.SetType.SCAVENGER, 5));

    public static final DeferredItem<Item> SCAVENGER_CHESTPLATE = ITEMS.register("scavenger_chestplate",
            () -> new ArsenalArmorItem(ModArmorMaterials.SCAVENGER, ArmorItem.Type.CHESTPLATE, 14,
                    ArsenalArmorItem.SetType.SCAVENGER, 14));

    public static final DeferredItem<Item> SCAVENGER_LEGGINGS = ITEMS.register("scavenger_leggings",
            () -> new ArsenalArmorItem(ModArmorMaterials.SCAVENGER, ArmorItem.Type.LEGGINGS, 14,
                    ArsenalArmorItem.SetType.SCAVENGER, 11));

    public static final DeferredItem<Item> SCAVENGER_BOOTS = ITEMS.register("scavenger_boots",
            () -> new ArsenalArmorItem(ModArmorMaterials.SCAVENGER, ArmorItem.Type.BOOTS, 14,
                    ArsenalArmorItem.SetType.SCAVENGER, 5));

    // ==================== 护甲套：消防员阻燃防护套（整套防咬 50%: 8/20/15/7） ====================

    public static final DeferredItem<Item> FIREFIGHTER_HELMET = ITEMS.register("firefighter_helmet",
            () -> new ArsenalArmorItem(ModArmorMaterials.FIREFIGHTER, ArmorItem.Type.HELMET, 20,
                    ArsenalArmorItem.SetType.FIREFIGHTER, 8));

    public static final DeferredItem<Item> FIREFIGHTER_CHESTPLATE = ITEMS.register("firefighter_chestplate",
            () -> new ArsenalArmorItem(ModArmorMaterials.FIREFIGHTER, ArmorItem.Type.CHESTPLATE, 20,
                    ArsenalArmorItem.SetType.FIREFIGHTER, 20));

    public static final DeferredItem<Item> FIREFIGHTER_LEGGINGS = ITEMS.register("firefighter_leggings",
            () -> new ArsenalArmorItem(ModArmorMaterials.FIREFIGHTER, ArmorItem.Type.LEGGINGS, 20,
                    ArsenalArmorItem.SetType.FIREFIGHTER, 15));

    public static final DeferredItem<Item> FIREFIGHTER_BOOTS = ITEMS.register("firefighter_boots",
            () -> new ArsenalArmorItem(ModArmorMaterials.FIREFIGHTER, ArmorItem.Type.BOOTS, 20,
                    ArsenalArmorItem.SetType.FIREFIGHTER, 7));

    // ==================== 护甲套：安山铆钉工装套（整套防咬 45%: 7/18/13/7） ====================

    public static final DeferredItem<Item> ANDESITE_WORK_HELMET = ITEMS.register("andesite_work_helmet",
            () -> new ArsenalArmorItem(ModArmorMaterials.ANDESITE_WORK, ArmorItem.Type.HELMET, 22,
                    ArsenalArmorItem.SetType.ANDESITE_WORK, 7));

    public static final DeferredItem<Item> ANDESITE_WORK_CHESTPLATE = ITEMS.register("andesite_work_chestplate",
            () -> new ArsenalArmorItem(ModArmorMaterials.ANDESITE_WORK, ArmorItem.Type.CHESTPLATE, 22,
                    ArsenalArmorItem.SetType.ANDESITE_WORK, 18));

    public static final DeferredItem<Item> ANDESITE_WORK_LEGGINGS = ITEMS.register("andesite_work_leggings",
            () -> new ArsenalArmorItem(ModArmorMaterials.ANDESITE_WORK, ArmorItem.Type.LEGGINGS, 22,
                    ArsenalArmorItem.SetType.ANDESITE_WORK, 13));

    public static final DeferredItem<Item> ANDESITE_WORK_BOOTS = ITEMS.register("andesite_work_boots",
            () -> new ArsenalArmorItem(ModArmorMaterials.ANDESITE_WORK, ArmorItem.Type.BOOTS, 22,
                    ArsenalArmorItem.SetType.ANDESITE_WORK, 7));

    // ==================== 护甲套：铜制防化密封服（整套防咬 55%: 8/22/17/8） ====================

    public static final DeferredItem<Item> HAZMAT_HELMET = ITEMS.register("hazmat_helmet",
            () -> new ArsenalArmorItem(ModArmorMaterials.HAZMAT_SUIT, ArmorItem.Type.HELMET, 24,
                    ArsenalArmorItem.SetType.HAZMAT_SUIT, 8));

    public static final DeferredItem<Item> HAZMAT_CHESTPLATE = ITEMS.register("hazmat_chestplate",
            () -> new ArsenalArmorItem(ModArmorMaterials.HAZMAT_SUIT, ArmorItem.Type.CHESTPLATE, 24,
                    ArsenalArmorItem.SetType.HAZMAT_SUIT, 22));

    public static final DeferredItem<Item> HAZMAT_LEGGINGS = ITEMS.register("hazmat_leggings",
            () -> new ArsenalArmorItem(ModArmorMaterials.HAZMAT_SUIT, ArmorItem.Type.LEGGINGS, 24,
                    ArsenalArmorItem.SetType.HAZMAT_SUIT, 17));

    public static final DeferredItem<Item> HAZMAT_BOOTS = ITEMS.register("hazmat_boots",
            () -> new ArsenalArmorItem(ModArmorMaterials.HAZMAT_SUIT, ArmorItem.Type.BOOTS, 24,
                    ArsenalArmorItem.SetType.HAZMAT_SUIT, 8));

    // ==================== 护甲套：黄铜机械技师甲（整套防咬 60%: 9/24/18/9） ====================

    public static final DeferredItem<Item> BRASS_MECHANIST_HELMET = ITEMS.register("brass_mechanist_helmet",
            () -> new ArsenalArmorItem(ModArmorMaterials.BRASS_MECHANIST, ArmorItem.Type.HELMET, 28,
                    ArsenalArmorItem.SetType.BRASS_MECHANIST, 9));

    public static final DeferredItem<Item> BRASS_MECHANIST_CHESTPLATE = ITEMS.register("brass_mechanist_chestplate",
            () -> new ArsenalArmorItem(ModArmorMaterials.BRASS_MECHANIST, ArmorItem.Type.CHESTPLATE, 28,
                    ArsenalArmorItem.SetType.BRASS_MECHANIST, 24));

    public static final DeferredItem<Item> BRASS_MECHANIST_LEGGINGS = ITEMS.register("brass_mechanist_leggings",
            () -> new ArsenalArmorItem(ModArmorMaterials.BRASS_MECHANIST, ArmorItem.Type.LEGGINGS, 28,
                    ArsenalArmorItem.SetType.BRASS_MECHANIST, 18));

    public static final DeferredItem<Item> BRASS_MECHANIST_BOOTS = ITEMS.register("brass_mechanist_boots",
            () -> new ArsenalArmorItem(ModArmorMaterials.BRASS_MECHANIST, ArmorItem.Type.BOOTS, 28,
                    ArsenalArmorItem.SetType.BRASS_MECHANIST, 9));

    // ==================== 护甲套：特警防暴战术甲（整套防咬 85%: 13/34/25/13） ====================

    public static final DeferredItem<Item> RIOT_HELMET = ITEMS.register("riot_helmet",
            () -> new ArsenalArmorItem(ModArmorMaterials.RIOT_TACTICAL, ArmorItem.Type.HELMET, 34,
                    ArsenalArmorItem.SetType.RIOT_TACTICAL, 13));

    public static final DeferredItem<Item> RIOT_CHESTPLATE = ITEMS.register("riot_chestplate",
            () -> new ArsenalArmorItem(ModArmorMaterials.RIOT_TACTICAL, ArmorItem.Type.CHESTPLATE, 34,
                    ArsenalArmorItem.SetType.RIOT_TACTICAL, 34));

    public static final DeferredItem<Item> RIOT_LEGGINGS = ITEMS.register("riot_leggings",
            () -> new ArsenalArmorItem(ModArmorMaterials.RIOT_TACTICAL, ArmorItem.Type.LEGGINGS, 34,
                    ArsenalArmorItem.SetType.RIOT_TACTICAL, 25));

    public static final DeferredItem<Item> RIOT_BOOTS = ITEMS.register("riot_boots",
            () -> new ArsenalArmorItem(ModArmorMaterials.RIOT_TACTICAL, ArmorItem.Type.BOOTS, 34,
                    ArsenalArmorItem.SetType.RIOT_TACTICAL, 13));

    // ==================== 护甲套：重装净气防卫甲（整套防咬 90%: 14/36/27/13） ====================

    public static final DeferredItem<Item> JUGGERNAUT_HELMET = ITEMS.register("juggernaut_helmet",
            () -> new ArsenalArmorItem(ModArmorMaterials.JUGGERNAUT_PLATE, ArmorItem.Type.HELMET, 42,
                    ArsenalArmorItem.SetType.JUGGERNAUT_PLATE, 14));

    public static final DeferredItem<Item> JUGGERNAUT_CHESTPLATE = ITEMS.register("juggernaut_chestplate",
            () -> new ArsenalArmorItem(ModArmorMaterials.JUGGERNAUT_PLATE, ArmorItem.Type.CHESTPLATE, 42,
                    ArsenalArmorItem.SetType.JUGGERNAUT_PLATE, 36));

    public static final DeferredItem<Item> JUGGERNAUT_LEGGINGS = ITEMS.register("juggernaut_leggings",
            () -> new ArsenalArmorItem(ModArmorMaterials.JUGGERNAUT_PLATE, ArmorItem.Type.LEGGINGS, 42,
                    ArsenalArmorItem.SetType.JUGGERNAUT_PLATE, 27));

    public static final DeferredItem<Item> JUGGERNAUT_BOOTS = ITEMS.register("juggernaut_boots",
            () -> new ArsenalArmorItem(ModArmorMaterials.JUGGERNAUT_PLATE, ArmorItem.Type.BOOTS, 42,
                    ArsenalArmorItem.SetType.JUGGERNAUT_PLATE, 13));

    // ==================== 4 种末日医疗品 ====================

    public static final DeferredItem<Item> STERILE_BANDAGE = ITEMS.register("sterile_bandage",
            () -> new MedicalItem(MedicalItem.MedicalType.STERILE_BANDAGE,
                    new Item.Properties().stacksTo(16)));

    public static final DeferredItem<Item> ANTIBIOTIC_CAPSULES = ITEMS.register("antibiotic_capsules",
            () -> new MedicalItem(MedicalItem.MedicalType.ANTIBIOTIC_CAPSULES,
                    new Item.Properties().stacksTo(8)));

    public static final DeferredItem<Item> ANTIVIRAL_SERUM = ITEMS.register("antiviral_serum",
            () -> new MedicalItem(MedicalItem.MedicalType.ANTIVIRAL_SERUM,
                    new Item.Properties().stacksTo(4)));

    public static final DeferredItem<Item> FIELD_MEDKIT = ITEMS.register("field_medkit",
            () -> new MedicalItem(MedicalItem.MedicalType.FIELD_MEDKIT,
                    new Item.Properties().stacksTo(1).durability(6)));

    // ==================== 军用便携汽油桶 ====================

    public static final DeferredItem<Item> JERRYCAN = ITEMS.register("jerrycan",
            () -> new JerrycanItem(8000, new Item.Properties().stacksTo(1)));

    public static final DeferredItem<Item> HEAVY_JERRYCAN = ITEMS.register("heavy_jerrycan",
            () -> new JerrycanItem(16000, new Item.Properties().stacksTo(1)));
}
