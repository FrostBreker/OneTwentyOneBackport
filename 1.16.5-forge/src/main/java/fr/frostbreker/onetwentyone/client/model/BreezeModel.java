package fr.frostbreker.onetwentyone.client.model;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import fr.frostbreker.onetwentyone.entity.BreezeEntity;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

public class BreezeModel extends EntityModel<BreezeEntity> {
    private final ModelRenderer head;
    private final ModelRenderer rods;

    public BreezeModel() {
        this.texWidth = 32;
        this.texHeight = 32;

        this.head = new ModelRenderer(this);
        this.head.setPos(0.0F, 4.0F, 0.0F);
        this.head.texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F);
        this.head.texOffs(4, 24).addBox(-5.0F, -5.0F, -4.2F, 10.0F, 3.0F, 4.0F);

        this.rods = new ModelRenderer(this);
        this.rods.setPos(0.0F, 8.0F, 0.0F);
        for (int i = 0; i < 3; i++) {
            float angle = i * ((float) Math.PI * 2.0F / 3.0F);
            ModelRenderer rod = new ModelRenderer(this);
            rod.setPos(MathHelper.sin(angle) * 5.0F, -2.0F, MathHelper.cos(angle) * 5.0F);
            rod.xRot = 0.35F;
            rod.yRot = angle;
            rod.texOffs(0, 17).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F);
            this.rods.addChild(rod);
        }
    }

    @Override
    public void setupAnim(BreezeEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        this.head.xRot = headPitch * ((float) Math.PI / 180F);
        this.head.y = 4.0F + MathHelper.sin(ageInTicks * 0.25F) * 1.2F;
        this.rods.yRot = ageInTicks * 0.22F;
        this.rods.y = 8.0F + MathHelper.cos(ageInTicks * 0.25F) * 1.0F;
    }

    @Override
    public void renderToBuffer(MatrixStack poseStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float r, float g, float b, float a) {
        this.head.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        this.rods.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
    }
}
