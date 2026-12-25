package fr.frostbreker.onetwentyone.client.renderer;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.Draw;
import fr.frostbreker.onetwentyone.client.model.WindChargeModel;
import fr.frostbreker.onetwentyone.entity.AbstractWindCharge;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

public class WindChargeRenderer extends Render<AbstractWindCharge> {
    private static final ResourceLocation TEXTURE = OneTwentyOneMod.id("textures/entity/projectiles/wind_charge.png");
    private static final float SCALE = 0.0625F;
    private final WindChargeModel model = new WindChargeModel(WindChargeModel.createBodyLayer().bakeRoot());

    public WindChargeRenderer(RenderManager manager) {
        super(manager);
    }

    @Override
    public void doRender(AbstractWindCharge charge, double x, double y, double z, float yaw, float partialTick) {
        // The thrower does not see it right before their eyes.
        if (charge.ticksExisted < 2 && this.renderManager.renderViewEntity != null && this.renderManager.renderViewEntity.getDistanceSq(charge) < 12.25D) {
            return;
        }
        float age = charge.ticksExisted + partialTick;
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.model.setupAnim(charge, 0.0F, 0.0F, age, 0.0F, 0.0F);
        Draw.wind(TEXTURE, age * 0.03F % 1.0F, () -> this.model.root().render(SCALE));
        GlStateManager.popMatrix();
        super.doRender(charge, x, y, z, yaw, partialTick);
    }

    @Override
    protected ResourceLocation getEntityTexture(AbstractWindCharge charge) {
        return TEXTURE;
    }
}
