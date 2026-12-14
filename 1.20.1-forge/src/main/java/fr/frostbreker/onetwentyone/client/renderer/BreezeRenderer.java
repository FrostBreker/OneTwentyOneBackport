package fr.frostbreker.onetwentyone.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.model.BreezeModel;
import fr.frostbreker.onetwentyone.entity.BreezeEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class BreezeRenderer extends MobRenderer<BreezeEntity, BreezeModel> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/entity/breeze/breeze.png");
    private static final ResourceLocation WIND_TEXTURE = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/entity/breeze/breeze_wind.png");

    public BreezeRenderer(EntityRendererProvider.Context context) {
        super(context, new BreezeModel(context.bakeLayer(BreezeModel.LAYER_LOCATION)), 0.5F);
        BreezeModel windModel = new BreezeModel(context.bakeLayer(BreezeModel.WIND_LAYER_LOCATION));
        this.addLayer(new RenderLayer<>(this) {
            @Override
            public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, BreezeEntity entity,
                               float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                               float netHeadYaw, float headPitch) {
                float uOffset = (entity.tickCount + partialTicks) * 0.03F;
                VertexConsumer consumer = buffer.getBuffer(RenderType.energySwirl(WIND_TEXTURE, uOffset % 1.0F, 0.0F));
                windModel.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
                windModel.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 0.85F);
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(BreezeEntity entity) {
        return TEXTURE;
    }
}
