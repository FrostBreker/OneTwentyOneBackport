package fr.frostbreker.onetwentyone.client.model;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.compat.model.CubeListBuilder;
import fr.frostbreker.onetwentyone.compat.model.HierarchicalModel;
import fr.frostbreker.onetwentyone.compat.model.LayerDefinition;
import fr.frostbreker.onetwentyone.compat.model.MeshDefinition;
import fr.frostbreker.onetwentyone.compat.model.ModelLayerLocation;
import fr.frostbreker.onetwentyone.compat.model.ModelPart;
import fr.frostbreker.onetwentyone.compat.model.PartDefinition;
import fr.frostbreker.onetwentyone.compat.model.PartPose;
import fr.frostbreker.onetwentyone.entity.AbstractWindCharge;
import net.minecraft.client.renderer.RenderType;

/** A small core and two discs of wind that turn the other way. */
public class WindChargeModel extends HierarchicalModel<AbstractWindCharge> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(OneTwentyOneMod.id("wind_charge"), "main");

    private final ModelPart root;
    private final ModelPart core;
    private final ModelPart wind;

    public WindChargeModel(ModelPart root) {
        super(RenderType::entityTranslucent);
        this.root = root;
        this.core = root.getChild("wind_charge");
        this.wind = root.getChild("wind");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("wind", CubeListBuilder.create()
                .texOffs(15, 20).addBox(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 8.0F)
                .texOffs(0, 9).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 4.0F, 6.0F), PartPose.ZERO);
        root.addOrReplaceChild("wind_charge", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(AbstractWindCharge charge, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        float turn = age * 16.0F * ((float) Math.PI / 180.0F);
        this.core.yRot = -turn;
        this.wind.yRot = turn;
    }
}
