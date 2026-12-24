package fr.frostbreker.onetwentyone.copper.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwentyone.compat.WeatheringCopper.WeatherState;
import fr.frostbreker.onetwentyone.compat.model.BlockEntityRendererProvider;
import fr.frostbreker.onetwentyone.compat.model.EntityModelSet;
import fr.frostbreker.onetwentyone.compat.model.ModelPart;
import fr.frostbreker.onetwentyone.copper.CopperStatueBlock;
import fr.frostbreker.onetwentyone.copper.CopperStatueBlockEntity;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockState;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraft.util.Direction;

import java.util.EnumMap;
import java.util.Map;

public class StatueRenderer extends TileEntityRenderer<CopperStatueBlockEntity> {
    private final Shapes shapes;

    public StatueRenderer(BlockEntityRendererProvider.Context context) {
        super(context.getBlockEntityRenderDispatcher());
        this.shapes = new Shapes(context.getModelSet());
    }

    @Override
    public void render(CopperStatueBlockEntity statue, float partialTick, MatrixStack pose, IRenderTypeBuffer buffers, int light, int overlay) {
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

        void render(CopperStatueBlock.Pose shape, WeatherState age, Direction facing, MatrixStack pose, IRenderTypeBuffer buffers, int light, int overlay) {
            ModelPart root = this.parts.get(shape);
            ModelPart golem = root.getChild(GolemShapes.ROOT);
            golem.y = 0.0F;
            golem.yRot = facing.getOpposite().toYRot() * Later.DEG_TO_RAD;
            golem.zRot = (float) Math.PI;
            root.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(CopperGolemRenderer.texture(age, ""))), light, overlay);
        }
    }
}
