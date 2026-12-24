package fr.frostbreker.onetwentyone.spring.client;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.client.model.SheepModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.DyeColor;

/** The short wool on the skin of a colored sheep. It stays when the sheep is shorn. */
class WoolUndercoatLayer extends RenderLayer<Sheep, SheepModel<Sheep>> {
    private static final ResourceLocation TEXTURE = OneTwentyOneMod.id("textures/entity/sheep/sheep_wool_undercoat.png");
    private final SheepModel<Sheep> model;

    WoolUndercoatLayer(RenderLayerParent<Sheep, SheepModel<Sheep>> parent, EntityModelSet models) {
        super(parent);
        this.model = new SheepModel<>(models.bakeLayer(ModelLayers.SHEEP));
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, Sheep sheep, float limbSwing, float limbSwingAmount, float partialTick, float age,
                       float headYaw, float headPitch) {
        boolean rainbow = sheep.hasCustomName() && "jeb_".equals(sheep.getName().getString());
        if (sheep.isInvisible() || !rainbow && sheep.getColor() == DyeColor.WHITE) {
            return;
        }
        float[] color = rainbow ? rainbow(sheep, partialTick) : Sheep.getColorArray(sheep.getColor());
        coloredCutoutModelCopyLayerRender(this.getParentModel(), this.model, TEXTURE, pose, buffers, light, sheep, limbSwing, limbSwingAmount, age, headYaw, headPitch,
                partialTick, color[0], color[1], color[2]);
    }

    private static float[] rainbow(Sheep sheep, float partialTick) {
        int step = sheep.tickCount / 25 + sheep.getId();
        float progress = (sheep.tickCount % 25 + partialTick) / 25.0F;
        float[] from = Sheep.getColorArray(DyeColor.byId(step % 16));
        float[] to = Sheep.getColorArray(DyeColor.byId((step + 1) % 16));
        return new float[]{Mth.lerp(progress, from[0], to[0]), Mth.lerp(progress, from[1], to[1]), Mth.lerp(progress, from[2], to[2])};
    }
}
