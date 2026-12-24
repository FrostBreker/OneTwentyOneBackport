package fr.frostbreker.onetwentyone.spring.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.client.model.ChickenModel;
import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The bodies of the farm animals of 1.21.5. */
final class FarmModels {
    static final ModelLayerLocation COLD_PIG = layer("cold_pig");
    static final ModelLayerLocation COW = layer("cow");
    static final ModelLayerLocation WARM_COW = layer("warm_cow");
    static final ModelLayerLocation COLD_COW = layer("cold_cow");
    static final ModelLayerLocation COLD_CHICKEN = layer("cold_chicken");
    private static final float QUARTER_TURN = (float) (Math.PI / 2.0D);

    private FarmModels() {
    }

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(OneTwentyOneMod.id(name), "main");
    }

    /** A pig with a coat of fur. */
    static LayerDefinition coldPig() {
        MeshDefinition mesh = QuadrupedModel.createBodyMesh(6, CubeDeformation.NONE);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -8.0F, 8.0F, 8.0F, 8.0F)
                .texOffs(16, 16).addBox(-2.0F, 0.0F, -9.0F, 4.0F, 3.0F, 1.0F), PartPose.offset(0.0F, 12.0F, -6.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(28, 8).addBox(-5.0F, -10.0F, -7.0F, 10.0F, 16.0F, 8.0F)
                .texOffs(28, 32).addBox(-5.0F, -10.0F, -7.0F, 10.0F, 16.0F, 8.0F, new CubeDeformation(0.5F)),
                PartPose.offsetAndRotation(0.0F, 11.0F, 2.0F, QUARTER_TURN, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    static LayerDefinition cow() {
        return LayerDefinition.create(cowMesh(cowHead(1).texOffs(22, 0).addBox(-5.0F, -5.0F, -5.0F, 1.0F, 3.0F, 1.0F)
                .texOffs(22, 0).addBox(4.0F, -5.0F, -5.0F, 1.0F, 3.0F, 1.0F), cowBody()), 64, 64);
    }

    /** A cow with long horns to the sides. */
    static LayerDefinition warmCow() {
        return LayerDefinition.create(cowMesh(cowHead(1)
                .texOffs(27, 0).addBox(-8.0F, -3.0F, -5.0F, 4.0F, 2.0F, 2.0F).texOffs(39, 0).addBox(-8.0F, -5.0F, -5.0F, 2.0F, 2.0F, 2.0F)
                .texOffs(27, 0).mirror().addBox(4.0F, -3.0F, -5.0F, 4.0F, 2.0F, 2.0F).texOffs(39, 0).addBox(6.0F, -5.0F, -5.0F, 2.0F, 2.0F, 2.0F).mirror(false),
                cowBody()), 64, 64);
    }

    /** A cow with a coat of fur and horns to the front. */
    static LayerDefinition coldCow() {
        MeshDefinition mesh = cowMesh(cowHead(9), CubeListBuilder.create().texOffs(20, 32).addBox(-6.0F, -10.0F, -7.0F, 12.0F, 18.0F, 10.0F, new CubeDeformation(0.5F))
                .texOffs(18, 4).addBox(-6.0F, -10.0F, -7.0F, 12.0F, 18.0F, 10.0F).texOffs(52, 0).addBox(-2.0F, 2.0F, -8.0F, 4.0F, 6.0F, 1.0F));
        PartDefinition head = mesh.getRoot().getChild("head");
        head.addOrReplaceChild("right_horn", CubeListBuilder.create().texOffs(0, 40).addBox(-1.5F, -4.5F, -0.5F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(-4.5F, -2.5F, -3.5F, QUARTER_TURN, 0.0F, 0.0F));
        head.addOrReplaceChild("left_horn", CubeListBuilder.create().texOffs(0, 32).addBox(-1.5F, -3.0F, -0.5F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(5.5F, -2.5F, -5.0F, QUARTER_TURN, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static CubeListBuilder cowHead(int muzzle) {
        return CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -6.0F, 8.0F, 8.0F, 6.0F).texOffs(muzzle, 33).addBox(-3.0F, 1.0F, -7.0F, 6.0F, 3.0F, 1.0F);
    }

    private static CubeListBuilder cowBody() {
        return CubeListBuilder.create().texOffs(18, 4).addBox(-6.0F, -10.0F, -7.0F, 12.0F, 18.0F, 10.0F).texOffs(52, 0).addBox(-2.0F, 2.0F, -8.0F, 4.0F, 6.0F, 1.0F);
    }

    private static MeshDefinition cowMesh(CubeListBuilder head, CubeListBuilder body) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", head, PartPose.offset(0.0F, 4.0F, -8.0F));
        root.addOrReplaceChild("body", body, PartPose.offsetAndRotation(0.0F, 5.0F, 2.0F, QUARTER_TURN, 0.0F, 0.0F));
        CubeListBuilder right = CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F);
        CubeListBuilder left = CubeListBuilder.create().mirror().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F);
        root.addOrReplaceChild("right_hind_leg", right, PartPose.offset(-4.0F, 12.0F, 7.0F));
        root.addOrReplaceChild("left_hind_leg", left, PartPose.offset(4.0F, 12.0F, 7.0F));
        root.addOrReplaceChild("right_front_leg", right, PartPose.offset(-4.0F, 12.0F, -5.0F));
        root.addOrReplaceChild("left_front_leg", left, PartPose.offset(4.0F, 12.0F, -5.0F));
        return mesh;
    }

    /** A chicken with a crest and a tail. */
    static LayerDefinition coldChicken() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartPose neck = PartPose.offset(0.0F, 15.0F, -4.0F);
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 6.0F, 3.0F)
                .texOffs(44, 0).addBox(-3.0F, -7.0F, -2.015F, 6.0F, 3.0F, 4.0F), neck);
        root.addOrReplaceChild("beak", CubeListBuilder.create().texOffs(14, 0).addBox(-2.0F, -4.0F, -4.0F, 4.0F, 2.0F, 2.0F), neck);
        root.addOrReplaceChild(ChickenModel.RED_THING, CubeListBuilder.create().texOffs(14, 4).addBox(-1.0F, -2.0F, -3.0F, 2.0F, 2.0F, 2.0F), neck);
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 9).addBox(-3.0F, -4.0F, -3.0F, 6.0F, 8.0F, 6.0F)
                .texOffs(38, 9).addBox(0.0F, 3.0F, -1.0F, 0.0F, 3.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, QUARTER_TURN, 0.0F, 0.0F));
        CubeListBuilder leg = CubeListBuilder.create().texOffs(26, 0).addBox(-1.0F, 0.0F, -3.0F, 3.0F, 5.0F, 3.0F);
        root.addOrReplaceChild("right_leg", leg, PartPose.offset(-2.0F, 19.0F, 1.0F));
        root.addOrReplaceChild("left_leg", leg, PartPose.offset(1.0F, 19.0F, 1.0F));
        root.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(24, 13).addBox(0.0F, 0.0F, -3.0F, 1.0F, 4.0F, 6.0F), PartPose.offset(-4.0F, 13.0F, 0.0F));
        root.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(24, 13).addBox(-1.0F, 0.0F, -3.0F, 1.0F, 4.0F, 6.0F), PartPose.offset(4.0F, 13.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }
}
