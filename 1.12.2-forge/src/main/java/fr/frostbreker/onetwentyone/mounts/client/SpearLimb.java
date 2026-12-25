package fr.frostbreker.onetwentyone.mounts.client;

import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.mounts.spear.SpearItem;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelZombie;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

/** A part of a two-legged model that takes the pose of a spear bearer just before it is drawn, after the game has set its own pose. */
@SideOnly(Side.CLIENT)
final class SpearLimb extends ModelRenderer {
    private enum Part {
        BODY, RIGHT_ARM, LEFT_ARM
    }

    private static @Nullable EntityLivingBase bearer;
    private final ModelBiped model;
    private final Part part;
    private float poseX = Float.NaN;
    private float poseY;
    private float poseZ;

    private SpearLimb(ModelBiped model, ModelRenderer limb, Part part) {
        super(model, limb.boxName);
        model.boxList.remove(this);
        this.model = model;
        this.part = part;
        this.cubeList = limb.cubeList;
        this.childModels = limb.childModels;
        this.mirror = limb.mirror;
        this.showModel = limb.showModel;
        this.isHidden = limb.isHidden;
        this.offsetX = limb.offsetX;
        this.offsetY = limb.offsetY;
        this.offsetZ = limb.offsetZ;
        this.setRotationPoint(limb.rotationPointX, limb.rotationPointY, limb.rotationPointZ);
    }

    static void begin(EntityLivingBase entity) {
        bearer = entity;
    }

    static void end() {
        bearer = null;
    }

    /** Puts these parts in the place of those of a model of the game. */
    static void install(ModelBiped model) {
        if (model.bipedRightArm.getClass() != ModelRenderer.class || model.bipedLeftArm.getClass() != ModelRenderer.class) {
            return;
        }
        model.bipedBody = new SpearLimb(model, model.bipedBody, Part.BODY);
        model.bipedRightArm = new SpearLimb(model, model.bipedRightArm, Part.RIGHT_ARM);
        model.bipedLeftArm = new SpearLimb(model, model.bipedLeftArm, Part.LEFT_ARM);
        if (model instanceof ModelPlayer player) {
            player.bipedBodyWear = new SpearLimb(model, player.bipedBodyWear, Part.BODY);
            player.bipedRightArmwear = new SpearLimb(model, player.bipedRightArmwear, Part.RIGHT_ARM);
            player.bipedLeftArmwear = new SpearLimb(model, player.bipedLeftArmwear, Part.LEFT_ARM);
        }
    }

    private void pose() {
        EntityLivingBase entity = bearer;
        if (entity == null || this.rotateAngleX == this.poseX && this.rotateAngleY == this.poseY && this.rotateAngleZ == this.poseZ) {
            return;
        }
        EnumHandSide side = this.part == Part.LEFT_ARM ? EnumHandSide.LEFT : EnumHandSide.RIGHT;
        boolean stabbing = SpearClient.isStabbing(entity);
        if (this.part != Part.BODY) {
            if (stabbing && this.model instanceof ModelZombie) {
                this.lower(entity, side);
            }
            if (SpearClient.itemOn(entity, side).getItem() instanceof SpearItem) {
                SpearAnimation.poseArm(this.model, this, entity, side);
            }
        }
        float attack = SpearClient.attack(entity);
        if (stabbing && attack > 0.0F) {
            float turn = MathHelper.sin(MathHelper.sqrt(attack) * Later.TWO_PI) * (entity.getPrimaryHand() == EnumHandSide.LEFT ? -0.2F : 0.2F);
            if (this.part == Part.BODY) {
                this.rotateAngleY = turn;
            } else {
                int way = this.part == Part.RIGHT_ARM ? 1 : -1;
                this.rotationPointZ = MathHelper.sin(turn) * 5.0F * way;
                this.rotationPointX = -MathHelper.cos(turn) * 5.0F * way;
                if (entity.getPrimaryHand() == side) {
                    SpearAnimation.stabArm(this, attack);
                }
            }
        }
        this.poseX = this.rotateAngleX;
        this.poseY = this.rotateAngleY;
        this.poseZ = this.rotateAngleZ;
    }

    /** A zombie with a spear keeps its arms down. */
    private void lower(EntityLivingBase entity, EnumHandSide side) {
        float partialTick = Minecraft.getMinecraft().getRenderPartialTicks();
        float amount = Math.min(1.0F, C.lerp(partialTick, entity.prevLimbSwingAmount, entity.limbSwingAmount));
        float walk = entity.limbSwing - entity.limbSwingAmount * (1.0F - partialTick);
        float age = entity.ticksExisted + partialTick;
        int way = side == EnumHandSide.RIGHT ? 1 : -1;
        this.rotateAngleX = MathHelper.cos(walk * 0.6662F + (way > 0 ? (float) Math.PI : 0.0F)) * amount + way * MathHelper.sin(age * 0.067F) * 0.05F
                - (entity.isRiding() ? (float) Math.PI / 5.0F : 0.0F);
        this.rotateAngleY = 0.0F;
        this.rotateAngleZ = way * (MathHelper.cos(age * 0.09F) * 0.05F + 0.05F);
    }

    @Override
    public void render(float scale) {
        this.pose();
        super.render(scale);
    }

    @Override
    public void renderWithRotation(float scale) {
        this.pose();
        super.renderWithRotation(scale);
    }

    @Override
    public void postRender(float scale) {
        this.pose();
        super.postRender(scale);
    }
}
