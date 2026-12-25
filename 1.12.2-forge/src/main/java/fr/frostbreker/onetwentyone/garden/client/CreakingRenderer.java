package fr.frostbreker.onetwentyone.garden.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.Draw;
import fr.frostbreker.onetwentyone.client.SimpleLayer;
import fr.frostbreker.onetwentyone.garden.Creaking;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class CreakingRenderer extends RenderLiving<Creaking> {
    private static final ResourceLocation TEXTURE = OneTwentyOneMod.id("textures/entity/creaking/creaking.png");
    private static final ResourceLocation EYES = OneTwentyOneMod.id("textures/entity/creaking/creaking_eyes.png");

    public CreakingRenderer(RenderManager manager) {
        super(manager, new CreakingModel(CreakingModel.createLayer().bakeRoot()), 0.6F);
        this.addLayer(new SimpleLayer<Creaking>((creaking, limbSwing, limbSwingAmount, partialTick, age, headYaw, headPitch, scale) -> {
            if (creaking.hasGlowingEyes() && !creaking.isInvisible()) {
                this.bindTexture(EYES);
                Draw.bright(() -> Draw.translucent(() -> this.mainModel.render(creaking, limbSwing, limbSwingAmount, age, headYaw, headPitch, scale)));
            }
        }));
    }

    @Override
    protected ResourceLocation getEntityTexture(Creaking creaking) {
        return TEXTURE;
    }

    /** A creaking that falls into pieces stays upright and does not turn red. */
    @Override
    public void doRender(Creaking creaking, double x, double y, double z, float yaw, float partialTick) {
        int deathTime = creaking.deathTime;
        int hurtTime = creaking.hurtTime;
        if (creaking.isTearingDown()) {
            creaking.deathTime = 0;
            creaking.hurtTime = 0;
        }
        super.doRender(creaking, x, y, z, yaw, partialTick);
        creaking.deathTime = deathTime;
        creaking.hurtTime = hurtTime;
    }
}
