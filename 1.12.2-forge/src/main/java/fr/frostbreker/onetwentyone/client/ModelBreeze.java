package fr.frostbreker.onetwentyone.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

public class ModelBreeze extends ModelBase {
    private final ModelRenderer head;
    private final ModelRenderer rods;

    public ModelBreeze() {
        this.textureWidth = 32;
        this.textureHeight = 32;
        this.head = new ModelRenderer(this, 0, 0);
        this.head.setRotationPoint(0.0F, 4.0F, 0.0F);
        this.head.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8);
        this.head.setTextureOffset(4, 24).addBox(-5.0F, -5.0F, -4.2F, 10, 3, 4);

        this.rods = new ModelRenderer(this, 0, 17);
        this.rods.setRotationPoint(0.0F, 8.0F, 0.0F);
        for (int i = 0; i < 3; i++) {
            float angle = i * ((float) Math.PI * 2.0F / 3.0F);
            ModelRenderer r = new ModelRenderer(this, 0, 17);
            r.setRotationPoint(MathHelper.sin(angle) * 5.0F, -2.0F, MathHelper.cos(angle) * 5.0F);
            r.rotateAngleX = 0.35F;
            r.rotateAngleY = angle;
            r.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2);
            this.rods.addChild(r);
        }
    }

    @Override
    public void render(Entity entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        this.head.rotateAngleY = netHeadYaw * ((float) Math.PI / 180F);
        this.head.rotateAngleX = headPitch * ((float) Math.PI / 180F);
        this.head.rotationPointY = 4.0F + MathHelper.sin(ageInTicks * 0.25F) * 1.2F;
        this.rods.rotateAngleY = ageInTicks * 0.22F;
        this.head.render(scale);
        this.rods.render(scale);
    }
}
