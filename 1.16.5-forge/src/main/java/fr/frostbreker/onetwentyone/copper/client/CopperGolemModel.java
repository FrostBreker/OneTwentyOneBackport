package fr.frostbreker.onetwentyone.copper.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwentyone.client.model.EntityAnimation;
import fr.frostbreker.onetwentyone.client.model.Parts;
import fr.frostbreker.onetwentyone.compat.model.HierarchicalModel;
import fr.frostbreker.onetwentyone.compat.model.ModelPart;
import fr.frostbreker.onetwentyone.copper.CopperGolem;
import fr.frostbreker.onetwentyone.entity.AnimationState;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.client.renderer.entity.model.IHasArm;
import net.minecraft.util.HandSide;
import net.minecraft.util.math.vector.Vector3f;

import java.util.Map;

public class CopperGolemModel extends HierarchicalModel<CopperGolem> implements IHasArm {
    private static final Map<String, EntityAnimation> ANIMATIONS = EntityAnimation.load("copper_golem");
    private final ModelPart root;
    private final ModelPart golem;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private CopperGolem.Action action = CopperGolem.Action.IDLE;

    public CopperGolemModel(ModelPart root) {
        this.root = root;
        this.golem = root.getChild(GolemShapes.ROOT);
        this.body = this.golem.getChild("body");
        this.head = this.body.getChild("head");
        this.rightArm = this.body.getChild("right_arm");
        this.leftArm = this.body.getChild("left_arm");
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(CopperGolem entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        Parts.reset(this.root);
        this.action = entity.getAction();
        this.head.xRot = headPitch * Later.DEG_TO_RAD;
        this.head.yRot = headYaw * Later.DEG_TO_RAD;
        boolean loaded = !entity.getMainHandItem().isEmpty() || !entity.getOffhandItem().isEmpty();
        this.move(loaded ? "walk_item" : "walk", (long) (limbSwing * 100.0F), Math.min(limbSwingAmount * 2.5F, 1.0F));
        if (loaded) {
            this.rightArm.xRot = Math.min(this.rightArm.xRot, -0.8727F);
            this.leftArm.xRot = Math.min(this.leftArm.xRot, -0.8727F);
            this.rightArm.yRot = Math.min(this.rightArm.yRot, -0.1134F);
            this.leftArm.yRot = Math.max(this.leftArm.yRot, 0.1134F);
            this.rightArm.zRot = Math.min(this.rightArm.zRot, -0.0646F);
            this.leftArm.zRot = Math.max(this.leftArm.zRot, 0.0646F);
        }
        this.play(entity.spinAnimation, "idle", age);
        this.play(entity.getAnimation(CopperGolem.Action.GETTING_ITEM), "chest_interaction_noitem_get", age);
        this.play(entity.getAnimation(CopperGolem.Action.GETTING_NO_ITEM), "chest_interaction_noitem_noget", age);
        this.play(entity.getAnimation(CopperGolem.Action.DROPPING_ITEM), "chest_interaction_item_drop", age);
        this.play(entity.getAnimation(CopperGolem.Action.DROPPING_NO_ITEM), "chest_interaction_item_nodrop", age);
    }

    private void play(AnimationState state, String name, float age) {
        state.updateTime(age, 1.0F);
        state.ifStarted(running -> this.move(name, running.getAccumulatedTime(), 1.0F));
    }

    private void move(String name, long milliseconds, float strength) {
        ANIMATIONS.get(name).apply(part -> Parts.find(this.root, part), milliseconds, strength);
    }

    @Override
    public void translateToHand(HandSide arm, MatrixStack pose) {
        this.golem.translateAndRotate(pose);
        this.body.translateAndRotate(pose);
        (arm == HandSide.RIGHT ? this.rightArm : this.leftArm).translateAndRotate(pose);
        if (this.action == CopperGolem.Action.IDLE) {
            pose.mulPose(Vector3f.YP.rotationDegrees(arm == HandSide.RIGHT ? -90.0F : 90.0F));
            pose.translate(0.0F, 0.0F, 0.125F);
        } else {
            pose.scale(0.55F, 0.55F, 0.55F);
            pose.translate(-0.125F, 0.3125F, -0.1875F);
        }
    }

    void translateToAntenna(MatrixStack pose) {
        this.golem.translateAndRotate(pose);
        this.body.translateAndRotate(pose);
        this.head.translateAndRotate(pose);
        pose.translate(0.0D, -2.25D, 0.0D);
    }
}
