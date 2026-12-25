package fr.frostbreker.onetwentyone.client.renderer;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.Draw;
import fr.frostbreker.onetwentyone.client.SimpleLayer;
import fr.frostbreker.onetwentyone.client.model.BreezeModel;
import fr.frostbreker.onetwentyone.entity.BreezeEntity;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

public class BreezeRenderer extends RenderLiving<BreezeEntity> {
    private static final ResourceLocation TEXTURE = OneTwentyOneMod.id("textures/entity/breeze/breeze.png");
    private static final ResourceLocation WIND = OneTwentyOneMod.id("textures/entity/breeze/breeze_wind.png");
    private static final ResourceLocation EYES = OneTwentyOneMod.id("textures/entity/breeze/breeze_eyes.png");
    private final BreezeModel body;

    public BreezeRenderer(RenderManager manager) {
        super(manager, new BreezeModel(BreezeModel.createBodyLayer().bakeRoot()), 0.5F);
        this.body = (BreezeModel) this.mainModel;
        BreezeModel wind = new BreezeModel(BreezeModel.createWindLayer().bakeRoot());
        this.addLayer(new SimpleLayer<BreezeEntity>((breeze, limbSwing, limbSwingAmount, partialTick, age, headYaw, headPitch, scale) -> {
            wind.show(wind.wind);
            Draw.wind(WIND, (breeze.ticksExisted + partialTick) * 0.02F % 1.0F, () -> wind.render(breeze, limbSwing, limbSwingAmount, age, headYaw, headPitch, scale));
        }));
        this.addLayer(new SimpleLayer<BreezeEntity>((breeze, limbSwing, limbSwingAmount, partialTick, age, headYaw, headPitch, scale) -> {
            this.body.show(this.body.head, this.body.eyes);
            this.bindTexture(EYES);
            Draw.bright(() -> Draw.translucent(() -> this.body.root().render(scale)));
        }));
    }

    @Override
    public void doRender(BreezeEntity breeze, double x, double y, double z, float yaw, float partialTick) {
        this.body.show(this.body.head, this.body.rods);
        super.doRender(breeze, x, y, z, yaw, partialTick);
    }

    @Override
    protected ResourceLocation getEntityTexture(BreezeEntity breeze) {
        return TEXTURE;
    }
}
