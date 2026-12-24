package fr.frostbreker.onetwentyone.garden.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.model.EntityAnimation;
import fr.frostbreker.onetwentyone.client.model.Parts;
import fr.frostbreker.onetwentyone.compat.model.CubeListBuilder;
import fr.frostbreker.onetwentyone.compat.model.HierarchicalModel;
import fr.frostbreker.onetwentyone.compat.model.LayerDefinition;
import fr.frostbreker.onetwentyone.compat.model.MeshDefinition;
import fr.frostbreker.onetwentyone.compat.model.ModelLayerLocation;
import fr.frostbreker.onetwentyone.compat.model.ModelPart;
import fr.frostbreker.onetwentyone.compat.model.PartDefinition;
import fr.frostbreker.onetwentyone.compat.model.PartPose;
import fr.frostbreker.onetwentyone.entity.AnimationState;
import fr.frostbreker.onetwentyone.garden.Creaking;
import fr.frostbreker.onetwentyone.util.Later;

import java.util.Map;

public class CreakingModel extends HierarchicalModel<Creaking> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(OneTwentyOneMod.id("creaking"), "main");
    private static final Map<String, EntityAnimation> ANIMATIONS = EntityAnimation.load("creaking");
    private final ModelPart root;
    private final ModelPart head;

    public CreakingModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("root").getChild("upper_body").getChild("head");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition upper = root.addOrReplaceChild("upper_body", CubeListBuilder.create(), PartPose.offset(-1.0F, -19.0F, 0.0F));
        upper.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -10.0F, -3.0F, 6.0F, 10.0F, 6.0F)
                .texOffs(28, 31).addBox(-3.0F, -13.0F, -3.0F, 6.0F, 3.0F, 6.0F)
                .texOffs(12, 40).addBox(3.0F, -13.0F, 0.0F, 9.0F, 14.0F, 0.0F)
                .texOffs(34, 12).addBox(-12.0F, -14.0F, 0.0F, 9.0F, 14.0F, 0.0F), PartPose.offset(-3.0F, -11.0F, 0.0F));
        upper.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 16).addBox(0.0F, -3.0F, -3.0F, 6.0F, 13.0F, 5.0F)
                .texOffs(24, 0).addBox(-6.0F, -4.0F, -3.0F, 6.0F, 7.0F, 5.0F), PartPose.offset(0.0F, -7.0F, 1.0F));
        upper.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(22, 13).addBox(-2.0F, -1.5F, -1.5F, 3.0F, 21.0F, 3.0F)
                .texOffs(46, 0).addBox(-2.0F, 19.5F, -1.5F, 3.0F, 4.0F, 3.0F), PartPose.offset(-7.0F, -9.5F, 1.5F));
        upper.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(30, 40).addBox(0.0F, -1.0F, -1.5F, 3.0F, 16.0F, 3.0F)
                .texOffs(52, 12).addBox(0.0F, -5.0F, -1.5F, 3.0F, 4.0F, 3.0F)
                .texOffs(52, 19).addBox(0.0F, 15.0F, -1.5F, 3.0F, 4.0F, 3.0F), PartPose.offset(6.0F, -9.0F, 0.5F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(42, 40).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 16.0F, 3.0F)
                .texOffs(45, 55).addBox(-1.5F, 15.7F, -4.5F, 5.0F, 0.0F, 9.0F), PartPose.offset(1.5F, -16.0F, 0.5F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 34).addBox(-3.0F, -1.5F, -1.5F, 3.0F, 19.0F, 3.0F)
                .texOffs(45, 46).addBox(-5.0F, 17.2F, -4.5F, 5.0F, 0.0F, 9.0F)
                .texOffs(12, 34).addBox(-3.0F, -4.5F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offset(-1.0F, -17.5F, 0.5F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(Creaking creaking, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        Parts.reset(this.root);
        this.head.xRot = headPitch * Later.DEG_TO_RAD;
        this.head.yRot = headYaw * Later.DEG_TO_RAD;
        if (creaking.canMove()) {
            this.move("walk", (long) (limbSwing * 50.0F), Math.min(limbSwingAmount, 1.0F));
        }
        this.play(creaking.attackAnimation, "attack", age);
        this.play(creaking.invulnerableAnimation, "invulnerable", age);
        this.play(creaking.deathAnimation, "death", age);
    }

    private void play(AnimationState state, String name, float age) {
        state.updateTime(age, 1.0F);
        state.ifStarted(running -> this.move(name, running.getAccumulatedTime(), 1.0F));
    }

    private void move(String name, long milliseconds, float strength) {
        ANIMATIONS.get(name).apply(part -> Parts.find(this.root, part), milliseconds, strength);
    }
}
