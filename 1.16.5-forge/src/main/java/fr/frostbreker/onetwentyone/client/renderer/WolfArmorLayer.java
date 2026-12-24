package fr.frostbreker.onetwentyone.client.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.compat.model.CubeDeformation;
import fr.frostbreker.onetwentyone.compat.model.CubeListBuilder;
import fr.frostbreker.onetwentyone.compat.model.EntityModelSet;
import fr.frostbreker.onetwentyone.compat.model.LayerDefinition;
import fr.frostbreker.onetwentyone.compat.model.LayerModels;
import fr.frostbreker.onetwentyone.compat.model.MeshDefinition;
import fr.frostbreker.onetwentyone.compat.model.ModelLayerLocation;
import fr.frostbreker.onetwentyone.compat.model.PartDefinition;
import fr.frostbreker.onetwentyone.compat.model.PartPose;
import fr.frostbreker.onetwentyone.wolf.WolfExtras;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.IEntityRenderer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.entity.model.WolfModel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.item.IDyeableArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** The armor on a wolf, its dyed parts and its cracks. */
public class WolfArmorLayer extends LayerRenderer<WolfEntity, WolfModel<WolfEntity>> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(OneTwentyOneMod.id("wolf"), "armor");
    private static final ResourceLocation ARMOR = OneTwentyOneMod.id("textures/entity/wolf/wolf_armor.png");
    private static final ResourceLocation DYED = OneTwentyOneMod.id("textures/entity/wolf/wolf_armor_overlay.png");
    private static final ResourceLocation[] CRACKS = {
            null,
            OneTwentyOneMod.id("textures/entity/wolf/wolf_armor_crackiness_low.png"),
            OneTwentyOneMod.id("textures/entity/wolf/wolf_armor_crackiness_medium.png"),
            OneTwentyOneMod.id("textures/entity/wolf/wolf_armor_crackiness_high.png")
    };

    private final WolfModel<WolfEntity> model;

    public WolfArmorLayer(IEntityRenderer<WolfEntity, WolfModel<WolfEntity>> parent, EntityModelSet models) {
        super(parent);
        this.model = LayerModels.wolf(models.bakeLayer(LAYER_LOCATION));
    }

    /** The boxes of the wolf, each 0.2 pixels bigger on every side. */
    public static LayerDefinition createLayer() {
        CubeDeformation bigger = new CubeDeformation(0.2F);
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(-1.0F, 13.5F, -7.0F))
                .addOrReplaceChild("real_head", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2.0F, -3.0F, -2.0F, 6.0F, 6.0F, 4.0F, bigger)
                        .texOffs(16, 14).addBox(-2.0F, -5.0F, 0.0F, 2.0F, 2.0F, 1.0F, bigger)
                        .texOffs(16, 14).addBox(2.0F, -5.0F, 0.0F, 2.0F, 2.0F, 1.0F, bigger)
                        .texOffs(0, 10).addBox(-0.5F, -0.001F, -5.0F, 3.0F, 3.0F, 4.0F, bigger), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(18, 14).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 9.0F, 6.0F, bigger),
                PartPose.offsetAndRotation(0.0F, 14.0F, 2.0F, (float) Math.PI / 2.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("upper_body", CubeListBuilder.create().texOffs(21, 0).addBox(-3.0F, -3.0F, -3.0F, 8.0F, 6.0F, 7.0F, bigger),
                PartPose.offsetAndRotation(-1.0F, 14.0F, -3.0F, (float) Math.PI / 2.0F, 0.0F, 0.0F));
        CubeListBuilder leg = CubeListBuilder.create().texOffs(0, 18).addBox(0.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, bigger);
        root.addOrReplaceChild("right_hind_leg", leg, PartPose.offset(-2.5F, 16.0F, 7.0F));
        root.addOrReplaceChild("left_hind_leg", leg, PartPose.offset(0.5F, 16.0F, 7.0F));
        root.addOrReplaceChild("right_front_leg", leg, PartPose.offset(-2.5F, 16.0F, -4.0F));
        root.addOrReplaceChild("left_front_leg", leg, PartPose.offset(0.5F, 16.0F, -4.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create(), PartPose.offsetAndRotation(-1.0F, 12.0F, 8.0F, (float) Math.PI / 5.0F, 0.0F, 0.0F))
                .addOrReplaceChild("real_tail", CubeListBuilder.create().texOffs(9, 18).addBox(0.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, bigger), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void render(MatrixStack pose, IRenderTypeBuffer buffers, int light, WolfEntity wolf, float limbSwing, float limbSwingAmount, float partialTick,
                       float age, float headYaw, float headPitch) {
        if (!WolfExtras.hasArmor(wolf)) {
            return;
        }
        ItemStack armor = WolfExtras.armor(wolf);
        this.getParentModel().copyPropertiesTo(this.model);
        this.model.prepareMobModel(wolf, limbSwing, limbSwingAmount, partialTick);
        this.model.setupAnim(wolf, limbSwing, limbSwingAmount, age, headYaw, headPitch);
        this.model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(ARMOR)), light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        if (armor.getItem() instanceof IDyeableArmorItem dyeable && dyeable.hasCustomColor(armor)) {
            int color = dyeable.getColor(armor);
            this.model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(DYED)), light, OverlayTexture.NO_OVERLAY,
                    (color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F, 1.0F);
        }
        int cracks = WolfExtras.cracks(armor);
        if (cracks > 0) {
            this.model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(CRACKS[cracks])), light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
