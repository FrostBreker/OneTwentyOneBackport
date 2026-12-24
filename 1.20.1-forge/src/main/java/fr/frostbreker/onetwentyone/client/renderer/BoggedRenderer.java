package fr.frostbreker.onetwentyone.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.model.BoggedModel;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.AbstractSkeleton;

public class BoggedRenderer extends SkeletonRenderer {
    private static final ResourceLocation TEXTURE = OneTwentyOneMod.id("textures/entity/skeleton/bogged.png");
    private static final ResourceLocation CLOTHES = OneTwentyOneMod.id("textures/entity/skeleton/bogged_overlay.png");

    public BoggedRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new BoggedModel(context.bakeLayer(BoggedModel.LAYER_LOCATION));
        SkeletonModel<AbstractSkeleton> clothes = new SkeletonModel<>(context.bakeLayer(ModelLayers.STRAY_OUTER_LAYER));
        this.addLayer(new RenderLayer<>(this) {
            @Override
            public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractSkeleton skeleton, float limbSwing, float limbSwingAmount,
                               float partialTick, float age, float headYaw, float headPitch) {
                coloredCutoutModelCopyLayerRender(this.getParentModel(), clothes, CLOTHES, pose, buffers, light, skeleton, limbSwing, limbSwingAmount,
                        age, headYaw, headPitch, partialTick, 1.0F, 1.0F, 1.0F);
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(AbstractSkeleton skeleton) {
        return TEXTURE;
    }
}
