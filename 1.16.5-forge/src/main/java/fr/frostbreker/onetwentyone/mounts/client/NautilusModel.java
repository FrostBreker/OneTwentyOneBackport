package fr.frostbreker.onetwentyone.mounts.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.model.Parts;
import fr.frostbreker.onetwentyone.compat.model.CubeDeformation;
import fr.frostbreker.onetwentyone.compat.model.CubeListBuilder;
import fr.frostbreker.onetwentyone.compat.model.HierarchicalModel;
import fr.frostbreker.onetwentyone.compat.model.LayerDefinition;
import fr.frostbreker.onetwentyone.compat.model.MeshDefinition;
import fr.frostbreker.onetwentyone.compat.model.ModelLayerLocation;
import fr.frostbreker.onetwentyone.compat.model.ModelPart;
import fr.frostbreker.onetwentyone.compat.model.PartDefinition;
import fr.frostbreker.onetwentyone.compat.model.PartPose;
import fr.frostbreker.onetwentyone.mounts.nautilus.AbstractNautilus;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.util.math.MathHelper;

/** The shell and the soft body of both nautiluses, and what they wear. */
public class NautilusModel<T extends AbstractNautilus> extends HierarchicalModel<T> {
    static final ModelLayerLocation ADULT = layer("main");
    static final ModelLayerLocation BABY = layer("baby");
    static final ModelLayerLocation ARMOR = layer("armor");
    static final ModelLayerLocation SADDLE = layer("saddle");
    static final ModelLayerLocation CORAL = layer("coral");
    private static final float QUARTER = Later.HALF_PI / 2.0F;

    private final ModelPart root;
    private final ModelPart shell;
    private final ModelPart body;
    private final ModelPart upperMouth;
    private final ModelPart innerMouth;
    private final ModelPart lowerMouth;

