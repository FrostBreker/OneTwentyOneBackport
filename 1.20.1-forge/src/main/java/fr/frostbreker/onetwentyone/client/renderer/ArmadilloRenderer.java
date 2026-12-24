package fr.frostbreker.onetwentyone.client.renderer;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.model.ArmadilloModel;
import fr.frostbreker.onetwentyone.entity.ArmadilloEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ArmadilloRenderer extends MobRenderer<ArmadilloEntity, ArmadilloModel> {
    private static final ResourceLocation TEXTURE = OneTwentyOneMod.id("textures/entity/armadillo.png");

    public ArmadilloRenderer(EntityRendererProvider.Context context) {
        super(context, new ArmadilloModel(context.bakeLayer(ArmadilloModel.LAYER_LOCATION)), 0.4F);
    }

    @Override
    public ResourceLocation getTextureLocation(ArmadilloEntity armadillo) {
        return TEXTURE;
    }
}
