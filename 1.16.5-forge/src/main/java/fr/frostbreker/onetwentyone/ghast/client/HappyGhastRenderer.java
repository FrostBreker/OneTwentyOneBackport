package fr.frostbreker.onetwentyone.ghast.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.compat.model.EntityRendererProvider;
import fr.frostbreker.onetwentyone.ghast.HappyGhast;
import fr.frostbreker.onetwentyone.ghast.HarnessItem;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.item.DyeColor;
import net.minecraft.util.ResourceLocation;

import java.util.EnumMap;
import java.util.Map;

public class HappyGhastRenderer extends MobRenderer<HappyGhast, HappyGhastModel> {
    private static final ResourceLocation TEXTURE = OneTwentyOneMod.id("textures/entity/ghast/happy_ghast.png");
    private static final ResourceLocation BABY_TEXTURE = OneTwentyOneMod.id("textures/entity/ghast/happy_ghast_baby.png");
    private static final RenderType ROPES = RenderType.entityCutoutNoCull(OneTwentyOneMod.id("textures/entity/ghast/happy_ghast_ropes.png"));
    private static final Map<DyeColor, RenderType> HARNESSES = new EnumMap<>(DyeColor.class);
    private static final float SCALE = 4.0F;
    private final HappyGhastModel adult;
    private final HappyGhastModel baby;

    static {
        for (DyeColor color : DyeColor.values()) {
            HARNESSES.put(color, RenderType.armorCutoutNoCull(OneTwentyOneMod.id("textures/entity/equipment/happy_ghast_body/" + color.getName() + "_harness.png")));
        }
    }

    public HappyGhastRenderer(EntityRendererProvider.Context context) {
        super(context.getEntityRenderDispatcher(), new HappyGhastModel(context.bakeLayer(HappyGhastModel.ADULT)), 2.0F);
        this.adult = this.model;
        this.baby = new HappyGhastModel(context.bakeLayer(HappyGhastModel.BABY));
        HarnessModel harness = new HarnessModel(context.bakeLayer(HarnessModel.LAYER));
        HappyGhastModel ropes = new HappyGhastModel(context.bakeLayer(HappyGhastModel.ADULT_ROPES));
        HappyGhastModel babyRopes = new HappyGhastModel(context.bakeLayer(HappyGhastModel.BABY_ROPES));
        this.addLayer(new LayerRenderer<>(this) {
            @Override
            public void render(MatrixStack pose, IRenderTypeBuffer buffers, int light, HappyGhast ghast, float limbSwing, float limbSwingAmount,
                               float partialTick, float age, float headYaw, float headPitch) {
                if (ghast.getHarness().getItem() instanceof HarnessItem item) {
                    draw(harness, HARNESSES.get(item.getColor()), pose, buffers, light, ghast, age);
                    if (ghast.holdsRopes()) {
                        draw(ghast.isBaby() ? babyRopes : ropes, ROPES, pose, buffers, light, ghast, age);
                    }
                }
            }
        });
    }

    private static void draw(EntityModel<HappyGhast> model, RenderType type, MatrixStack pose, IRenderTypeBuffer buffers, int light, HappyGhast ghast, float age) {
        model.setupAnim(ghast, 0.0F, 0.0F, age, 0.0F, 0.0F);
        model.renderToBuffer(pose, buffers.getBuffer(type), light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void render(HappyGhast ghast, float yaw, float partialTick, MatrixStack pose, IRenderTypeBuffer buffers, int light) {
        this.model = ghast.isBaby() ? this.baby : this.adult;
        this.shadowRadius = 2.0F * ghast.getScale();
        super.render(ghast, yaw, partialTick, pose, buffers, light);
    }

    @Override
    protected void scale(HappyGhast ghast, MatrixStack pose, float partialTick) {
        float scale = SCALE * ghast.getScale();
        pose.scale(scale, scale, scale);
    }

    @Override
    public ResourceLocation getTextureLocation(HappyGhast ghast) {
        return ghast.isBaby() ? BABY_TEXTURE : TEXTURE;
    }
}
