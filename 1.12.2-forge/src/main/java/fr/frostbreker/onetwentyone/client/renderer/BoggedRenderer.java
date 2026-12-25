package fr.frostbreker.onetwentyone.client.renderer;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.SimpleLayer;
import fr.frostbreker.onetwentyone.client.model.BoggedModel;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelSkeleton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderSkeleton;
import net.minecraft.client.renderer.entity.layers.LayerCustomHead;
import net.minecraft.entity.monster.AbstractSkeleton;
import net.minecraft.util.ResourceLocation;

public class BoggedRenderer extends RenderSkeleton {
    private static final ResourceLocation TEXTURE = OneTwentyOneMod.id("textures/entity/skeleton/bogged.png");
    private static final ResourceLocation CLOTHES = OneTwentyOneMod.id("textures/entity/skeleton/bogged_overlay.png");

    public BoggedRenderer(RenderManager manager) {
        super(manager);
        ModelBiped model = new BoggedModel(BoggedModel.createBodyLayer().bakeRoot());
        this.mainModel = model;
        // The layer of the game holds the head of the model that it was made with.
        this.layerRenderers.removeIf(layer -> (Object) layer instanceof LayerCustomHead);
        this.addLayer(new LayerCustomHead(model.bipedHead));
        ModelSkeleton clothes = new ModelSkeleton(0.25F, true);
        this.addLayer(new SimpleLayer<AbstractSkeleton>((skeleton, limbSwing, limbSwingAmount, partialTick, age, headYaw, headPitch, scale) -> {
            clothes.setModelAttributes(this.getMainModel());
            clothes.setLivingAnimations(skeleton, limbSwing, limbSwingAmount, partialTick);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            this.bindTexture(CLOTHES);
            clothes.render(skeleton, limbSwing, limbSwingAmount, age, headYaw, headPitch, scale);
        }, true));
    }

    @Override
    protected ResourceLocation getEntityTexture(AbstractSkeleton skeleton) {
        return TEXTURE;
    }
}
