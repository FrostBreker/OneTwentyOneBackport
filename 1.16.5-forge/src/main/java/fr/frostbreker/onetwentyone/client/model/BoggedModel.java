package fr.frostbreker.onetwentyone.client.model;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.compat.model.CubeDeformation;
import fr.frostbreker.onetwentyone.compat.model.CubeListBuilder;
import fr.frostbreker.onetwentyone.compat.model.LayerDefinition;
import fr.frostbreker.onetwentyone.compat.model.LayerModels;
import fr.frostbreker.onetwentyone.compat.model.MeshDefinition;
import fr.frostbreker.onetwentyone.compat.model.ModelLayerLocation;
import fr.frostbreker.onetwentyone.compat.model.ModelPart;
import fr.frostbreker.onetwentyone.compat.model.PartDefinition;
import fr.frostbreker.onetwentyone.compat.model.PartPose;
import fr.frostbreker.onetwentyone.entity.BoggedEntity;
import net.minecraft.client.renderer.entity.model.SkeletonModel;
import net.minecraft.entity.monster.AbstractSkeletonEntity;

/** A skeleton with mushrooms on its head until it is sheared. */
public class BoggedModel extends SkeletonModel<AbstractSkeletonEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(OneTwentyOneMod.id("bogged"), "main");
    private static final float QUARTER = (float) Math.PI / 4.0F;

    private final ModelPart mushrooms;

    public BoggedModel(ModelPart root) {
        LayerModels.body(this, root);
        this.mushrooms = root.getChild("head").getChild("mushrooms");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = LayerModels.bodyMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offset(-2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offset(2.0F, 12.0F, 0.0F));

        PartDefinition mushrooms = root.getChild("head").addOrReplaceChild("mushrooms", CubeListBuilder.create(), PartPose.ZERO);
        CubeListBuilder red = CubeListBuilder.create().texOffs(50, 16).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 4.0F, 0.0F);
        CubeListBuilder brown = CubeListBuilder.create().texOffs(50, 22).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 4.0F, 0.0F);
        CubeListBuilder side = CubeListBuilder.create().texOffs(50, 28).addBox(-3.0F, -4.0F, 0.0F, 6.0F, 4.0F, 0.0F);
        for (int i = 0; i < 2; i++) {
            float turn = QUARTER * (1 + 2 * i);
            mushrooms.addOrReplaceChild("red_mushroom_" + (i + 1), red, PartPose.offsetAndRotation(3.0F, -8.0F, 3.0F, 0.0F, turn, 0.0F));
            mushrooms.addOrReplaceChild("brown_mushroom_" + (i + 1), brown, PartPose.offsetAndRotation(-3.0F, -8.0F, -3.0F, 0.0F, turn, 0.0F));
            mushrooms.addOrReplaceChild("brown_mushroom_" + (i + 3), side, PartPose.offsetAndRotation(-2.0F, -1.0F, 4.0F, -2.0F * QUARTER, 0.0F, turn));
        }
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void prepareMobModel(AbstractSkeletonEntity skeleton, float limbSwing, float limbSwingAmount, float partialTick) {
        this.mushrooms.visible = !(skeleton instanceof BoggedEntity bogged) || !bogged.isSheared();
        super.prepareMobModel(skeleton, limbSwing, limbSwingAmount, partialTick);
    }
}
