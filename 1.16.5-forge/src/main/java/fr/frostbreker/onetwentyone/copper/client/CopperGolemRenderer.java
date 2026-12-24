package fr.frostbreker.onetwentyone.copper.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.compat.WeatheringCopper.WeatherState;
import fr.frostbreker.onetwentyone.compat.model.EntityRendererProvider;
import fr.frostbreker.onetwentyone.copper.CopperGolem;
import fr.frostbreker.onetwentyone.copper.CopperStatueBlock;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.HeldItemLayer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.item.BlockItem;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Vector3f;

import java.util.Locale;

public class CopperGolemRenderer extends MobRenderer<CopperGolem, CopperGolemModel> {
    public CopperGolemRenderer(EntityRendererProvider.Context context) {
        super(context.getEntityRenderDispatcher(), new CopperGolemModel(context.bakeLayer(GolemShapes.layer(CopperStatueBlock.Pose.STANDING))), 0.5F);
        BlockRendererDispatcher blocks = Minecraft.getInstance().getBlockRenderer();
        this.addLayer(new LayerRenderer<>(this) {
            @Override
            public void render(MatrixStack pose, IRenderTypeBuffer buffers, int light, CopperGolem golem, float limbSwing, float limbSwingAmount, float partialTick,
                               float age, float headYaw, float headPitch) {
                if (!golem.isInvisible()) {
                    this.getParentModel().renderToBuffer(pose, buffers.getBuffer(RenderType.eyes(texture(golem.getAge(), "_eyes"))), light,
                            LivingRenderer.getOverlayCoords(golem, 0.0F), 1.0F, 1.0F, 1.0F, 1.0F);
                }
            }
        });
        this.addLayer(new HeldItemLayer<>(this));
        this.addLayer(new LayerRenderer<>(this) {
            @Override
            public void render(MatrixStack pose, IRenderTypeBuffer buffers, int light, CopperGolem golem, float limbSwing, float limbSwingAmount, float partialTick,
                               float age, float headYaw, float headPitch) {
                if (golem.getAntennaItem().getItem() instanceof BlockItem item) {
                    Block block = item.getBlock();
                    pose.pushPose();
                    this.getParentModel().translateToAntenna(pose);
                    pose.mulPose(Vector3f.ZP.rotationDegrees(180.0F));
                    pose.translate(-0.5D, -1.5D, -0.5D);
                    blocks.renderSingleBlock(block.defaultBlockState(), pose, buffers, light, OverlayTexture.NO_OVERLAY);
                    pose.popPose();
                }
            }
        });
    }

    static ResourceLocation texture(WeatherState age, String suffix) {
        String prefix = age == WeatherState.UNAFFECTED ? "" : age.name().toLowerCase(Locale.ROOT) + "_";
        return OneTwentyOneMod.id("textures/entity/copper_golem/" + prefix + "copper_golem" + suffix + ".png");
    }

    @Override
    public ResourceLocation getTextureLocation(CopperGolem golem) {
        return texture(golem.getAge(), "");
    }
}
