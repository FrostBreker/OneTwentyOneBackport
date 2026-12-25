package fr.frostbreker.onetwentyone.map.client;

import fr.frostbreker.onetwentyone.map.ExplorerMaps;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.MapItemRenderer;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.world.storage.MapData;
import net.minecraft.world.storage.MapDecoration;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** The drawing of maps of the game, where the marks of the new explorer maps get pictures of their own. */
@SideOnly(Side.CLIENT)
public final class MarkRenderer extends MapItemRenderer {
    /** The mark is the first of the sixteen by sixteen pictures of its file. */
    private static final double PICTURE = 1.0D / 16.0D;
    private final TextureManager textures;

    private MarkRenderer(TextureManager textures) {
        super(textures);
        this.textures = textures;
    }

    public static void install() {
        Minecraft minecraft = Minecraft.getMinecraft();
        ObfuscationReflectionHelper.setPrivateValue(EntityRenderer.class, minecraft.entityRenderer, new MarkRenderer(minecraft.getTextureManager()), "field_147709_v");
    }

    @Override
    public void renderMap(MapData map, boolean isInFrame) {
        map.mapDecorations.replaceAll((id, mark) -> {
            ExplorerMaps kind = mark instanceof Mark ? null : ExplorerMaps.byMark(mark);
            return kind == null ? mark : new Mark(mark, kind);
        });
        super.renderMap(map, isInFrame);
    }

    private final class Mark extends MapDecoration {
        private final ExplorerMaps kind;

        private Mark(MapDecoration mark, ExplorerMaps kind) {
            super(mark.getType(), mark.getX(), mark.getY(), mark.getRotation());
            this.kind = kind;
        }

        @Override
        public boolean render(int index) {
            MarkRenderer.this.textures.bindTexture(this.kind.texture());
            GlStateManager.pushMatrix();
            GlStateManager.translate(this.getX() / 2.0F + 64.0F, this.getY() / 2.0F + 64.0F, -0.02F);
            GlStateManager.scale(4.0F, 4.0F, 3.0F);
            GlStateManager.translate(0.125F, -0.125F, 0.0F);
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder buffer = tessellator.getBuffer();
            double depth = index * -0.001D;
            buffer.begin(7, DefaultVertexFormats.POSITION_TEX);
            buffer.pos(-1.0D, 1.0D, depth).tex(0.0D, PICTURE).endVertex();
            buffer.pos(1.0D, 1.0D, depth).tex(PICTURE, PICTURE).endVertex();
            buffer.pos(1.0D, -1.0D, depth).tex(PICTURE, 0.0D).endVertex();
            buffer.pos(-1.0D, -1.0D, depth).tex(0.0D, 0.0D).endVertex();
            tessellator.draw();
            GlStateManager.popMatrix();
            return true;
        }
    }
}
