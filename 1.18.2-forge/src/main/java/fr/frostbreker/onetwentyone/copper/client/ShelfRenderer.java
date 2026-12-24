package fr.frostbreker.onetwentyone.copper.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import fr.frostbreker.onetwentyone.copper.CopperStatueBlock;
import fr.frostbreker.onetwentyone.copper.ShelfBlock;
import fr.frostbreker.onetwentyone.copper.ShelfBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SkullBlock;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Draws the three stacks of a shelf, each one a quarter of its size and centered on the height of its model. */
public class ShelfRenderer implements BlockEntityRenderer<ShelfBlockEntity> {
    private final ItemRenderer items;

    public ShelfRenderer(BlockEntityRendererProvider.Context context) {
        this.items = Minecraft.getInstance().getItemRenderer();
    }

    @Override
    public void render(ShelfBlockEntity shelf, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        float turn = -shelf.getBlockState().getValue(ShelfBlock.FACING).toYRot();
        for (int slot = 0; slot < ShelfBlockEntity.SIZE; slot++) {
            ItemStack stack = shelf.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            int seed = (int) shelf.getBlockPos().asLong() + slot;
            BakedModel model = this.items.getModel(stack, shelf.getLevel(), null, seed);
            ShelfPlace place = ShelfPlace.of(stack, model);
            pose.pushPose();
            pose.translate(0.5F, 0.5F, 0.5F);
            pose.mulPose(Vector3f.YP.rotationDegrees(turn));
            pose.translate((slot - 1) * 0.3125F, shelf.isAlignedToBottom() ? -0.25F : 0.0F, -0.25F);
            pose.scale(0.25F, 0.25F, 0.25F);
            pose.translate(0.0F, shelf.isAlignedToBottom() ? -place.bottom : -(place.bottom + place.top) / 2.0F, 0.0F);
            place.transform.apply(false, pose);
            this.items.render(stack, ItemTransforms.TransformType.NONE, false, pose, buffers, light, OverlayTexture.NO_OVERLAY, model);
            pose.popPose();
        }
    }

    /** The lowest and the highest point of a model around its center, and how it is turned to stand on a shelf. */
    private record ShelfPlace(float bottom, float top, ItemTransform transform) {
        private static final ShelfPlace WHOLE = new ShelfPlace(-0.5F, 0.5F, ItemTransform.NO_TRANSFORM);
        private static final ShelfPlace SHIELD = upright(1.42F, turned(0, 0, 0, 11, 18.5F, 8.7F, 1.4F));
        private static final ShelfPlace BED = upright(1.375F, turned(90, 180, 0, 0, 14.5F, 2.5F, 0.9375F));
        private static final ShelfPlace SKULL = upright(0.5F, turned(0, 0, 0, 0, 8, 0, 2));
        private static final ShelfPlace DRAGON_HEAD = upright(0.5F, turned(0, 0, 0, 0, 2, 0, 1.25F));
        private static final ShelfPlace STATUE = upright(0.5F, turned(0, 0, 180, 0, 8, 0, 1));

        private static ShelfPlace upright(float top, ItemTransform transform) {
            return new ShelfPlace(-0.5F, top, transform);
        }

        private static ItemTransform turned(float x, float y, float z, float right, float up, float back, float size) {
            return new ItemTransform(new Vector3f(x, y, z), new Vector3f(right / 16.0F, up / 16.0F, back / 16.0F), new Vector3f(size, size, size));
        }

        private static ShelfPlace special(ItemStack stack) {
            if (stack.getItem() instanceof ShieldItem) {
                return SHIELD;
            }
            Block block = Block.byItem(stack.getItem());
            if (block instanceof BedBlock) {
                return BED;
            }
            if (block instanceof CopperStatueBlock) {
                return STATUE;
            }
            if (block instanceof AbstractSkullBlock skull) {
                return skull.getType() == SkullBlock.Types.DRAGON ? DRAGON_HEAD : SKULL;
            }
            return WHOLE;
        }

        private static ShelfPlace of(ItemStack stack, BakedModel model) {
            if (model.isCustomRenderer()) {
                return special(stack);
            }
            if (!model.isGui3d()) {
                return WHOLE;
            }
            float bottom = Float.MAX_VALUE;
            float top = -Float.MAX_VALUE;
            Random random = new Random(42L);
            List<BakedQuad> quads = new ArrayList<>(model.getQuads(null, null, random));
            for (Direction side : Direction.values()) {
                quads.addAll(model.getQuads(null, side, random));
            }
            for (BakedQuad quad : quads) {
                int[] data = quad.getVertices();
                for (int vertex = 0; vertex < 4; vertex++) {
                    float y = Float.intBitsToFloat(data[vertex * (data.length / 4) + 1]) - 0.5F;
                    bottom = Math.min(bottom, y);
                    top = Math.max(top, y);
                }
            }
            // Fences, walls and anvils are turned sideways in a frame, and here as well
            boolean sideways = model.getTransforms().getTransform(ItemTransforms.TransformType.FIXED).rotation.y() == 90.0F;
            return quads.isEmpty() ? WHOLE : new ShelfPlace(bottom, top, turned(0, sideways ? 90 : 180, 0, 0, 0, 0, 1));
        }
    }
}
