package fr.frostbreker.onetwentyone.spring.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.compat.model.EntityModelSet;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.entity.IEntityRenderer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.entity.model.SheepModel;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

/** The short wool on the skin of a colored sheep. It stays when the sheep is shorn. */
class WoolUndercoatLayer extends LayerRenderer<SheepEntity, SheepModel<SheepEntity>> {
    private static final ResourceLocation TEXTURE = OneTwentyOneMod.id("textures/entity/sheep/sheep_wool_undercoat.png");
    private final SheepModel<SheepEntity> model;

    WoolUndercoatLayer(IEntityRenderer<SheepEntity, SheepModel<SheepEntity>> parent, EntityModelSet models) {
        super(parent);
        this.model = new SheepModel<>();
    }

    @Override
    public void render(MatrixStack pose, IRenderTypeBuffer buffers, int light, SheepEntity sheep, float limbSwing, float limbSwingAmount, float partialTick, float age,
                       float headYaw, float headPitch) {
        boolean rainbow = sheep.hasCustomName() && "jeb_".equals(sheep.getName().getString());
        if (sheep.isInvisible() || !rainbow && sheep.getColor() == DyeColor.WHITE) {
            return;
        }
        float[] color = rainbow ? rainbow(sheep, partialTick) : SheepEntity.getColorArray(sheep.getColor());
        coloredCutoutModelCopyLayerRender(this.getParentModel(), this.model, TEXTURE, pose, buffers, light, sheep, limbSwing, limbSwingAmount, age, headYaw, headPitch,
                partialTick, color[0], color[1], color[2]);
    }

    private static float[] rainbow(SheepEntity sheep, float partialTick) {
        int step = sheep.tickCount / 25 + sheep.getId();
        float progress = (sheep.tickCount % 25 + partialTick) / 25.0F;
        float[] from = SheepEntity.getColorArray(DyeColor.byId(step % 16));
        float[] to = SheepEntity.getColorArray(DyeColor.byId((step + 1) % 16));
        return new float[]{MathHelper.lerp(progress, from[0], to[0]), MathHelper.lerp(progress, from[1], to[1]), MathHelper.lerp(progress, from[2], to[2])};
    }
}
