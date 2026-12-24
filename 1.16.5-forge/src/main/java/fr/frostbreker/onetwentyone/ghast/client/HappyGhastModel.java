package fr.frostbreker.onetwentyone.ghast.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.model.Parts;
import fr.frostbreker.onetwentyone.compat.model.CubeDeformation;
import fr.frostbreker.onetwentyone.compat.model.CubeListBuilder;
import fr.frostbreker.onetwentyone.compat.model.LayerDefinition;
import fr.frostbreker.onetwentyone.compat.model.MeshDefinition;
import fr.frostbreker.onetwentyone.compat.model.ModelLayerLocation;
import fr.frostbreker.onetwentyone.compat.model.ModelPart;
import fr.frostbreker.onetwentyone.compat.model.PartDefinition;
import fr.frostbreker.onetwentyone.compat.model.PartPose;
import fr.frostbreker.onetwentyone.ghast.HappyGhast;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.util.math.MathHelper;

/** A cube with nine tentacles. The body shrinks a little under a harness. */
public class HappyGhastModel extends EntityModel<HappyGhast> {
    public static final ModelLayerLocation ADULT = layer("main");
    public static final ModelLayerLocation BABY = layer("baby");
    public static final ModelLayerLocation ADULT_ROPES = layer("ropes");
    public static final ModelLayerLocation BABY_ROPES = layer("baby_ropes");
    static final CubeDeformation ROPES = new CubeDeformation(0.2F);
    private static final float UNDER_HARNESS = 0.9375F;
    /** Place and length of each tentacle. */
    private static final float[][] TENTACLES = {{-3.75F, -5.0F, 5.0F}, {1.25F, -5.0F, 7.0F}, {6.25F, -5.0F, 4.0F}, {-6.25F, 0.0F, 5.0F}, {-1.25F, 0.0F, 5.0F},
            {3.75F, 0.0F, 7.0F}, {-3.75F, 5.0F, 8.0F}, {1.25F, 5.0F, 8.0F}, {6.25F, 5.0F, 5.0F}};
    private final ModelPart body;
    private final ModelPart[] tentacles = new ModelPart[TENTACLES.length];

    public HappyGhastModel(ModelPart root) {
        this.body = root.getChild("body");
        for (int i = 0; i < TENTACLES.length; i++) {
            this.tentacles[i] = this.body.getChild("tentacle" + i);
        }
    }

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(OneTwentyOneMod.id("happy_ghast"), name);
    }

    public static LayerDefinition createLayer(boolean baby, CubeDeformation deformation) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition body = mesh.getRoot().addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -8.0F, -8.0F, 16.0F, 16.0F, 16.0F, deformation), PartPose.offset(0.0F, 16.0F, 0.0F));
        if (baby) {
            body.addOrReplaceChild("inner_body",
                    CubeListBuilder.create().texOffs(0, 32).addBox(-8.0F, -16.0F, -8.0F, 16.0F, 16.0F, 16.0F, deformation.extend(-0.5F)), PartPose.offset(0.0F, 8.0F, 0.0F));
        }
        for (int i = 0; i < TENTACLES.length; i++) {
            float[] tentacle = TENTACLES[i];
            body.addOrReplaceChild("tentacle" + i, CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, tentacle[2], 2.0F, deformation),
                    PartPose.offset(tentacle[0], 7.0F, tentacle[1]));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(HappyGhast ghast, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        float scale = ghast.hasHarness() ? UNDER_HARNESS : 1.0F;
        Parts.of(this.body).onetwentyone$resetScale();
        Parts.of(this.body).onetwentyone$grow(scale - 1.0F, scale - 1.0F, scale - 1.0F);
        for (int i = 0; i < this.tentacles.length; i++) {
            this.tentacles[i].xRot = 0.2F * MathHelper.sin(age * 0.3F + i) + 0.4F;
        }
    }

    @Override
    public void renderToBuffer(MatrixStack pose, IVertexBuilder buffer, int light, int overlay, float red, float green, float blue, float alpha) {
        this.body.render(pose, buffer, light, overlay, red, green, blue, alpha);
    }
}
