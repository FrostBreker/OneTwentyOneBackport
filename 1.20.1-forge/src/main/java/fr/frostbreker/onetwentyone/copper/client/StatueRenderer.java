package fr.frostbreker.onetwentyone.copper.client;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.frostbreker.onetwentyone.copper.CopperStatueBlock;
import fr.frostbreker.onetwentyone.copper.CopperStatueBlockEntity;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumMap;
import java.util.Map;

public class StatueRenderer implements BlockEntityRenderer<CopperStatueBlockEntity> {
    private final Shapes shapes;

    public StatueRenderer(BlockEntityRendererProvider.Context context) {
        this.shapes = new Shapes(context.getModelSet());
    }

    @Override
    public void render(CopperStatueBlockEntity statue, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        BlockState state = statue.getBlockState();
        if (state.getBlock() instanceof CopperStatueBlock block) {
            pose.pushPose();
            pose.translate(0.5F, 0.0F, 0.5F);
            this.shapes.render(state.getValue(CopperStatueBlock.POSE), block.getOxidation(), state.getValue(CopperStatueBlock.FACING), pose, buffers, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
    }

    /** The four poses, for the block and for its item. */
    static final class Shapes {
        private final Map<CopperStatueBlock.Pose, ModelPart> parts = new EnumMap<>(CopperStatueBlock.Pose.class);

        Shapes(EntityModelSet models) {
            for (CopperStatueBlock.Pose pose : CopperStatueBlock.Pose.values()) {
                this.parts.put(pose, models.bakeLayer(GolemShapes.layer(pose)));
            }
        }

        void render(CopperStatueBlock.Pose shape, WeatherState age, Direction facing, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            ModelPart root = this.parts.get(shape);
            ModelPart golem = root.getChild(GolemShapes.ROOT);
            golem.y = 0.0F;
            golem.yRot = facing.getOpposite().toYRot() * Mth.DEG_TO_RAD;
            golem.zRot = Mth.PI;
            root.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(CopperGolemRenderer.texture(age, ""))), light, overlay);
        }
    }
}
