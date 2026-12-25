package fr.frostbreker.onetwentyone.ghast.client;

import fr.frostbreker.onetwentyone.compat.model.CubeDeformation;
import fr.frostbreker.onetwentyone.compat.model.CubeListBuilder;
import fr.frostbreker.onetwentyone.compat.model.HierarchicalModel;
import fr.frostbreker.onetwentyone.compat.model.LayerDefinition;
import fr.frostbreker.onetwentyone.compat.model.MeshDefinition;
import fr.frostbreker.onetwentyone.compat.model.ModelPart;
import fr.frostbreker.onetwentyone.compat.model.PartDefinition;
import fr.frostbreker.onetwentyone.compat.model.PartPose;
import fr.frostbreker.onetwentyone.ghast.HappyGhast;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** The harness, with goggles that go down over the eyes when somebody rides. */
@SideOnly(Side.CLIENT)
public class HarnessModel extends HierarchicalModel<HappyGhast> {
    private final ModelPart root;
    private final ModelPart goggles;

    HarnessModel() {
        this.root = createLayer().bakeRoot();
        this.goggles = this.root.getChild("goggles");
    }

    private static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("harness", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -16.0F, -8.0F, 16.0F, 16.0F, 16.0F), PartPose.offset(0.0F, 24.0F, 0.0F));
        root.addOrReplaceChild("goggles", CubeListBuilder.create().texOffs(0, 32).addBox(-8.0F, -2.5F, -2.5F, 16.0F, 5.0F, 5.0F, new CubeDeformation(0.15F)),
                PartPose.offset(0.0F, 14.0F, -5.5F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(HappyGhast ghast, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        boolean ridden = ghast.isBeingRidden();
        this.goggles.rotateAngleX = ridden ? 0.0F : -0.7854F;
        this.goggles.rotationPointY = ridden ? 14.0F : 9.0F;
    }

    @Override
    public ModelPart root() {
        return this.root;
    }
}
