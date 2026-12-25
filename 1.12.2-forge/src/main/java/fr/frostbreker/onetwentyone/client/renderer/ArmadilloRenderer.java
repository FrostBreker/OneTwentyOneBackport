package fr.frostbreker.onetwentyone.client.renderer;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.model.ArmadilloModel;
import fr.frostbreker.onetwentyone.entity.ArmadilloEntity;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

public class ArmadilloRenderer extends RenderLiving<ArmadilloEntity> {
    private static final ResourceLocation TEXTURE = OneTwentyOneMod.id("textures/entity/armadillo.png");

    public ArmadilloRenderer(RenderManager manager) {
        super(manager, new ArmadilloModel(ArmadilloModel.createBodyLayer().bakeRoot()), 0.4F);
    }

    @Override
    protected ResourceLocation getEntityTexture(ArmadilloEntity armadillo) {
        return TEXTURE;
    }
}
