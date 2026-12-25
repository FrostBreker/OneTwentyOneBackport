package fr.frostbreker.onetwentyone.compat.model;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelChicken;
import net.minecraft.client.model.ModelCow;
import net.minecraft.client.model.ModelPig;
import net.minecraft.client.model.ModelQuadruped;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Models of the game with the parts of a layer: here their shapes are written in their constructors. */
@SideOnly(Side.CLIENT)
public final class LayerModels {
    private LayerModels() {
    }

    /** Gives a four-legged model the parts of a layer. */
    public static <M extends ModelQuadruped> M fourLegs(M model, ModelPart root) {
        model.head = root.getChild("head");
        model.body = root.getChild("body");
        model.leg1 = root.getChild("right_hind_leg");
        model.leg2 = root.getChild("left_hind_leg");
        model.leg3 = root.getChild("right_front_leg");
        model.leg4 = root.getChild("left_front_leg");
        return model;
    }

    public static ModelPig pig(ModelPart root) {
        return fourLegs(new ModelPig(), root);
    }

    public static ModelCow cow(ModelPart root) {
        return fourLegs(new ModelCow(), root);
    }

    public static ModelChicken chicken(ModelPart root) {
        ModelChicken model = new ModelChicken();
        model.head = root.getChild("head");
        model.body = root.getChild("body");
        model.rightLeg = root.getChild("right_leg");
        model.leftLeg = root.getChild("left_leg");
        model.rightWing = root.getChild("right_wing");
        model.leftWing = root.getChild("left_wing");
        model.bill = root.getChild("beak");
        model.chin = root.getChild("red_thing");
        return model;
    }

    /** Gives a two-legged model the parts of a layer. */
    public static void body(ModelBiped model, ModelPart root) {
        model.bipedHead = root.getChild("head");
        model.bipedHeadwear = root.getChild("hat");
        model.bipedBody = root.getChild("body");
        model.bipedRightArm = root.getChild("right_arm");
        model.bipedLeftArm = root.getChild("left_arm");
        model.bipedRightLeg = root.getChild("right_leg");
        model.bipedLeftLeg = root.getChild("left_leg");
    }

    /** The shape of a player or a zombie. */
    public static MeshDefinition bodyMesh(CubeDeformation size, float y) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, size), PartPose.offset(0.0F, y, 0.0F));
        root.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, size.extend(0.5F)), PartPose.offset(0.0F, y, 0.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, size), PartPose.offset(0.0F, y, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, size), PartPose.offset(-5.0F, 2.0F + y, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, size), PartPose.offset(5.0F, 2.0F + y, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, size), PartPose.offset(-1.9F, 12.0F + y, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, size), PartPose.offset(1.9F, 12.0F + y, 0.0F));
        return mesh;
    }

    /** The shape of a pig, a cow or a sheep before its own changes. */
    public static MeshDefinition fourLegsMesh(int legs, CubeDeformation size) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -8.0F, 8.0F, 8.0F, 8.0F, size), PartPose.offset(0.0F, 18 - legs, -6.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(28, 8).addBox(-5.0F, -10.0F, -7.0F, 10.0F, 16.0F, 8.0F, size),
                PartPose.offsetAndRotation(0.0F, 17 - legs, 2.0F, (float) Math.PI / 2.0F, 0.0F, 0.0F));
        CubeListBuilder leg = CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, legs, 4.0F, size);
        root.addOrReplaceChild("right_hind_leg", leg, PartPose.offset(-3.0F, 24 - legs, 7.0F));
        root.addOrReplaceChild("left_hind_leg", leg, PartPose.offset(3.0F, 24 - legs, 7.0F));
        root.addOrReplaceChild("right_front_leg", leg, PartPose.offset(-3.0F, 24 - legs, -5.0F));
        root.addOrReplaceChild("left_front_leg", leg, PartPose.offset(3.0F, 24 - legs, -5.0F));
        return mesh;
    }
}
