package fr.frostbreker.onetwentyone.garden.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.compat.model.EntityRendererProvider;
import fr.frostbreker.onetwentyone.garden.Creaking;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.util.ResourceLocation;

public class CreakingRenderer extends MobRenderer<Creaking, CreakingModel> {
    private static final ResourceLocation TEXTURE = OneTwentyOneMod.id("textures/entity/creaking/creaking.png");
    private static final RenderType EYES = RenderType.eyes(OneTwentyOneMod.id("textures/entity/creaking/creaking_eyes.png"));

    public CreakingRenderer(EntityRendererProvider.Context context) {
        super(context.getEntityRenderDispatcher(), new CreakingModel(context.bakeLayer(CreakingModel.LAYER)), 0.6F);
        this.addLayer(new LayerRenderer<>(this) {
            @Override
            public void render(MatrixStack pose, IRenderTypeBuffer buffers, int light, Creaking creaking, float limbSwing, float limbSwingAmount,
                               float partialTick, float age, float headYaw, float headPitch) {
                if (creaking.hasGlowingEyes() && !creaking.isInvisible()) {
                    this.getParentModel().renderToBuffer(pose, buffers.getBuffer(EYES), light, LivingRenderer.getOverlayCoords(creaking, 0.0F), 1.0F, 1.0F, 1.0F, 1.0F);
                }
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(Creaking creaking) {
        return TEXTURE;
    }

    /** A creaking that falls into pieces stays upright and does not turn red. */
    @Override
    public void render(Creaking creaking, float yaw, float partialTick, MatrixStack pose, IRenderTypeBuffer buffers, int light) {
        int deathTime = creaking.deathTime;
        int hurtTime = creaking.hurtTime;
        if (creaking.isTearingDown()) {
            creaking.deathTime = 0;
            creaking.hurtTime = 0;
        }
        super.render(creaking, yaw, partialTick, pose, buffers, light);
        creaking.deathTime = deathTime;
        creaking.hurtTime = hurtTime;
    }
}
