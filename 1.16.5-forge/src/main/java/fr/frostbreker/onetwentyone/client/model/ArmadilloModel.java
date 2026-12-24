package fr.frostbreker.onetwentyone.client.model;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.model.Parts;
import fr.frostbreker.onetwentyone.compat.model.CubeDeformation;
import fr.frostbreker.onetwentyone.compat.model.CubeListBuilder;
import fr.frostbreker.onetwentyone.compat.model.HierarchicalModel;
import fr.frostbreker.onetwentyone.compat.model.LayerDefinition;
import fr.frostbreker.onetwentyone.compat.model.MeshDefinition;
import fr.frostbreker.onetwentyone.compat.model.ModelLayerLocation;
import fr.frostbreker.onetwentyone.compat.model.ModelPart;
import fr.frostbreker.onetwentyone.compat.model.PartDefinition;
import fr.frostbreker.onetwentyone.compat.model.PartPose;
import fr.frostbreker.onetwentyone.entity.AnimationState;
import fr.frostbreker.onetwentyone.entity.ArmadilloEntity;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.util.math.MathHelper;

import java.util.Map;

/** The armadillo of 1.21. In its shell only the ball, the front legs and the head are drawn, as the animations need them. */
public class ArmadilloModel extends HierarchicalModel<ArmadilloEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(OneTwentyOneMod.id("armadillo"), "main");
    private static final Map<String, EntityAnimation> ANIMATIONS = EntityAnimation.load("armadillo");
    private static final float BABY_SCALE = 0.6F;

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart tail;
    private final ModelPart leftHindLeg;
    private final ModelPart rightHindLeg;
    private final ModelPart cube;

    public ArmadilloModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.tail = this.body.getChild("tail");
        this.leftHindLeg = root.getChild("left_hind_leg");
        this.rightHindLeg = root.getChild("right_hind_leg");
        this.cube = root.getChild("cube");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-4.0F, -7.0F, -10.0F, 8.0F, 8.0F, 12.0F, new CubeDeformation(0.3F))
                .texOffs(0, 40).addBox(-4.0F, -7.0F, -10.0F, 8.0F, 8.0F, 12.0F), PartPose.offset(0.0F, 21.0F, 4.0F));
        body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(44, 53).addBox(-0.5F, -0.0865F, 0.0933F, 1.0F, 6.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 1.0F, 0.5061F, 0.0F, 0.0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, -2.0F, -11.0F));
        head.addOrReplaceChild("head_cube", CubeListBuilder.create().texOffs(43, 15).addBox(-1.5F, -1.0F, -1.0F, 3.0F, 5.0F, 2.0F),
                PartPose.rotation(-0.3927F, 0.0F, 0.0F));
        head.addOrReplaceChild("right_ear", CubeListBuilder.create(), PartPose.offset(-1.0F, -1.0F, 0.0F))
                .addOrReplaceChild("right_ear_cube", CubeListBuilder.create().texOffs(43, 10).addBox(-2.0F, -3.0F, 0.0F, 2.0F, 5.0F, 0.0F),
                        PartPose.offsetAndRotation(-0.5F, 0.0F, -0.6F, 0.1886F, -0.3864F, -0.0718F));
        head.addOrReplaceChild("left_ear", CubeListBuilder.create(), PartPose.offset(1.0F, -2.0F, 0.0F))
                .addOrReplaceChild("left_ear_cube", CubeListBuilder.create().texOffs(47, 10).addBox(0.0F, -3.0F, 0.0F, 2.0F, 5.0F, 0.0F),
                        PartPose.offsetAndRotation(0.5F, 1.0F, -0.6F, 0.1886F, 0.3864F, 0.0718F));
        leg(root, "right_hind_leg", 51, 31, -2.0F, 4.0F);
        leg(root, "left_hind_leg", 42, 31, 2.0F, 4.0F);
        leg(root, "right_front_leg", 51, 43, -2.0F, -4.0F);
        leg(root, "left_front_leg", 42, 43, 2.0F, -4.0F);
        root.addOrReplaceChild("cube", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -10.0F, -6.0F, 10.0F, 10.0F, 10.0F), PartPose.offset(0.0F, 24.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    private static void leg(PartDefinition root, String name, int u, int v, float x, float z) {
        root.addOrReplaceChild(name, CubeListBuilder.create().texOffs(u, v).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F), PartPose.offset(x, 21.0F, z));
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(ArmadilloEntity armadillo, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        Parts.reset(this.root);
        boolean hidden = armadillo.shouldHideInShell();
        Parts.of(this.body).onetwentyone$setSkipDraw(hidden);
        this.leftHindLeg.visible = !hidden;
        this.rightHindLeg.visible = !hidden;
        this.tail.visible = !hidden;
        this.cube.visible = hidden;
        if (!hidden) {
            this.head.xRot = MathHelper.clamp(headPitch, -22.5F, 25.0F) * Later.DEG_TO_RAD;
            this.head.yRot = MathHelper.clamp(headYaw, -32.5F, 32.5F) * Later.DEG_TO_RAD;
        }
        this.move("walk", (long) (limbSwing * 50.0F * 16.5F), Math.min(limbSwingAmount * 2.5F, 1.0F));
        this.play(armadillo.rollOutAnimation, "roll_out", age);
        this.play(armadillo.rollUpAnimation, "roll_up", age);
        this.play(armadillo.peekAnimation, "peek", age);
    }

    private void play(AnimationState state, String name, float age) {
        state.updateTime(age, 1.0F);
        state.ifStarted(running -> this.move(name, running.getAccumulatedTime(), 1.0F));
    }

    private void move(String name, long milliseconds, float strength) {
        ANIMATIONS.get(name).apply(part -> Parts.find(this.root, part), milliseconds, strength);
    }

    @Override
    public void renderToBuffer(MatrixStack pose, IVertexBuilder buffer, int light, int overlay, float red, float green, float blue, float alpha) {
        if (this.young) {
            pose.pushPose();
            pose.scale(BABY_SCALE, BABY_SCALE, BABY_SCALE);
            pose.translate(0.0F, 16.02F / 16.0F, 0.0F);
            this.root.render(pose, buffer, light, overlay, red, green, blue, alpha);
            pose.popPose();
        } else {
            this.root.render(pose, buffer, light, overlay, red, green, blue, alpha);
        }
    }
}
