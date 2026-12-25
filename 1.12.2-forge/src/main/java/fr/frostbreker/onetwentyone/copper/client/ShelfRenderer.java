package fr.frostbreker.onetwentyone.copper.client;

import fr.frostbreker.onetwentyone.client.Draw;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.copper.CopperStatueBlock;
import fr.frostbreker.onetwentyone.copper.ShelfBlock;
import fr.frostbreker.onetwentyone.copper.ShelfBlockEntity;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.RenderItem;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ItemTransformVec3f;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemBed;
import net.minecraft.item.ItemShield;
import net.minecraft.item.ItemSkull;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.util.vector.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Draws the three stacks of a shelf, each one a quarter of its size and centered on the height of its model. */
@SideOnly(Side.CLIENT)
public class ShelfRenderer extends TileEntitySpecialRenderer<ShelfBlockEntity> {
    @Override
    public void render(ShelfBlockEntity shelf, double x, double y, double z, float partialTick, int destroyStage, float alpha) {
        IBlockState state = C.stateOf(shelf);
        if (!(state.getBlock() instanceof ShelfBlock)) {
            return;
        }
        RenderItem items = Minecraft.getMinecraft().getRenderItem();
        EnumFacing facing = state.getValue(ShelfBlock.FACING);
        Draw.light(shelf.getWorld(), shelf.getPos());
        for (int slot = 0; slot < ShelfBlockEntity.SIZE; slot++) {
            ItemStack stack = shelf.getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            IBakedModel model = items.getItemModelWithOverrides(stack, shelf.getWorld(), null);
            Place place = Place.of(stack, model);
            Draw.bind(TextureMap.LOCATION_BLOCKS_TEXTURE);
            GlStateManager.pushMatrix();
            GlStateManager.translate(x + 0.5D, y + 0.5D, z + 0.5D);
            GlStateManager.rotate(-facing.getHorizontalAngle(), 0.0F, 1.0F, 0.0F);
            GlStateManager.translate((slot - 1) * 0.3125F, shelf.isAlignedToBottom() ? -0.25F : 0.0F, -0.25F);
            GlStateManager.scale(0.25F, 0.25F, 0.25F);
            GlStateManager.translate(0.0F, shelf.isAlignedToBottom() ? -place.bottom : -(place.bottom + place.top) / 2.0F, 0.0F);
            ItemCameraTransforms.applyTransformSide(place.transform, false);
            RenderHelper.enableStandardItemLighting();
            GlStateManager.enableRescaleNormal();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
                    GlStateManager.DestFactor.ZERO);
            items.renderItem(stack, model);
            GlStateManager.disableBlend();
            GlStateManager.disableRescaleNormal();
            GlStateManager.popMatrix();
        }
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /** The lowest and the highest point of a model around its center, and how it is turned to stand on a shelf. */
    private static final class Place {
        private static final Place WHOLE = new Place(-0.5F, 0.5F, ItemTransformVec3f.DEFAULT);
        private static final Place SHIELD = upright(1.42F, turned(0, 0, 0, 11, 18.5F, 8.7F, 1.4F));
        private static final Place BED = upright(1.375F, turned(90, 180, 0, 0, 14.5F, 2.5F, 0.9375F));
        private static final Place SKULL = upright(0.5F, turned(0, 0, 0, 0, 8, 0, 2));
        private static final Place DRAGON_HEAD = upright(0.5F, turned(0, 0, 0, 0, 2, 0, 1.25F));
        private static final Place STATUE = upright(0.5F, turned(0, 0, 180, 0, 8, 0, 1));
        private static final Map<IBakedModel, Place> KNOWN = new WeakHashMap<>();
        private static final int DRAGON = 5;
        private final float bottom;
        private final float top;
        private final ItemTransformVec3f transform;

        private Place(float bottom, float top, ItemTransformVec3f transform) {
            this.bottom = bottom;
            this.top = top;
            this.transform = transform;
        }

        private static Place upright(float top, ItemTransformVec3f transform) {
            return new Place(-0.5F, top, transform);
        }

        private static ItemTransformVec3f turned(float x, float y, float z, float right, float up, float back, float size) {
            return new ItemTransformVec3f(new Vector3f(x, y, z), new Vector3f(right / 16.0F, up / 16.0F, back / 16.0F), new Vector3f(size, size, size));
        }

        private static Place special(ItemStack stack) {
            if (stack.getItem() instanceof ItemShield) {
                return SHIELD;
            }
            if (stack.getItem() instanceof ItemBed) {
                return BED;
            }
            if (stack.getItem() instanceof ItemSkull) {
                return stack.getMetadata() == DRAGON ? DRAGON_HEAD : SKULL;
            }
            return Block.getBlockFromItem(stack.getItem()) instanceof CopperStatueBlock ? STATUE : WHOLE;
        }

        private static Place of(ItemStack stack, IBakedModel model) {
            if (model.isBuiltInRenderer()) {
                return special(stack);
            }
            return model.isGui3d() ? KNOWN.computeIfAbsent(model, Place::measure) : WHOLE;
        }

        private static Place measure(IBakedModel model) {
            float bottom = Float.MAX_VALUE;
            float top = -Float.MAX_VALUE;
            List<BakedQuad> quads = new ArrayList<>(model.getQuads(null, null, 0L));
            for (EnumFacing side : EnumFacing.values()) {
                quads.addAll(model.getQuads(null, side, 0L));
            }
            for (BakedQuad quad : quads) {
                int[] data = quad.getVertexData();
                for (int vertex = 0; vertex < 4; vertex++) {
                    float y = Float.intBitsToFloat(data[vertex * (data.length / 4) + 1]) - 0.5F;
                    bottom = Math.min(bottom, y);
                    top = Math.max(top, y);
                }
            }
            // Fences, walls and anvils are turned sideways in a frame, and here as well
            boolean sideways = model.getItemCameraTransforms().getTransform(ItemCameraTransforms.TransformType.FIXED).rotation.y == 90.0F;
            return quads.isEmpty() ? WHOLE : new Place(bottom, top, turned(0, sideways ? 90 : 180, 0, 0, 0, 0, 1));
        }
    }
}
