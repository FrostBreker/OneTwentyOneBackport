package fr.frostbreker.onetwentyone.copper.client;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.frostbreker.onetwentyone.copper.CopperStatueBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

/** Draws the items of the copper chests and of the statues. */
public class CopperItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static CopperItemRenderer instance;
    private final BlockEntityRenderDispatcher dispatcher;
    private StatueRenderer.Shapes shapes;

    private CopperItemRenderer(Minecraft game) {
        super(game.getBlockEntityRenderDispatcher(), game.getEntityModels());
        this.dispatcher = game.getBlockEntityRenderDispatcher();
    }

    public static CopperItemRenderer get() {
        if (instance == null) {
            instance = new CopperItemRenderer(Minecraft.getInstance());
        }
        return instance;
    }

    @Override
    public void onResourceManagerReload(ResourceManager manager) {
        this.shapes = null;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemTransforms.TransformType context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Block block = ((BlockItem) stack.getItem()).getBlock();
        if (block instanceof CopperStatueBlock statue) {
            this.renderStatue(CopperStatueBlock.poseOf(stack), statue.getOxidation(), pose, buffers, light, overlay);
        } else {
            this.dispatcher.renderItem(new ChestBlockEntity(BlockPos.ZERO, block.defaultBlockState()), pose, buffers, light, overlay);
        }
    }

    private void renderStatue(CopperStatueBlock.Pose shape, WeatherState age, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (this.shapes == null) {
            this.shapes = new StatueRenderer.Shapes(Minecraft.getInstance().getEntityModels());
        }
        pose.pushPose();
        // The display settings of the item turn it upside down once more
        pose.translate(0.5F, 1.5F, 0.5F);
        pose.scale(-1.0F, -1.0F, 1.0F);
        this.shapes.render(shape, age, Direction.SOUTH, pose, buffers, light, overlay);
        pose.popPose();
    }
}
