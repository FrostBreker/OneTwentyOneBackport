package fr.frostbreker.onetwentyone.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.entity.BoggedEntity;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.AbstractSkeleton;

public class BoggedRenderer extends SkeletonRenderer {
    private static final ResourceLocation BOGGED_TEXTURE = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/entity/skeleton/bogged.png");
    private static final ResourceLocation BOGGED_OVERLAY = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/entity/skeleton/bogged_overlay.png");

    public BoggedRenderer(EntityRendererProvider.Context context) {
        super(context);
        SkeletonModel<AbstractSkeleton> overlayModel = new SkeletonModel<>(context.bakeLayer(ModelLayers.STRAY_OUTER_LAYER));
        this.addLayer(new RenderLayer<>(this) {
            @Override
            public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, AbstractSkeleton entity,
                               float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks,
                               float netHeadYaw, float headPitch) {
                if (entity instanceof BoggedEntity bogged && bogged.isSheared()) {
                    return;
                }
                coloredCutoutModelCopyLayerRender(this.getParentModel(), overlayModel, BOGGED_OVERLAY,
                        poseStack, buffer, packedLight, entity, limbSwing, limbSwingAmount, ageInTicks,
                        netHeadYaw, headPitch, partialTicks, 1.0F, 1.0F, 1.0F);
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(AbstractSkeleton entity) {
        return BOGGED_TEXTURE;
    }
}
