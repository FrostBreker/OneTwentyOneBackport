package fr.frostbreker.onetwentyone.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.RenderItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.config.GuiUtils;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Collections;

/** The drawing tool for screens that later versions of the game have, with the parts that the mod uses. */
@SideOnly(Side.CLIENT)
public final class GuiGraphics {
    private static final int SHEET = 256;
    private final Minecraft minecraft = Minecraft.getMinecraft();
    private final int depth;

    public GuiGraphics(int depth) {
        this.depth = depth;
    }

    public GuiGraphics() {
        this(0);
    }

    public int guiWidth() {
        return new ScaledResolution(this.minecraft).getScaledWidth();
    }

    public int guiHeight() {
        return new ScaledResolution(this.minecraft).getScaledHeight();
    }

    /** The other parts of a screen have no depth of their own. */
    private void above(Runnable drawing) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0F, 0.0F, this.depth);
        drawing.run();
        GlStateManager.popMatrix();
    }

    public void blit(ResourceLocation texture, int x, int y, int u, int v, int width, int height) {
        this.blit(texture, x, y, u, v, width, height, SHEET, SHEET);
    }

    public void blit(ResourceLocation texture, int x, int y, float u, float v, int width, int height, int sheetWidth, int sheetHeight) {
        this.minecraft.getTextureManager().bindTexture(texture);
        this.above(() -> Gui.drawModalRectWithCustomSizedTexture(x, y, u, v, width, height, sheetWidth, sheetHeight));
    }

    /** Stretches a part of the texture. */
    public void blit(ResourceLocation texture, int x, int y, int width, int height, float u, float v, int partWidth, int partHeight, int sheetWidth, int sheetHeight) {
        this.minecraft.getTextureManager().bindTexture(texture);
        this.above(() -> Gui.drawScaledCustomSizeModalRect(x, y, u, v, partWidth, partHeight, width, height, sheetWidth, sheetHeight));
    }

    /** Keeps the corners of the picture and repeats what is between them. */
    public void blitNineSliced(ResourceLocation texture, int x, int y, int width, int height, int border, int partWidth, int partHeight, int u, int v) {
        int side = Math.min(border, width / 2);
        int edge = Math.min(border, height / 2);
        int[][] columns = {{0, side, 0, side}, {side, width - 2 * side, border, partWidth - 2 * border}, {width - side, side, partWidth - side, side}};
        int[][] rows = {{0, edge, 0, edge}, {edge, height - 2 * edge, border, partHeight - 2 * border}, {height - edge, edge, partHeight - edge, edge}};
        for (int[] column : columns) {
            for (int[] row : rows) {
                if (column[1] > 0 && row[1] > 0) {
                    this.blit(texture, x + column[0], y + row[0], column[1], row[1], u + column[2], v + row[2], column[3], row[3], SHEET, SHEET);
                }
            }
        }
    }

    public void drawString(FontRenderer font, String text, int x, int y, int color, boolean shadow) {
        this.above(() -> font.drawString(text, x, y, color, shadow));
    }

    public void drawCenteredString(FontRenderer font, String text, int x, int y, int color) {
        this.drawString(font, text, x - font.getStringWidth(text) / 2, y, color, true);
    }

    public void drawWordWrap(FontRenderer font, String text, int x, int y, int width, int color) {
        int line = y;
        for (String part : font.listFormattedStringToWidth(text, width)) {
            this.drawString(font, part, x, line, color, false);
            line += font.FONT_HEIGHT;
        }
    }

    /** With the numbers and the bars that belong to a slot. */
    public void renderItem(FontRenderer font, ItemStack stack, int x, int y) {
        RenderItem items = this.minecraft.getRenderItem();
        float before = items.zLevel;
        items.zLevel = this.depth;
        GlStateManager.enableDepth();
        RenderHelper.enableGUIStandardItemLighting();
        items.renderItemAndEffectIntoGUI(stack, x, y);
        items.renderItemOverlays(font, stack, x, y);
        RenderHelper.disableStandardItemLighting();
        items.zLevel = before;
        GlStateManager.disableLighting();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public void renderTooltip(FontRenderer font, String text, int x, int y) {
        GuiUtils.drawHoveringText(Collections.singletonList(text), x, y, this.guiWidth(), this.guiHeight(), -1, font);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableLighting();
    }
}