    public NautilusModel(ModelPart root) {
        this.root = root;
        this.shell = root.getChild("root").getChild("shell");
        this.body = root.getChild("root").getChild("body");
        this.upperMouth = this.body.getChild("upper_mouth");
        this.innerMouth = this.body.getChild("inner_mouth");
        this.lowerMouth = this.body.getChild("lower_mouth");
    }

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(OneTwentyOneMod.id("nautilus"), name);
    }

    private static MeshDefinition createMesh(CubeListBuilder shell) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 29.0F, -6.0F));
        root.addOrReplaceChild("shell", shell, PartPose.offset(0.0F, -13.0F, 5.0F));
        return mesh;
    }

    private static CubeListBuilder shell(float inflation) {
        CubeDeformation deformation = new CubeDeformation(inflation);
        return CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7.0F, -10.0F, -7.0F, 14.0F, 10.0F, 16.0F, deformation)
                .texOffs(0, 26).addBox(-7.0F, 0.0F, -7.0F, 14.0F, 8.0F, 20.0F, deformation)
                .texOffs(48, 26).addBox(-7.0F, 0.0F, 6.0F, 14.0F, 8.0F, 0.0F);
    }

    private static MeshDefinition createAdultMesh() {
        MeshDefinition mesh = createMesh(shell(0.0F));
        PartDefinition body = mesh.getRoot().getChild("root").addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 54).addBox(-5.0F, -4.51F, -3.0F, 10.0F, 8.0F, 14.0F)
                .texOffs(0, 76).addBox(-5.0F, -4.51F, 7.0F, 10.0F, 8.0F, 0.0F), PartPose.offset(0.0F, -8.5F, 12.3F));
        CubeDeformation slightly = new CubeDeformation(-0.001F);
        body.addOrReplaceChild("upper_mouth", CubeListBuilder.create().texOffs(54, 54).addBox(-5.0F, -2.0F, 0.0F, 10.0F, 4.0F, 4.0F, slightly), PartPose.offset(0.0F, -2.51F, 7.0F));
        body.addOrReplaceChild("inner_mouth", CubeListBuilder.create().texOffs(54, 70).addBox(-3.0F, -2.0F, -0.5F, 6.0F, 4.0F, 4.0F), PartPose.offset(0.0F, -0.51F, 7.5F));
        body.addOrReplaceChild("lower_mouth", CubeListBuilder.create().texOffs(54, 62).addBox(-5.0F, -1.98F, 0.0F, 10.0F, 4.0F, 4.0F, slightly), PartPose.offset(0.0F, 1.49F, 7.0F));
        return mesh;
    }

    static LayerDefinition createAdult() {
        return LayerDefinition.create(createAdultMesh(), 128, 128);
    }

    static LayerDefinition createBaby() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(-0.5F, 28.0F, -0.5F));
        root.addOrReplaceChild("shell", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6.0F, -4.0F, -1.0F, 7.0F, 4.0F, 7.0F)
                .texOffs(0, 11).addBox(-6.0F, 0.0F, -1.0F, 7.0F, 4.0F, 9.0F)
                .texOffs(23, 11).addBox(-6.0F, 0.0F, 5.0F, 7.0F, 4.0F, 0.0F), PartPose.offset(3.0F, -8.0F, -2.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 24).addBox(-2.5F, -3.01F, -1.0F, 5.0F, 4.0F, 7.0F)
                .texOffs(0, 35).addBox(-2.5F, -3.01F, 4.1F, 5.0F, 4.0F, 0.0F), PartPose.offset(0.5F, -5.0F, 3.0F));
        CubeDeformation slightly = new CubeDeformation(-0.001F);
        body.addOrReplaceChild("upper_mouth", CubeListBuilder.create().texOffs(24, 24).addBox(-2.5F, -1.0F, 0.0F, 5.0F, 2.0F, 2.0F, slightly), PartPose.offset(0.0F, -2.01F, 3.9F));
        body.addOrReplaceChild("inner_mouth", CubeListBuilder.create().texOffs(24, 32).addBox(-1.5F, -1.0F, -1.0F, 3.0F, 2.0F, 2.0F), PartPose.offset(0.0F, -1.01F, 4.9F));
        body.addOrReplaceChild("lower_mouth", CubeListBuilder.create().texOffs(24, 28).addBox(-2.5F, -1.0F, 0.0F, 5.0F, 2.0F, 2.0F, slightly), PartPose.offset(0.0F, -0.01F, 3.9F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    static LayerDefinition createArmor() {
        return LayerDefinition.create(createMesh(shell(0.01F)), 128, 128);
    }

    static LayerDefinition createSaddle() {
        return LayerDefinition.create(createMesh(CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, -10.0F, -7.0F, 14.0F, 10.0F, 16.0F, new CubeDeformation(0.2F))), 128, 128);
    }

    /** The shell of the warm oceans. */
    static LayerDefinition createCoral() {
        MeshDefinition mesh = createAdultMesh();
        PartDefinition corals = mesh.getRoot().getChild("root").getChild("shell").addOrReplaceChild("corals", CubeListBuilder.create(), PartPose.offset(8.0F, 4.5F, -8.0F));
        PartDefinition yellow = corals.addOrReplaceChild("yellow_coral", CubeListBuilder.create(), PartPose.offset(0.0F, -11.0F, 11.0F));
        CubeListBuilder leaf = CubeListBuilder.create().texOffs(0, 85).addBox(-4.5F, -3.5F, 0.0F, 6.0F, 8.0F, 0.0F);
        yellow.addOrReplaceChild("second", leaf, PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.0F, -QUARTER, 0.0F));
        yellow.addOrReplaceChild("first", leaf, PartPose.rotation(0.0F, QUARTER, 0.0F));
        PartDefinition pink = corals.addOrReplaceChild("pink_coral", CubeListBuilder.create().texOffs(-8, 94).addBox(-4.5F, 4.5F, 0.0F, 6.0F, 0.0F, 8.0F), PartPose.offset(-12.5F, -18.0F, 11.0F));
        pink.addOrReplaceChild("second", CubeListBuilder.create().texOffs(-8, 94).addBox(-3.0F, 0.0F, -4.0F, 6.0F, 0.0F, 8.0F),
                PartPose.offsetAndRotation(-1.5F, 4.5F, 4.0F, 0.0F, 0.0F, Later.HALF_PI));
        PartDefinition blue = corals.addOrReplaceChild("blue_coral", CubeListBuilder.create(), PartPose.offset(-14.0F, 0.0F, 5.5F));
        leaf = CubeListBuilder.create().texOffs(0, 102).addBox(-3.5F, -5.5F, 0.0F, 5.0F, 10.0F, 0.0F);
        blue.addOrReplaceChild("second", leaf, PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, QUARTER, 0.0F));
        blue.addOrReplaceChild("first", leaf, PartPose.rotation(0.0F, -QUARTER, 0.0F));
        PartDefinition red = corals.addOrReplaceChild("red_coral", CubeListBuilder.create(), PartPose.ZERO);
        red.addOrReplaceChild("second", CubeListBuilder.create().texOffs(0, 112).addBox(-2.5F, -5.5F, 0.0F, 4.0F, 10.0F, 0.0F), PartPose.offsetAndRotation(-0.5F, -1.0F, 1.5F, 0.0F, -0.829F, 0.0F));
        red.addOrReplaceChild("first", CubeListBuilder.create().texOffs(0, 112).addBox(-4.5F, -5.5F, 0.0F, 6.0F, 10.0F, 0.0F), PartPose.rotation(0.0F, QUARTER, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    /** One stroke a second: the mouth opens while the body stretches, then both snap back. */
    @Override
    public void setupAnim(T nautilus, float walk, float speed, float age, float yaw, float pitch) {
        Parts.reset(this.root);
        this.body.yRot = MathHelper.clamp(yaw, -10.0F, 10.0F) * Later.DEG_TO_RAD;
        this.body.xRot = MathHelper.clamp(pitch, -10.0F, 10.0F) * Later.DEG_TO_RAD;
        float time = (walk + age / 5.0F) * 0.1F % 1.0F;
        float strength = Math.min((speed + 0.2F) * 3.0F, 1.0F);
        float open = time < 0.5F ? time * 2.0F : Math.max(0.0F, 3.0F - 4.0F * time);
        Parts.of(this.body).onetwentyone$grow(0.0F, 0.0F, strength * stretch(time, 0.2F));
        float mouth = strength * stretch(time, 0.4F);
        Parts.of(this.upperMouth).onetwentyone$grow(0.0F, 0.0F, mouth);
        Parts.of(this.lowerMouth).onetwentyone$grow(0.0F, 0.0F, mouth);
        this.upperMouth.xRot += strength * open * 30.0F * Later.DEG_TO_RAD;
        this.lowerMouth.xRot -= strength * open * 30.0F * Later.DEG_TO_RAD;
        Parts.of(this.innerMouth).onetwentyone$grow(-strength * open * 0.2F, 0.0F, 0.0F);
        Parts.of(this.innerMouth).onetwentyone$grow(0.0F, -strength * open * 0.2F, 0.0F);
        Parts.of(this.innerMouth).onetwentyone$grow(0.0F, 0.0F, strength * stretch(time, 0.0F));
        ModelPart corals = Parts.of(this.shell).onetwentyone$getChildOrNull("corals");
        if (corals != null) {
            corals.visible = nautilus.getArmor().isEmpty();
        }
    }

    /** Up to {@code most} at half the stroke, down to -0.1 at three quarters, and back. */
    private static float stretch(float time, float most) {
        if (time < 0.5F) {
            return MathHelper.lerp(time * 2.0F, 0.0F, most);
        }
        return time < 0.75F ? MathHelper.lerp(time * 4.0F - 2.0F, most, -0.1F) : Math.min(0.0F, MathHelper.lerp(time * 8.0F - 6.0F, -0.1F, 0.0F));
    }
}
