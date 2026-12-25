package fr.frostbreker.onetwentyone.spring.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.C;
import net.minecraft.client.model.ModelSheep2;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderSheep;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** The short wool on the skin of a colored sheep. It stays when the sheep is shorn. */
@SideOnly(Side.CLIENT)
class WoolUndercoatLayer implements LayerRenderer<EntitySheep> {
    private static final ResourceLocation TEXTURE = OneTwentyOneMod.id("textures/entity/sheep/sheep_wool_undercoat.png");
    private final RenderSheep parent;
    private final ModelSheep2 model = new ModelSheep2();

    WoolUndercoatLayer(RenderSheep parent) {
        this.parent = parent;
    }

    @Override
    public void doRenderLayer(EntitySheep sheep, float limbSwing, float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch, float scale) {
        boolean rainbow = sheep.hasCustomName() && "jeb_".equals(sheep.getCustomNameTag());
        if (sheep.isInvisible() || !rainbow && sheep.getFleeceColor() == EnumDyeColor.WHITE) {
            return;
        }
        float[] color = rainbow ? rainbow(sheep, partialTick) : EntitySheep.getDyeRgb(sheep.getFleeceColor());
        this.parent.bindTexture(TEXTURE);
        GlStateManager.color(color[0], color[1], color[2]);
        this.model.setModelAttributes(this.parent.getMainModel());
        this.model.setLivingAnimations(sheep, limbSwing, limbSwingAmount, partialTick);
        this.model.render(sheep, limbSwing, limbSwingAmount, age, headYaw, headPitch, scale);
        GlStateManager.color(1.0F, 1.0F, 1.0F);
    }

    private static float[] rainbow(EntitySheep sheep, float partialTick) {
        int step = sheep.ticksExisted / 25 + sheep.getEntityId();
        float progress = (sheep.ticksExisted % 25 + partialTick) / 25.0F;
        float[] from = EntitySheep.getDyeRgb(EnumDyeColor.byMetadata(step % 16));
        float[] to = EntitySheep.getDyeRgb(EnumDyeColor.byMetadata((step + 1) % 16));
        return new float[]{C.lerp(progress, from[0], to[0]), C.lerp(progress, from[1], to[1]), C.lerp(progress, from[2], to[2])};
    }

    @Override
    public boolean shouldCombineTextures() {
        return true;
    }
}
