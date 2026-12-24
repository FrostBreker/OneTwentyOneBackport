package fr.frostbreker.onetwentyone.client.model;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.model.Parts;
import fr.frostbreker.onetwentyone.compat.model.CubeListBuilder;
import fr.frostbreker.onetwentyone.compat.model.HierarchicalModel;
import fr.frostbreker.onetwentyone.compat.model.LayerDefinition;
import fr.frostbreker.onetwentyone.compat.model.MeshDefinition;
import fr.frostbreker.onetwentyone.compat.model.ModelLayerLocation;
import fr.frostbreker.onetwentyone.compat.model.ModelPart;
import fr.frostbreker.onetwentyone.compat.model.PartDefinition;
import fr.frostbreker.onetwentyone.compat.model.PartPose;
import fr.frostbreker.onetwentyone.entity.AnimationState;
import fr.frostbreker.onetwentyone.entity.BreezeEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.math.MathHelper;

import java.util.Map;

/** The Breeze of 1.21: a head, three rods and a body of wind in three storeys. The wind has a texture and a layer of its own. */
public class BreezeModel extends HierarchicalModel<BreezeEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(OneTwentyOneMod.id("breeze"), "main");
    public static final ModelLayerLocation WIND_LAYER_LOCATION = new ModelLayerLocation(OneTwentyOneMod.id("breeze"), "wind");
    private static final Map<String, EntityAnimation> ANIMATIONS = EntityAnimation.load("breeze");

    public final ModelPart head;
    public final ModelPart eyes;
    public final ModelPart rods;
    public final ModelPart wind;
    private final ModelPart root;
    private final ModelPart windBottom;
    private final ModelPart windMid;
    private final ModelPart windTop;

    public BreezeModel(ModelPart root) {
        super(RenderType::entityTranslucent);
        this.root = root;
        this.wind = root.getChild("wind_body");
        this.windBottom = this.wind.getChild("wind_bottom");
        this.windMid = this.windBottom.getChild("wind_mid");
        this.windTop = this.windMid.getChild("wind_top");
        this.head = root.getChild("body").getChild("head");
        this.eyes = this.head.getChild("eyes");
        this.rods = root.getChild("body").getChild("rods");
    }

    public static LayerDefinition createBodyLayer() {
        return createLayer(32, 32);
    }

    public static LayerDefinition createWindLayer() {
        return createLayer(128, 128);
    }

    private static LayerDefinition createLayer(int width, int height) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition rods = body.addOrReplaceChild("rods", CubeListBuilder.create(), PartPose.offset(0.0F, 8.0F, 0.0F));
        CubeListBuilder rod = CubeListBuilder.create().texOffs(0, 17).addBox(-1.0F, 0.0F, -3.0F, 2.0F, 8.0F, 2.0F);
        rods.addOrReplaceChild("rod_1", rod, PartPose.offsetAndRotation(2.5981F, -3.0F, 1.5F, -2.7489F, -1.0472F, 3.1416F));
        rods.addOrReplaceChild("rod_2", rod, PartPose.offsetAndRotation(-2.5981F, -3.0F, 1.5F, -2.7489F, 1.0472F, 3.1416F));
        rods.addOrReplaceChild("rod_3", rod, PartPose.offsetAndRotation(0.0F, -3.0F, -3.0F, 0.3927F, 0.0F, 0.0F));
        CubeListBuilder face = CubeListBuilder.create()
                .texOffs(4, 24).addBox(-5.0F, -5.0F, -4.2F, 10.0F, 3.0F, 4.0F)
                .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F);
        PartDefinition head = body.addOrReplaceChild("head", face, PartPose.offset(0.0F, 4.0F, 0.0F));
        head.addOrReplaceChild("eyes", face, PartPose.ZERO);

        PartDefinition wind = root.addOrReplaceChild("wind_body", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition bottom = wind.addOrReplaceChild("wind_bottom",
                CubeListBuilder.create().texOffs(1, 83).addBox(-2.5F, -7.0F, -2.5F, 5.0F, 7.0F, 5.0F), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition mid = bottom.addOrReplaceChild("wind_mid", CubeListBuilder.create()
                .texOffs(74, 28).addBox(-6.0F, -6.0F, -6.0F, 12.0F, 6.0F, 12.0F)
                .texOffs(78, 32).addBox(-4.0F, -6.0F, -4.0F, 8.0F, 6.0F, 8.0F)
                .texOffs(49, 71).addBox(-2.5F, -6.0F, -2.5F, 5.0F, 6.0F, 5.0F), PartPose.offset(0.0F, -7.0F, 0.0F));
        mid.addOrReplaceChild("wind_top", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-9.0F, -8.0F, -9.0F, 18.0F, 8.0F, 18.0F)
                .texOffs(6, 6).addBox(-6.0F, -8.0F, -6.0F, 12.0F, 8.0F, 12.0F)
                .texOffs(105, 57).addBox(-2.5F, -8.0F, -2.5F, 5.0F, 8.0F, 5.0F), PartPose.offset(0.0F, -6.0F, 0.0F));
        return LayerDefinition.create(mesh, width, height);
    }

    /** Shows only these parts of the model. */
    public BreezeModel show(ModelPart... parts) {
        this.head.visible = false;
        this.eyes.visible = false;
        this.rods.visible = false;
        this.wind.visible = false;
        for (ModelPart part : parts) {
            part.visible = true;
        }
        return this;
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(BreezeEntity breeze, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        Parts.reset(this.root);
        float turn = age * (float) Math.PI * -0.1F;
        this.windTop.x = MathHelper.cos(turn) * 0.6F;
        this.windTop.z = MathHelper.sin(turn) * 0.6F;
        this.windMid.x = MathHelper.sin(turn) * 0.4F;
        this.windMid.z = MathHelper.cos(turn) * 0.8F;
        this.windBottom.x = MathHelper.cos(turn) * -0.25F;
        this.windBottom.z = MathHelper.sin(turn) * -0.25F;
        this.head.y = 4.0F + MathHelper.cos(turn) / 4.0F;
        this.rods.yRot = -turn;
        this.play(breeze.shoot, "shoot", age);
        this.play(breeze.slide, "slide", age);
        this.play(breeze.slideBack, "slide_back", age);
        this.play(breeze.longJump, "jump", age);
    }

    private void play(AnimationState state, String name, float age) {
        state.updateTime(age, 1.0F);
        state.ifStarted(running -> ANIMATIONS.get(name).apply(part -> Parts.find(this.root, part), running.getAccumulatedTime(), 1.0F));
    }
}
