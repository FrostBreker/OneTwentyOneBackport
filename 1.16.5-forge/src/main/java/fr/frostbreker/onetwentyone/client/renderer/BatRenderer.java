package fr.frostbreker.onetwentyone.client.renderer;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.model.BatModel;
import fr.frostbreker.onetwentyone.compat.model.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.entity.passive.BatEntity;
import net.minecraft.util.ResourceLocation;

/** The look that bats have since 1.20.3. */
public class BatRenderer extends MobRenderer<BatEntity, BatModel> {
    private static final ResourceLocation TEXTURE = OneTwentyOneMod.id("textures/entity/bat.png");

    public BatRenderer(EntityRendererProvider.Context context) {
        super(context.getEntityRenderDispatcher(), new BatModel(context.bakeLayer(BatModel.LAYER_LOCATION)), 0.25F);
    }

    @Override
    public ResourceLocation getTextureLocation(BatEntity bat) {
        return TEXTURE;
    }
}
