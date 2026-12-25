package fr.frostbreker.onetwentyone.ghast.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.SimpleLayer;
import fr.frostbreker.onetwentyone.compat.model.CubeDeformation;
import fr.frostbreker.onetwentyone.ghast.HappyGhast;
import fr.frostbreker.onetwentyone.ghast.HarnessItem;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class HappyGhastRenderer extends RenderLiving<HappyGhast> {
    private static final ResourceLocation TEXTURE = OneTwentyOneMod.id("textures/entity/ghast/happy_ghast.png");
    private static final ResourceLocation BABY_TEXTURE = OneTwentyOneMod.id("textures/entity/ghast/happy_ghast_baby.png");
    private static final ResourceLocation ROPES = OneTwentyOneMod.id("textures/entity/ghast/happy_ghast_ropes.png");
    private static final float SCALE = 4.0F;
    private final HappyGhastModel adult;
    private final HappyGhastModel baby;

    public HappyGhastRenderer(RenderManager manager) {
        super(manager, new HappyGhastModel(false, CubeDeformation.NONE), 2.0F);
        this.adult = (HappyGhastModel) this.mainModel;
        this.baby = new HappyGhastModel(true, CubeDeformation.NONE);
        HarnessModel harness = new HarnessModel();
        HappyGhastModel ropes = new HappyGhastModel(false, HappyGhastModel.ROPES);
        HappyGhastModel babyRopes = new HappyGhastModel(true, HappyGhastModel.ROPES);
        this.addLayer(new SimpleLayer<HappyGhast>((ghast, limbSwing, limbSwingAmount, partialTick, age, headYaw, headPitch, scale) -> {
            if (ghast.getHarness().getItem() instanceof HarnessItem item) {
                this.bindTexture(texture(item.getColor()));
                harness.render(ghast, 0.0F, 0.0F, age, 0.0F, 0.0F, scale);
                if (ghast.holdsRopes()) {
                    this.bindTexture(ROPES);
                    (ghast.isChild() ? babyRopes : ropes).render(ghast, 0.0F, 0.0F, age, 0.0F, 0.0F, scale);
                }
            }
        }));
    }

    private static ResourceLocation texture(EnumDyeColor color) {
        return OneTwentyOneMod.id("textures/entity/equipment/happy_ghast_body/" + Later.nameOf(color) + "_harness.png");
    }

    @Override
    public void doRender(HappyGhast ghast, double x, double y, double z, float yaw, float partialTick) {
        this.mainModel = ghast.isChild() ? this.baby : this.adult;
        this.shadowSize = 2.0F * ghast.getScale();
        super.doRender(ghast, x, y, z, yaw, partialTick);
    }

    @Override
    protected void preRenderCallback(HappyGhast ghast, float partialTick) {
        float scale = SCALE * ghast.getScale();
        GlStateManager.scale(scale, scale, scale);
    }

    @Override
    protected ResourceLocation getEntityTexture(HappyGhast ghast) {
        return ghast.isChild() ? BABY_TEXTURE : TEXTURE;
    }
}
