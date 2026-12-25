package fr.frostbreker.onetwentyone.copper.client;

import fr.frostbreker.onetwentyone.client.model.EntityAnimation;
import fr.frostbreker.onetwentyone.compat.model.HierarchicalModel;
import fr.frostbreker.onetwentyone.compat.model.ModelPart;
import fr.frostbreker.onetwentyone.copper.CopperGolem;
import fr.frostbreker.onetwentyone.entity.AnimationState;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.EnumHandSide;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Map;

@SideOnly(Side.CLIENT)
public class CopperGolemModel extends HierarchicalModel<CopperGolem> {
    private static final Map<String, EntityAnimation> ANIMATIONS = EntityAnimation.load("copper_golem");
    private static final float SCALE = 0.0625F;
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
        this.root.resetAll();
        this.action = entity.getAction();
        this.head.rotateAngleX = headPitch * Later.DEG_TO_RAD;
        this.head.rotateAngleY = headYaw * Later.DEG_TO_RAD;
        boolean loaded = !entity.getHeldItemMainhand().isEmpty() || !entity.getHeldItemOffhand().isEmpty();
        this.move(loaded ? "walk_item" : "walk", (long) (limbSwing * 100.0F), Math.min(limbSwingAmount * 2.5F, 1.0F));
        if (loaded) {
            this.rightArm.rotateAngleX = Math.min(this.rightArm.rotateAngleX, -0.8727F);
            this.leftArm.rotateAngleX = Math.min(this.leftArm.rotateAngleX, -0.8727F);
            this.rightArm.rotateAngleY = Math.min(this.rightArm.rotateAngleY, -0.1134F);
            this.leftArm.rotateAngleY = Math.max(this.leftArm.rotateAngleY, 0.1134F);
            this.rightArm.rotateAngleZ = Math.min(this.rightArm.rotateAngleZ, -0.0646F);
            this.leftArm.rotateAngleZ = Math.max(this.leftArm.rotateAngleZ, 0.0646F);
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
        ANIMATIONS.get(name).apply(part -> this.root.find(part), milliseconds, strength);
    }

    void translateToHand(EnumHandSide arm) {
        this.golem.moveTo(SCALE);
        this.body.moveTo(SCALE);
        (arm == EnumHandSide.RIGHT ? this.rightArm : this.leftArm).moveTo(SCALE);
        if (this.action == CopperGolem.Action.IDLE) {
            GlStateManager.rotate(arm == EnumHandSide.RIGHT ? -90.0F : 90.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.translate(0.0F, 0.0F, 0.125F);
        } else {
            GlStateManager.scale(0.55F, 0.55F, 0.55F);
            GlStateManager.translate(-0.125F, 0.3125F, -0.1875F);
        }
    }

    void translateToAntenna() {
        this.golem.moveTo(SCALE);
        this.body.moveTo(SCALE);
        this.head.moveTo(SCALE);
        GlStateManager.translate(0.0D, -2.25D, 0.0D);
    }
}
