package com.wastelandarsenal.client;

import com.wastelandarsenal.WastelandArsenal;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

/**
 * 标准 64x64 双层贴身服装护甲模型（SlimOutfitArmorModel）。
 * 严格对齐原版玩家皮肤 64x64 UV，外层服饰作为对应骨骼子节点挂载（PartPose.ZERO），
 * 支持持枪/潜行/挥砍自动同步及半透明面罩渲染。
 */
public class SlimOutfitArmorModel extends HumanoidModel<LivingEntity> {

    public static final ModelLayerLocation SLIM_MAIN_LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(WastelandArsenal.MODID, "slim_outfit_main"), "main");
    public static final ModelLayerLocation SLIM_BOOTS_LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(WastelandArsenal.MODID, "slim_outfit_boots"), "main");
    public static final ModelLayerLocation HEAVY_MAIN_LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(WastelandArsenal.MODID, "heavy_outfit_main"), "main");
    public static final ModelLayerLocation HEAVY_BOOTS_LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(WastelandArsenal.MODID, "heavy_outfit_boots"), "main");

    public SlimOutfitArmorModel(ModelPart root) {
        super(root, RenderType::entityTranslucent);
    }

    /**
     * 常规 6 套职业装主体层（头盔/上衣/护腿）：内层 0.26F，外层 0.46F，帽层 0.50F。
     */
    public static LayerDefinition createSlimMainLayer() {
        return createOutfitLayer(0.26F, 0.46F, 0.50F);
    }

    /**
     * 常规 6 套职业装靴子层：内层 0.32F，外层 0.54F，自然包裹在裤脚外侧杜绝 Z-fighting。
     */
    public static LayerDefinition createSlimBootsLayer() {
        return createOutfitLayer(0.32F, 0.54F, 0.54F);
    }

    /**
     * 终局重甲（重装净气防卫甲）主体层：内层 0.38F，外层 0.60F，厚重防爆插板感而不臃肿。
     */
    public static LayerDefinition createHeavyMainLayer() {
        return createOutfitLayer(0.38F, 0.60F, 0.62F);
    }

    /**
     * 终局重甲靴子层：内层 0.42F，外层 0.64F，包裹重甲裤脚无闪烁。
     */
    public static LayerDefinition createHeavyBootsLayer() {
        return createOutfitLayer(0.42F, 0.64F, 0.64F);
    }

    private static LayerDefinition createOutfitLayer(float inner, float outer, float hatOuter) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        CubeDeformation innerDeform = new CubeDeformation(inner);
        CubeDeformation outerDeform = new CubeDeformation(outer);
        CubeDeformation hatDeform = new CubeDeformation(hatOuter);

        // 头部与外层帽檐/护目镜/面罩
        root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, innerDeform),
                PartPose.ZERO);
        root.addOrReplaceChild("hat",
                CubeListBuilder.create().texOffs(32, 0)
                        .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, hatDeform),
                PartPose.ZERO);

        // 躯干 + 外层夹克/装甲背心
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(16, 16)
                        .addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, innerDeform),
                PartPose.ZERO);
        body.addOrReplaceChild("jacket",
                CubeListBuilder.create().texOffs(16, 32)
                        .addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, outerDeform),
                PartPose.ZERO);

        // 右臂 + 外层右袖
        PartDefinition rightArm = root.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(40, 16)
                        .addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, innerDeform),
                PartPose.offset(-5.0F, 2.0F, 0.0F));
        rightArm.addOrReplaceChild("right_sleeve",
                CubeListBuilder.create().texOffs(40, 32)
                        .addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, outerDeform),
                PartPose.ZERO);

        // 左臂 + 外层左袖
        PartDefinition leftArm = root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(32, 48)
                        .addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, innerDeform),
                PartPose.offset(5.0F, 2.0F, 0.0F));
        leftArm.addOrReplaceChild("left_sleeve",
                CubeListBuilder.create().texOffs(48, 48)
                        .addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, outerDeform),
                PartPose.ZERO);

        // 右腿 + 外层右裤腿/靴筒
        PartDefinition rightLeg = root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(0, 16)
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, innerDeform),
                PartPose.offset(-1.9F, 12.0F, 0.0F));
        rightLeg.addOrReplaceChild("right_pants",
                CubeListBuilder.create().texOffs(0, 32)
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, outerDeform),
                PartPose.ZERO);

        // 左腿 + 外层左裤腿/靴筒
        PartDefinition leftLeg = root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(16, 48)
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, innerDeform),
                PartPose.offset(1.9F, 12.0F, 0.0F));
        leftLeg.addOrReplaceChild("left_pants",
                CubeListBuilder.create().texOffs(0, 48)
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, outerDeform),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64);
    }

    /**
     * 按当前渲染的装备槽位精确控制骨骼显隐，子节点外层服饰随之自动同步。
     */
    public void configureSlotVisibility(EquipmentSlot slot) {
        this.setAllVisible(false);
        switch (slot) {
            case HEAD -> {
                this.head.visible = true;
                this.hat.visible = true;
            }
            case CHEST -> {
                this.body.visible = true;
                this.rightArm.visible = true;
                this.leftArm.visible = true;
            }
            case LEGS -> {
                this.body.visible = true;
                this.rightLeg.visible = true;
                this.leftLeg.visible = true;
            }
            case FEET -> {
                this.rightLeg.visible = true;
                this.leftLeg.visible = true;
            }
            default -> {
            }
        }
    }
}
