package fr.frostbreker.onetwentyone.client.renderer;

import fr.frostbreker.onetwentyone.init.ModPaintings;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderPainting;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.item.EntityPainting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Draws the paintings of the mod from pictures of their own. The back and the frame are those of the game. */
@SideOnly(Side.CLIENT)
public class ModPaintingRenderer extends RenderPainting {
    private static final ResourceLocation USUAL = new ResourceLocation("textures/painting/paintings_kristoffer_zetterstrand.png");
    private static final float BACK = 0.75F;
    private static final float BACK_END = 0.8125F;
    private static final float EDGE = 1.0F / 512.0F;
    private static final float TILE = 0.0625F;

    public ModPaintingRenderer(RenderManager manager) {
        super(manager);
    }

    @Override
    public void doRender(EntityPainting painting, double x, double y, double z, float yaw, float partialTick) {
        ResourceLocation picture = ModPaintings.texture(painting.art);
        if (picture == null) {
            super.doRender(painting, x, y, z, yaw, partialTick);
            return;
        }
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.rotate(180.0F - yaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.enableRescaleNormal();
        GlStateManager.scale(0.0625F, 0.0625F, 0.0625F);
        if (this.renderOutlines) {
            GlStateManager.enableColorMaterial();
            GlStateManager.enableOutlineMode(this.getTeamColor(painting));
        }
        int columns = painting.art.sizeX / 16;
        int rows = painting.art.sizeY / 16;
        this.bindTexture(picture);
        for (int column = 0; column < columns; column++) {
            for (int row = 0; row < rows; row++) {
                this.light(painting, column, row);
                front(-columns * 8.0F + column * 16, -rows * 8.0F + row * 16, 1.0F - (float) column / columns, 1.0F - (float) row / rows, 1.0F / columns, 1.0F / rows);
            }
        }
        this.bindTexture(USUAL);
        for (int column = 0; column < columns; column++) {
            for (int row = 0; row < rows; row++) {
                this.light(painting, column, row);
                frame(-columns * 8.0F + column * 16, -rows * 8.0F + row * 16);
            }
        }
        if (this.renderOutlines) {
            GlStateManager.disableOutlineMode();
            GlStateManager.disableColorMaterial();
        }
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
    }

    private void light(EntityPainting painting, int column, int row) {
        double along = (column * 16 - painting.art.sizeX / 2.0D + 8.0D) / 16.0D;
        double up = (row * 16 - painting.art.sizeY / 2.0D + 8.0D) / 16.0D;
        double x = painting.posX;
        double z = painting.posZ;
        switch (painting.facingDirection) {
            case NORTH -> x += along;
            case SOUTH -> x -= along;
            case WEST -> z -= along;
            default -> z += along;
        }
        int light = this.renderManager.world.getCombinedLight(new BlockPos(x, painting.posY + up, z), 0);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, light % 65536, light / 65536);
        GlStateManager.color(1.0F, 1.0F, 1.0F);
    }

    private static void front(float x, float y, float u, float v, float width, float height) {
        BufferBuilder buffer = begin();
        vertex(buffer, x + 16.0F, y, -0.5F, u - width, v, 0, 0, -1);
        vertex(buffer, x, y, -0.5F, u, v, 0, 0, -1);
        vertex(buffer, x, y + 16.0F, -0.5F, u, v - height, 0, 0, -1);
        vertex(buffer, x + 16.0F, y + 16.0F, -0.5F, u - width, v - height, 0, 0, -1);
        Tessellator.getInstance().draw();
    }

    private static void frame(float x, float y) {
        BufferBuilder buffer = begin();
        float right = x + 16.0F;
        float top = y + 16.0F;
        vertex(buffer, right, top, 0.5F, BACK, 0.0F, 0, 0, 1);
        vertex(buffer, x, top, 0.5F, BACK_END, 0.0F, 0, 0, 1);
        vertex(buffer, x, y, 0.5F, BACK_END, TILE, 0, 0, 1);
        vertex(buffer, right, y, 0.5F, BACK, TILE, 0, 0, 1);
        vertex(buffer, right, top, -0.5F, BACK, EDGE, 0, 1, 0);
        vertex(buffer, x, top, -0.5F, BACK_END, EDGE, 0, 1, 0);
        vertex(buffer, x, top, 0.5F, BACK_END, EDGE, 0, 1, 0);
        vertex(buffer, right, top, 0.5F, BACK, EDGE, 0, 1, 0);
        vertex(buffer, right, y, 0.5F, BACK, EDGE, 0, -1, 0);
        vertex(buffer, x, y, 0.5F, BACK_END, EDGE, 0, -1, 0);
        vertex(buffer, x, y, -0.5F, BACK_END, EDGE, 0, -1, 0);
        vertex(buffer, right, y, -0.5F, BACK, EDGE, 0, -1, 0);
        vertex(buffer, right, top, 0.5F, BACK + EDGE, 0.0F, -1, 0, 0);
        vertex(buffer, right, y, 0.5F, BACK + EDGE, TILE, -1, 0, 0);
        vertex(buffer, right, y, -0.5F, BACK + EDGE, TILE, -1, 0, 0);
        vertex(buffer, right, top, -0.5F, BACK + EDGE, 0.0F, -1, 0, 0);
        vertex(buffer, x, top, -0.5F, BACK + EDGE, 0.0F, 1, 0, 0);
        vertex(buffer, x, y, -0.5F, BACK + EDGE, TILE, 1, 0, 0);
        vertex(buffer, x, y, 0.5F, BACK + EDGE, TILE, 1, 0, 0);
        vertex(buffer, x, top, 0.5F, BACK + EDGE, 0.0F, 1, 0, 0);
        Tessellator.getInstance().draw();
    }

    private static BufferBuilder begin() {
        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        buffer.begin(7, DefaultVertexFormats.POSITION_TEX_NORMAL);
        return buffer;
    }

    private static void vertex(BufferBuilder buffer, float x, float y, float z, float u, float v, int nx, int ny, int nz) {
        buffer.pos(x, y, z).tex(u, v).normal(nx, ny, nz).endVertex();
    }
}
