package fr.frostbreker.onetwentyone.client.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.model.BoggedModel;
import fr.frostbreker.onetwentyone.compat.model.EntityRendererProvider;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.entity.model.SkeletonModel;
import net.minecraft.entity.monster.AbstractSkeletonEntity;
import net.minecraft.util.ResourceLocation;

public class BoggedRenderer extends SkeletonRenderer {
    private static final ResourceLocation TEXTURE = OneTwentyOneMod.id("textures/entity/skeleton/bogged.png");
    private static final ResourceLocation CLOTHES = OneTwentyOneMod.id("textures/entity/skeleton/bogged_overlay.png");

    public BoggedRenderer(EntityRendererProvider.Context context) {
        super(context.getEntityRenderDispatcher());
        this.model = new BoggedModel(context.bakeLayer(BoggedModel.LAYER_LOCATION));
        SkeletonModel<AbstractSkeletonEntity> clothes = new SkeletonModel<>(0.25F, true);
        this.addLayer(new LayerRenderer<>(this) {
            @Override
            public void render(MatrixStack pose, IRenderTypeBuffer buffers, int light, AbstractSkeletonEntity skeleton, float limbSwing, float limbSwingAmount,
                               float partialTick, float age, float headYaw, float headPitch) {
                coloredCutoutModelCopyLayerRender(this.getParentModel(), clothes, CLOTHES, pose, buffers, light, skeleton, limbSwing, limbSwingAmount,
                        age, headYaw, headPitch, partialTick, 1.0F, 1.0F, 1.0F);
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(AbstractSkeletonEntity skeleton) {
        return TEXTURE;
    }
}
