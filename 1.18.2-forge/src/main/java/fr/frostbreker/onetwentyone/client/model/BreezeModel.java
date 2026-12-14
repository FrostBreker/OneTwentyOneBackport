package fr.frostbreker.onetwentyone.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.entity.BreezeEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Official-UV Minecraft 1.21 Breeze model (32x32 breeze.png + 128x128 breeze_wind.png layer).
 */
public class BreezeModel extends EntityModel<BreezeEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(OneTwentyOneMod.MOD_ID, "breeze"), "main");
    public static final ModelLayerLocation WIND_LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(OneTwentyOneMod.MOD_ID, "breeze"), "wind");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart rods;
    private final ModelPart windBody;

    public BreezeModel(ModelPart root) {
        this.root = root;
        this.head = findChild(root, "head");
        this.rods = findChild(root, "rods");
        this.windBody = findChild(root, "wind_body");
    }

    private static ModelPart findChild(ModelPart root, String name) {
        try {
            return root.getChild(name);
        } catch (java.util.NoSuchElementException e) {
            return null;
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                        .texOffs(4, 24).addBox(-5.0F, -5.0F, -4.2F, 10.0F, 3.0F, 4.0F),
                PartPose.offset(0.0F, 4.0F, 0.0F));
        head.addOrReplaceChild("eyes",
                CubeListBuilder.create()
                        .texOffs(4, 24).addBox(-5.0F, -5.0F, -4.2F, 10.0F, 3.0F, 4.0F, new CubeDeformation(0.05F)),
                PartPose.ZERO);

        PartDefinition rods = root.addOrReplaceChild("rods", CubeListBuilder.create(), PartPose.offset(0.0F, 8.0F, 0.0F));
        for (int i = 0; i < 3; i++) {
            float angle = i * ((float) Math.PI * 2.0F / 3.0F);
            float rx = Mth.sin(angle) * 5.0F;
            float rz = Mth.cos(angle) * 5.0F;
            rods.addOrReplaceChild("rod_" + i,
                    CubeListBuilder.create().texOffs(0, 17).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F),
                    PartPose.offsetAndRotation(rx, -2.0F, rz, 0.35F, angle, 0.0F));
        }

        return LayerDefinition.create(mesh, 32, 32);
    }

    public static LayerDefinition createWindLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition windBody = root.addOrReplaceChild("wind_body", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        windBody.addOrReplaceChild("wind_bottom",
                CubeListBuilder.create().texOffs(1, 83).addBox(-2.5F, -7.0F, -2.5F, 5.0F, 7.0F, 5.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));
        windBody.addOrReplaceChild("wind_mid",
                CubeListBuilder.create().texOffs(74, 28).addBox(-6.0F, -6.0F, -6.0F, 12.0F, 6.0F, 12.0F),
                PartPose.offset(0.0F, 17.0F, 0.0F));
        windBody.addOrReplaceChild("wind_top",
                CubeListBuilder.create().texOffs(0, 0).addBox(-9.0F, -8.0F, -9.0F, 18.0F, 8.0F, 18.0F),
                PartPose.offset(0.0F, 11.0F, 0.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(BreezeEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (this.head != null) {
            this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);
            this.head.xRot = headPitch * ((float) Math.PI / 180F);
            this.head.y = 4.0F + Mth.sin(ageInTicks * 0.25F) * 1.2F;
        }
        if (this.rods != null) {
            this.rods.yRot = ageInTicks * 0.22F;
            this.rods.y = 8.0F + Mth.cos(ageInTicks * 0.25F) * 1.0F;
        }
        if (this.windBody != null) {
            this.windBody.yRot = -ageInTicks * 0.18F;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float r, float g, float b, float a) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
    }
}
