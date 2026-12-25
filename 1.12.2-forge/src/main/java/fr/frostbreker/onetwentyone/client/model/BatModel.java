package fr.frostbreker.onetwentyone.client.model;

import fr.frostbreker.onetwentyone.compat.model.CubeListBuilder;
import fr.frostbreker.onetwentyone.compat.model.HierarchicalModel;
import fr.frostbreker.onetwentyone.compat.model.LayerDefinition;
import fr.frostbreker.onetwentyone.compat.model.MeshDefinition;
import fr.frostbreker.onetwentyone.compat.model.ModelPart;
import fr.frostbreker.onetwentyone.compat.model.PartDefinition;
import fr.frostbreker.onetwentyone.compat.model.PartPose;
import net.minecraft.entity.passive.EntityBat;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** The shape and the moves that bats have since 1.20.3. */
@SideOnly(Side.CLIENT)
public class BatModel extends HierarchicalModel<EntityBat> {
    private final ModelPart root = createBodyLayer().bakeRoot();
    private final ModelPart head = this.root.getChild("head");
    private final ModelPart body = this.root.getChild("body");
    private final ModelPart rightWing = this.body.getChild("right_wing");
    private final ModelPart rightWingTip = this.rightWing.getChild("right_wing_tip");
    private final ModelPart leftWing = this.body.getChild("left_wing");
    private final ModelPart leftWingTip = this.leftWing.getChild("left_wing_tip");
    private final ModelPart feet = this.body.getChild("feet");

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, 0.0F, -1.0F, 3.0F, 5.0F, 2.0F), PartPose.offset(0.0F, 17.0F, 0.0F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 7).addBox(-2.0F, -3.0F, -1.0F, 4.0F, 3.0F, 2.0F), PartPose.offset(0.0F, 17.0F, 0.0F));
        head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(1, 15).addBox(-2.5F, -4.0F, 0.0F, 3.0F, 5.0F, 0.0F), PartPose.offset(-1.5F, -2.0F, 0.0F));
        head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(8, 15).addBox(-0.1F, -3.0F, 0.0F, 3.0F, 5.0F, 0.0F), PartPose.offset(1.1F, -3.0F, 0.0F));
        PartDefinition right = body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(12, 0).addBox(-2.0F, -2.0F, 0.0F, 2.0F, 7.0F, 0.0F), PartPose.offset(-1.5F, 0.0F, 0.0F));
        right.addOrReplaceChild("right_wing_tip", CubeListBuilder.create().texOffs(16, 0).addBox(-6.0F, -2.0F, 0.0F, 6.0F, 8.0F, 0.0F), PartPose.offset(-2.0F, 0.0F, 0.0F));
        PartDefinition left = body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(12, 7).addBox(0.0F, -2.0F, 0.0F, 2.0F, 7.0F, 0.0F), PartPose.offset(1.5F, 0.0F, 0.0F));
        left.addOrReplaceChild("left_wing_tip", CubeListBuilder.create().texOffs(16, 8).addBox(0.0F, -2.0F, 0.0F, 6.0F, 8.0F, 0.0F), PartPose.offset(2.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("feet", CubeListBuilder.create().texOffs(16, 16).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 2.0F, 0.0F), PartPose.offset(0.0F, 5.0F, 0.0F));
        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(EntityBat bat, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        boolean rests = bat.getIsBatHanging();
        BatMotion now = rests ? BatMotion.RESTING : BatMotion.at(age);
        this.head.rotateAngleX = now.head * BatMotion.DEGREE;
        this.head.rotateAngleY = rests ? headYaw * BatMotion.DEGREE : 0.0F;
        this.head.rotationPointY = 17.0F - now.rise;
        this.body.rotateAngleX = now.body * BatMotion.DEGREE;
        this.body.rotationPointY = 17.0F - now.rise;
        this.feet.rotateAngleX = now.feet * BatMotion.DEGREE;
        this.rightWing.rotateAngleY = now.wing * BatMotion.DEGREE;
        this.leftWing.rotateAngleY = -now.wing * BatMotion.DEGREE;
        this.rightWingTip.rotateAngleY = now.tip * BatMotion.DEGREE;
        this.leftWingTip.rotateAngleY = -now.tip * BatMotion.DEGREE;
        this.rightWing.rotationPointZ = now.wingDepth;
        this.leftWing.rotationPointZ = now.wingDepth;
    }
}
