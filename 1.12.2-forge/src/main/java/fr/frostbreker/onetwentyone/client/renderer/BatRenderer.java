package fr.frostbreker.onetwentyone.client.renderer;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.model.BatModel;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** The look that bats have since 1.20.3. */
@SideOnly(Side.CLIENT)
public class BatRenderer extends RenderLiving<EntityBat> {
    private static final ResourceLocation TEXTURE = OneTwentyOneMod.id("textures/entity/bat.png");

    public BatRenderer(RenderManager manager) {
        super(manager, new BatModel(), 0.25F);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityBat bat) {
        return TEXTURE;
    }
}
