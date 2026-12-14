package fr.frostbreker.onetwentyone.client.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.event.ModEvents;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.IEntityRenderer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.entity.model.WolfModel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.item.IDyeableArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ResourceLocation;

public class WolfArmorLayer extends LayerRenderer<WolfEntity, WolfModel<WolfEntity>> {
    private static final ResourceLocation ARMOR_TEX = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/entity/wolf/wolf_armor.png");
    private static final ResourceLocation OVERLAY_TEX = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/entity/wolf/wolf_armor_overlay.png");
    private static final ResourceLocation CRACK_LOW = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/entity/wolf/wolf_armor_crackiness_low.png");
    private static final ResourceLocation CRACK_MED = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/entity/wolf/wolf_armor_crackiness_medium.png");
    private static final ResourceLocation CRACK_HIGH = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/entity/wolf/wolf_armor_crackiness_high.png");

    private final WolfModel<WolfEntity> model = new WolfModel<>();

    public WolfArmorLayer(IEntityRenderer<WolfEntity, WolfModel<WolfEntity>> parent) {
        super(parent);
    }

    @Override
    public void render(MatrixStack poseStack, IRenderTypeBuffer buffer, int packedLight, WolfEntity wolf,
                       float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        CompoundNBT data = wolf.getPersistentData();
        if (!data.contains(ModEvents.WOLF_ARMOR_TAG)) return;
        ItemStack armor = ItemStack.of(data.getCompound(ModEvents.WOLF_ARMOR_TAG));
        if (armor.isEmpty()) return;

        this.getParentModel().copyPropertiesTo(this.model);
        this.model.prepareMobModel(wolf, limbSwing, limbSwingAmount, partialTicks);
        this.model.setupAnim(wolf, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        poseStack.pushPose();
        poseStack.scale(1.04F, 1.04F, 1.04F);

        IVertexBuilder base = buffer.getBuffer(RenderType.entityCutoutNoCull(ARMOR_TEX));
        this.model.renderToBuffer(poseStack, base, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);

        if (armor.getItem() instanceof IDyeableArmorItem) {
            IDyeableArmorItem dyeable = (IDyeableArmorItem) armor.getItem();
            if (dyeable.hasCustomColor(armor)) {
                int color = dyeable.getColor(armor);
                IVertexBuilder dye = buffer.getBuffer(RenderType.entityCutoutNoCull(OVERLAY_TEX));
                this.model.renderToBuffer(poseStack, dye, packedLight, OverlayTexture.NO_OVERLAY,
                        ((color >> 16) & 255) / 255.0F, ((color >> 8) & 255) / 255.0F, (color & 255) / 255.0F, 1.0F);
            }
        }

        if (armor.isDamaged() && armor.getMaxDamage() > 0) {
            float rem = 1.0F - ((float) armor.getDamageValue() / (float) armor.getMaxDamage());
            ResourceLocation crack = rem <= 0.25F ? CRACK_HIGH : (rem <= 0.50F ? CRACK_MED : (rem <= 0.75F ? CRACK_LOW : null));
            if (crack != null) {
                IVertexBuilder c = buffer.getBuffer(RenderType.entityTranslucent(crack));
                this.model.renderToBuffer(poseStack, c, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            }
        }
        poseStack.popPose();
    }
}
