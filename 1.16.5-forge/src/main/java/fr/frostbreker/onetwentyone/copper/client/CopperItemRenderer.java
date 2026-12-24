package fr.frostbreker.onetwentyone.copper.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwentyone.compat.WeatheringCopper.WeatherState;
import fr.frostbreker.onetwentyone.compat.model.EntityModelSet;
import fr.frostbreker.onetwentyone.copper.CopperStatueBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.client.renderer.tileentity.ItemStackTileEntityRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.resources.IResourceManager;
import net.minecraft.resources.IResourceManagerReloadListener;
import net.minecraft.tileentity.ChestTileEntity;
import net.minecraft.util.Direction;

/** Draws the items of the copper chests and of the statues. */
public class CopperItemRenderer extends ItemStackTileEntityRenderer implements IResourceManagerReloadListener {
    private static CopperItemRenderer instance;
    private final TileEntityRendererDispatcher dispatcher;
    private StatueRenderer.Shapes shapes;

    private CopperItemRenderer(Minecraft game) {
        this.dispatcher = TileEntityRendererDispatcher.instance;
    }

    public static CopperItemRenderer get() {
        if (instance == null) {
            instance = new CopperItemRenderer(Minecraft.getInstance());
        }
        return instance;
    }

    @Override
    public void onResourceManagerReload(IResourceManager manager) {
        this.shapes = null;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemCameraTransforms.TransformType context, MatrixStack pose, IRenderTypeBuffer buffers, int light, int overlay) {
        Block block = ((BlockItem) stack.getItem()).getBlock();
        if (block instanceof CopperStatueBlock statue) {
            this.renderStatue(CopperStatueBlock.poseOf(stack), statue.getOxidation(), pose, buffers, light, overlay);
        } else {
            this.dispatcher.renderItem(new ItemChest(block.defaultBlockState()), pose, buffers, light, overlay);
        }
    }

    /** Stands in no world, but knows which block it is. */
    public static final class ItemChest extends ChestTileEntity {
        private final BlockState state;

        private ItemChest(BlockState state) {
            this.state = state;
        }

        @Override
        public BlockState getBlockState() {
            return this.state;
        }
    }

    private void renderStatue(CopperStatueBlock.Pose shape, WeatherState age, MatrixStack pose, IRenderTypeBuffer buffers, int light, int overlay) {
        if (this.shapes == null) {
            this.shapes = new StatueRenderer.Shapes(EntityModelSet.INSTANCE);
        }
        pose.pushPose();
        // The display settings of the item turn it upside down once more
        pose.translate(0.5F, 1.5F, 0.5F);
        pose.scale(-1.0F, -1.0F, 1.0F);
        this.shapes.render(shape, age, Direction.SOUTH, pose, buffers, light, overlay);
        pose.popPose();
    }
}
