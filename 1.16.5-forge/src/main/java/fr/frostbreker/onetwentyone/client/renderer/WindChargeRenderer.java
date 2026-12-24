package fr.frostbreker.onetwentyone.client.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.model.WindChargeModel;
import fr.frostbreker.onetwentyone.compat.model.EntityRendererProvider;
import fr.frostbreker.onetwentyone.entity.AbstractWindCharge;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ResourceLocation;

public class WindChargeRenderer extends EntityRenderer<AbstractWindCharge> {
    private static final ResourceLocation TEXTURE = OneTwentyOneMod.id("textures/entity/projectiles/wind_charge.png");

    private final WindChargeModel model;

    public WindChargeRenderer(EntityRendererProvider.Context context) {
        super(context.getEntityRenderDispatcher());
        this.model = new WindChargeModel(context.bakeLayer(WindChargeModel.LAYER_LOCATION));
    }

    @Override
    public void render(AbstractWindCharge charge, float yaw, float partialTick, MatrixStack pose, IRenderTypeBuffer buffers, int light) {
        // The thrower does not see it right before their eyes.
        if (charge.tickCount < 2 && this.entityRenderDispatcher.camera.getEntity().distanceToSqr(charge) < 12.25D) {
            return;
        }
        float age = charge.tickCount + partialTick;
        float bright = WindRenderType.brightness(charge, light);
        this.model.setupAnim(charge, 0.0F, 0.0F, age, 0.0F, 0.0F);
        this.model.renderToBuffer(pose, buffers.getBuffer(WindRenderType.wind(TEXTURE, age * 0.03F % 1.0F)), light, OverlayTexture.NO_OVERLAY, bright, bright, bright, 1.0F);
        super.render(charge, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(AbstractWindCharge charge) {
        return TEXTURE;
    }
}
