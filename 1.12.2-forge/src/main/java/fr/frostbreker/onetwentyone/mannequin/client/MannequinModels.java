package fr.frostbreker.onetwentyone.mannequin.client;

import fr.frostbreker.onetwentyone.mannequin.Mannequin;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** The body and the armor of a mannequin. Both can lie on their belly, which the models of this version cannot. */
@SideOnly(Side.CLIENT)
final class MannequinModels {
    private static final float PI = (float) Math.PI;

    private MannequinModels() {
    }

    static final class Body extends ModelPlayer {
        Body(boolean slim) {
            super(0.0F, slim);
        }

        @Override
        public void setRotationAngles(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity) {
            super.setRotationAngles(limbSwing, limbSwingAmount, age, headYaw, headPitch, scale, entity);
            if (isLying(entity)) {
                lie(this, limbSwing);
                copyModelAngles(this.bipedLeftLeg, this.bipedLeftLegwear);
                copyModelAngles(this.bipedRightLeg, this.bipedRightLegwear);
                copyModelAngles(this.bipedLeftArm, this.bipedLeftArmwear);
                copyModelAngles(this.bipedRightArm, this.bipedRightArmwear);
            }
        }
    }

    static final class Armor extends ModelBiped {
        Armor(float size) {
            super(size);
        }

        @Override
        public void setRotationAngles(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity) {
            super.setRotationAngles(limbSwing, limbSwingAmount, age, headYaw, headPitch, scale, entity);
            if (isLying(entity)) {
                lie(this, limbSwing);
            }
        }
    }

    private static boolean isLying(Entity entity) {
        return entity instanceof Mannequin && ((Mannequin) entity).getPose().isLying();
    }

    /** The strokes of a swimmer. */
    private static void lie(ModelBiped model, float limbSwing) {
        float time = limbSwing % 26.0F;
        float turn = 0.0F;
        float side;
        if (time < 14.0F) {
            side = 1.8707964F * (-65.0F * time + time * time) / (-65.0F * 14.0F + 14.0F * 14.0F);
        } else if (time < 22.0F) {
            float part = (time - 14.0F) / 8.0F;
            turn = PI / 2.0F * part;
            side = 1.8707964F * (1.0F - part);
        } else {
            turn = PI / 2.0F * (1.0F - (time - 22.0F) / 4.0F);
            side = 0.0F;
        }
        turn(model.bipedLeftArm, turn, PI, PI + side);
        turn(model.bipedRightArm, turn, PI, PI - side);
        model.bipedHead.rotateAngleX = -PI / 4.0F;
        ModelBiped.copyModelAngles(model.bipedHead, model.bipedHeadwear);
        model.bipedLeftLeg.rotateAngleX = 0.3F * MathHelper.cos(limbSwing * 0.33333334F + PI);
        model.bipedRightLeg.rotateAngleX = 0.3F * MathHelper.cos(limbSwing * 0.33333334F);
    }

    private static void turn(ModelRenderer part, float x, float y, float z) {
        part.rotateAngleX = x;
        part.rotateAngleY = y;
        part.rotateAngleZ = z;
    }
}
