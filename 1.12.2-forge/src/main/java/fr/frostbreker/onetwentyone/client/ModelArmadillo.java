package fr.frostbreker.onetwentyone.client;

import fr.frostbreker.onetwentyone.entity.EntityArmadillo;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

public class ModelArmadillo extends ModelBase {
    private final ModelRenderer body, head, lf, rf, lh, rh, cube;

    public ModelArmadillo() {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.body = new ModelRenderer(this, 0, 40);
        this.body.setRotationPoint(0.0F, 21.0F, 4.0F);
        this.body.addBox(-4.0F, -7.0F, -10.0F, 8, 8, 12);

        this.head = new ModelRenderer(this, 43, 15);
        this.head.setRotationPoint(0.0F, -2.0F, -11.0F);
        this.head.addBox(-1.5F, -1.0F, -1.0F, 3, 5, 2);
        this.body.addChild(this.head);

        this.lf = new ModelRenderer(this, 42, 43); this.lf.setRotationPoint(2.0F, 21.0F, -2.0F); this.lf.addBox(-1, 0, -1, 2, 3, 2);
        this.rf = new ModelRenderer(this, 51, 43); this.rf.setRotationPoint(-2.0F, 21.0F, -2.0F); this.rf.addBox(-1, 0, -1, 2, 3, 2);
        this.lh = new ModelRenderer(this, 42, 31); this.lh.setRotationPoint(2.0F, 21.0F, 4.0F); this.lh.addBox(-1, 0, -1, 2, 3, 2);
        this.rh = new ModelRenderer(this, 51, 31); this.rh.setRotationPoint(-2.0F, 21.0F, 4.0F); this.rh.addBox(-1, 0, -1, 2, 3, 2);

        this.cube = new ModelRenderer(this, 0, 0);
        this.cube.setRotationPoint(0.0F, 24.0F, 0.0F);
        this.cube.addBox(-5.0F, -10.0F, -6.0F, 10, 10, 10);
    }

    @Override
    public void render(Entity entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        boolean rolled = entityIn instanceof EntityArmadillo && ((EntityArmadillo) entityIn).isRolledUp();
        if (rolled) {
            this.cube.render(scale);
        } else {
            this.head.rotateAngleY = netHeadYaw * ((float) Math.PI / 180F);
            this.head.rotateAngleX = headPitch * ((float) Math.PI / 180F);
            float s = MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
            this.lf.rotateAngleX = s; this.rf.rotateAngleX = -s;
            this.lh.rotateAngleX = -s; this.rh.rotateAngleX = s;
            this.body.render(scale);
            this.lf.render(scale); this.rf.render(scale); this.lh.render(scale); this.rh.render(scale);
        }
    }
}
