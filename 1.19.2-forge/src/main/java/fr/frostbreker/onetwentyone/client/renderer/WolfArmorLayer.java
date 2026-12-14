package fr.frostbreker.onetwentyone.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.event.ModEvents;
import net.minecraft.client.model.WolfModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.ItemStack;

/**
 * 3D Wolf Armor render layer: renders base armor, optional dye tint overlay, and durability crackiness stages.
 */
public class WolfArmorLayer extends RenderLayer<Wolf, WolfModel<Wolf>> {
    private static final ResourceLocation ARMOR_TEX = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/entity/wolf/wolf_armor.png");
    private static final ResourceLocation OVERLAY_TEX = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/entity/wolf/wolf_armor_overlay.png");
    private static final ResourceLocation CRACK_LOW = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/entity/wolf/wolf_armor_crackiness_low.png");
    private static final ResourceLocation CRACK_MED = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/entity/wolf/wolf_armor_crackiness_medium.png");
    private static final ResourceLocation CRACK_HIGH = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/entity/wolf/wolf_armor_crackiness_high.png");

    private final WolfModel<Wolf> model;

    public WolfArmorLayer(RenderLayerParent<Wolf, WolfModel<Wolf>> parent, EntityModelSet modelSet) {
        super(parent);
        this.model = new WolfModel<>(modelSet.bakeLayer(ModelLayers.WOLF));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Wolf wolf,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        CompoundTag data = wolf.getPersistentData();
        if (!data.contains(ModEvents.WOLF_ARMOR_TAG)) {
            return;
        }
        ItemStack armor = ItemStack.of(data.getCompound(ModEvents.WOLF_ARMOR_TAG));
        if (armor.isEmpty()) {
            return;
        }

        this.getParentModel().copyPropertiesTo(this.model);
        this.model.prepareMobModel(wolf, limbSwing, limbSwingAmount, partialTicks);
        this.model.setupAnim(wolf, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        poseStack.pushPose();
        poseStack.scale(1.04F, 1.04F, 1.04F);

        // Base armor
        VertexConsumer baseConsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(ARMOR_TEX));
        this.model.renderToBuffer(poseStack, baseConsumer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);

        // Dyed overlay if dyed
        if (armor.getItem() instanceof DyeableLeatherItem dyeable && dyeable.hasCustomColor(armor)) {
            int color = dyeable.getColor(armor);
            float r = ((color >> 16) & 255) / 255.0F;
            float g = ((color >> 8) & 255) / 255.0F;
            float b = (color & 255) / 255.0F;
            VertexConsumer dyeConsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(OVERLAY_TEX));
            this.model.renderToBuffer(poseStack, dyeConsumer, packedLight, OverlayTexture.NO_OVERLAY, r, g, b, 1.0F);
        }

        // Crackiness stage based on remaining durability
        if (armor.isDamaged() && armor.getMaxDamage() > 0) {
            float remainingRatio = 1.0F - ((float) armor.getDamageValue() / (float) armor.getMaxDamage());
            ResourceLocation crackTex = null;
            if (remainingRatio <= 0.25F) {
                crackTex = CRACK_HIGH;
            } else if (remainingRatio <= 0.50F) {
                crackTex = CRACK_MED;
            } else if (remainingRatio <= 0.75F) {
                crackTex = CRACK_LOW;
            }
            if (crackTex != null) {
                VertexConsumer crackConsumer = buffer.getBuffer(RenderType.entityTranslucent(crackTex));
                this.model.renderToBuffer(poseStack, crackConsumer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            }
        }

        poseStack.popPose();
    }
}
