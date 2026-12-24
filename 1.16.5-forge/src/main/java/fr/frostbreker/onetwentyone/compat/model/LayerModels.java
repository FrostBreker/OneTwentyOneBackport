package fr.frostbreker.onetwentyone.compat.model;

import fr.frostbreker.onetwentyone.mixin.ChickenModelAccessor;
import fr.frostbreker.onetwentyone.mixin.QuadrupedModelAccessor;
import fr.frostbreker.onetwentyone.mixin.WolfModelAccessor;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.entity.model.ChickenModel;
import net.minecraft.client.renderer.entity.model.CowModel;
import net.minecraft.client.renderer.entity.model.PigModel;
import net.minecraft.client.renderer.entity.model.QuadrupedModel;
import net.minecraft.client.renderer.entity.model.SkeletonModel;
import net.minecraft.client.renderer.entity.model.WolfModel;
import net.minecraft.entity.Entity;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.passive.WolfEntity;

/** Models of the game with the parts of a layer: here their shapes are written in their constructors. */
public final class LayerModels {
    private LayerModels() {
    }

    private static <M extends QuadrupedModel<?>> M fourLegs(M model, ModelPart root) {
        QuadrupedModelAccessor access = (QuadrupedModelAccessor) model;
        access.onetwentyone$setHead(root.getChild("head"));
        access.onetwentyone$setBody(root.getChild("body"));
        access.onetwentyone$setLeg0(root.getChild("right_hind_leg"));
        access.onetwentyone$setLeg1(root.getChild("left_hind_leg"));
        access.onetwentyone$setLeg2(root.getChild("right_front_leg"));
        access.onetwentyone$setLeg3(root.getChild("left_front_leg"));
        return model;
    }

    public static <T extends Entity> PigModel<T> pig(ModelPart root) {
        return fourLegs(new PigModel<>(), root);
    }

    public static <T extends Entity> CowModel<T> cow(ModelPart root) {
        return fourLegs(new CowModel<>(), root);
    }

    public static <T extends Entity> ChickenModel<T> chicken(ModelPart root) {
        ChickenModel<T> model = new ChickenModel<>();
        ChickenModelAccessor access = (ChickenModelAccessor) model;
        access.onetwentyone$setHead(root.getChild("head"));
        access.onetwentyone$setBody(root.getChild("body"));
        access.onetwentyone$setLeg0(root.getChild("right_leg"));
        access.onetwentyone$setLeg1(root.getChild("left_leg"));
        access.onetwentyone$setWing0(root.getChild("right_wing"));
        access.onetwentyone$setWing1(root.getChild("left_wing"));
        access.onetwentyone$setBeak(root.getChild("beak"));
        access.onetwentyone$setRedThing(root.getChild("red_thing"));
        return model;
    }

    public static <T extends WolfEntity> WolfModel<T> wolf(ModelPart root) {
        WolfModel<T> model = new WolfModel<>();
        WolfModelAccessor access = (WolfModelAccessor) model;
        access.onetwentyone$setHead(root.getChild("head"));
        access.onetwentyone$setRealHead(root.getChild("head").getChild("real_head"));
        access.onetwentyone$setBody(root.getChild("body"));
        access.onetwentyone$setUpperBody(root.getChild("upper_body"));
        access.onetwentyone$setLeg0(root.getChild("right_hind_leg"));
        access.onetwentyone$setLeg1(root.getChild("left_hind_leg"));
        access.onetwentyone$setLeg2(root.getChild("right_front_leg"));
        access.onetwentyone$setLeg3(root.getChild("left_front_leg"));
        access.onetwentyone$setTail(root.getChild("tail"));
        access.onetwentyone$setRealTail(root.getChild("tail").getChild("real_tail"));
        return model;
    }

    public static <T extends MobEntity & IRangedAttackMob> SkeletonModel<T> skeleton(ModelPart root) {
        SkeletonModel<T> model = new SkeletonModel<>();
        body(model, root);
        return model;
    }

    /** Gives a two-legged model the parts of a layer. */
    public static void body(BipedModel<?> model, ModelPart root) {
        model.head = root.getChild("head");
        model.hat = root.getChild("hat");
        model.body = root.getChild("body");
        model.rightArm = root.getChild("right_arm");
        model.leftArm = root.getChild("left_arm");
        model.rightLeg = root.getChild("right_leg");
        model.leftLeg = root.getChild("left_leg");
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
