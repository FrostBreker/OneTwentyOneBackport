package fr.frostbreker.onetwentyone.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.model.BreezeModel;
import fr.frostbreker.onetwentyone.entity.BreezeEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class BreezeRenderer extends MobRenderer<BreezeEntity, BreezeModel> {
    private static final ResourceLocation TEXTURE = OneTwentyOneMod.id("textures/entity/breeze/breeze.png");
    private static final ResourceLocation WIND = OneTwentyOneMod.id("textures/entity/breeze/breeze_wind.png");
    private static final ResourceLocation EYES = OneTwentyOneMod.id("textures/entity/breeze/breeze_eyes.png");

    public BreezeRenderer(EntityRendererProvider.Context context) {
        super(context, new BreezeModel(context.bakeLayer(BreezeModel.LAYER_LOCATION)), 0.5F);
        BreezeModel windModel = new BreezeModel(context.bakeLayer(BreezeModel.WIND_LAYER_LOCATION));
        this.addLayer(new RenderLayer<>(this) {
            @Override
            public void render(PoseStack pose, MultiBufferSource buffers, int light, BreezeEntity breeze, float limbSwing, float limbSwingAmount,
                               float partialTick, float age, float headYaw, float headPitch) {
                float bright = WindRenderType.brightness(breeze, light);
                windModel.setupAnim(breeze, limbSwing, limbSwingAmount, age, headYaw, headPitch);
                windModel.show(windModel.wind).renderToBuffer(pose, buffers.getBuffer(WindRenderType.wind(WIND, (breeze.tickCount + partialTick) * 0.02F % 1.0F)),
                        light, OverlayTexture.NO_OVERLAY, bright, bright, bright, 1.0F);
            }
        });
        this.addLayer(new RenderLayer<>(this) {
            @Override
            public void render(PoseStack pose, MultiBufferSource buffers, int light, BreezeEntity breeze, float limbSwing, float limbSwingAmount,
                               float partialTick, float age, float headYaw, float headPitch) {
                BreezeModel body = this.getParentModel();
                body.show(body.head, body.eyes).renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(EYES)),
                        LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            }
        });
    }

    @Override
    public void render(BreezeEntity breeze, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        this.model.show(this.model.head, this.model.rods);
        super.render(breeze, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(BreezeEntity breeze) {
        return TEXTURE;
    }
}
