package fr.frostbreker.onetwentyone.client.model;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import fr.frostbreker.onetwentyone.entity.ArmadilloEntity;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

public class ArmadilloModel extends EntityModel<ArmadilloEntity> {
    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer leftFrontLeg;
    private final ModelRenderer rightFrontLeg;
    private final ModelRenderer leftHindLeg;
    private final ModelRenderer rightHindLeg;
    private final ModelRenderer cube;

    public ArmadilloModel() {
        this.texWidth = 64;
        this.texHeight = 64;

        this.body = new ModelRenderer(this);
        this.body.setPos(0.0F, 21.0F, 4.0F);
        this.body.texOffs(0, 20).addBox(-4.0F, -7.0F, -10.0F, 8.0F, 8.0F, 12.0F, 0.3F);
        this.body.texOffs(0, 40).addBox(-4.0F, -7.0F, -10.0F, 8.0F, 8.0F, 12.0F);

        this.head = new ModelRenderer(this);
        this.head.setPos(0.0F, -2.0F, -11.0F);
        this.head.texOffs(43, 15).addBox(-1.5F, -1.0F, -1.0F, 3.0F, 5.0F, 2.0F);
        this.body.addChild(this.head);

        this.leftFrontLeg = new ModelRenderer(this);
        this.leftFrontLeg.setPos(2.0F, 21.0F, -2.0F);
        this.leftFrontLeg.texOffs(42, 43).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F);

        this.rightFrontLeg = new ModelRenderer(this);
        this.rightFrontLeg.setPos(-2.0F, 21.0F, -2.0F);
        this.rightFrontLeg.texOffs(51, 43).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F);

        this.leftHindLeg = new ModelRenderer(this);
        this.leftHindLeg.setPos(2.0F, 21.0F, 4.0F);
        this.leftHindLeg.texOffs(42, 31).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F);

        this.rightHindLeg = new ModelRenderer(this);
        this.rightHindLeg.setPos(-2.0F, 21.0F, 4.0F);
        this.rightHindLeg.texOffs(51, 31).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F);

        this.cube = new ModelRenderer(this);
        this.cube.setPos(0.0F, 24.0F, 0.0F);
        this.cube.texOffs(0, 0).addBox(-5.0F, -10.0F, -6.0F, 10.0F, 10.0F, 10.0F);
    }

    @Override
    public void setupAnim(ArmadilloEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        boolean rolled = entity.isRolledUp();
        this.cube.visible = rolled;
        this.body.visible = !rolled;
        this.leftFrontLeg.visible = !rolled;
        this.rightFrontLeg.visible = !rolled;
        this.leftHindLeg.visible = !rolled;
        this.rightHindLeg.visible = !rolled;

        if (!rolled) {
            this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);
            this.head.xRot = headPitch * ((float) Math.PI / 180F);
            float swing = MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
            this.leftFrontLeg.xRot = swing;
            this.rightFrontLeg.xRot = -swing;
            this.leftHindLeg.xRot = -swing;
            this.rightHindLeg.xRot = swing;
        }
    }

    @Override
    public void renderToBuffer(MatrixStack poseStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float r, float g, float b, float a) {
        this.cube.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        this.body.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        this.leftFrontLeg.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        this.rightFrontLeg.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        this.leftHindLeg.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        this.rightHindLeg.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
    }
}
