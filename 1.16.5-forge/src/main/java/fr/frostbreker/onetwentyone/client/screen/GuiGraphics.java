package fr.frostbreker.onetwentyone.client.screen;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import fr.frostbreker.onetwentyone.util.J8;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IReorderingProcessor;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.ITextProperties;

/** The drawing tool for screens that the game has since 1.20, with the parts that the mod uses. */
public final class GuiGraphics {
    private static final int SHEET = 256;
    private final Minecraft minecraft = Minecraft.getInstance();
    private final MatrixStack pose;
    private final int depth;

    public GuiGraphics(MatrixStack pose, int depth) {
        this.pose = pose;
        this.depth = depth;
    }

    public GuiGraphics(MatrixStack pose) {
        this(pose, 0);
    }

    public MatrixStack pose() {
        return this.pose;
    }

    public int depth() {
        return this.depth;
    }

    public int guiWidth() {
        return this.minecraft.getWindow().getGuiScaledWidth();
    }

    public int guiHeight() {
        return this.minecraft.getWindow().getGuiScaledHeight();
    }

    public IRenderTypeBuffer.Impl bufferSource() {
        return this.minecraft.renderBuffers().bufferSource();
    }

    public void flush() {
        RenderSystem.disableDepthTest();
        this.bufferSource().endBatch();
        RenderSystem.enableDepthTest();
    }

    public void setColor(float red, float green, float blue, float alpha) {
        RenderSystem.color4f(red, green, blue, alpha);
    }

    private void bind(ResourceLocation texture) {
        this.minecraft.getTextureManager().bind(texture);
    }

    public void blit(ResourceLocation texture, int x, int y, int u, int v, int width, int height) {
        bind(texture);
        AbstractGui.blit(this.pose, x, y, this.depth, u, v, width, height, SHEET, SHEET);
    }

    public void blit(ResourceLocation texture, int x, int y, float u, float v, int width, int height, int sheetWidth, int sheetHeight) {
        bind(texture);
        AbstractGui.blit(this.pose, x, y, this.depth, u, v, width, height, sheetWidth, sheetHeight);
    }

    /** Stretches a part of the texture. */
    public void blit(ResourceLocation texture, int x, int y, int width, int height, float u, float v, int partWidth, int partHeight, int sheetWidth, int sheetHeight) {
        bind(texture);
        this.pose.pushPose();
        this.pose.translate(0.0D, 0.0D, this.depth);
        AbstractGui.blit(this.pose, x, y, width, height, u, v, partWidth, partHeight, sheetWidth, sheetHeight);
        this.pose.popPose();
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
        if (shadow) {
            font.drawShadow(this.pose, text, x, y, color);
        } else {
            font.draw(this.pose, text, x, y, color);
        }
    }

    public void drawString(FontRenderer font, ITextComponent text, int x, int y, int color, boolean shadow) {
        this.drawString(font, text.getVisualOrderText(), x, y, color, shadow);
    }

    public void drawString(FontRenderer font, IReorderingProcessor text, int x, int y, int color, boolean shadow) {
        if (shadow) {
            font.drawShadow(this.pose, text, x, y, color);
        } else {
            font.draw(this.pose, text, x, y, color);
        }
    }

    public void drawCenteredString(FontRenderer font, String text, int x, int y, int color) {
        this.above(() -> AbstractGui.drawCenteredString(this.pose, font, text, x, y, color));
    }

    public void drawCenteredString(FontRenderer font, ITextComponent text, int x, int y, int color) {
        this.above(() -> AbstractGui.drawCenteredString(this.pose, font, text, x, y, color));
    }

    public void drawWordWrap(FontRenderer font, ITextProperties text, int x, int y, int width, int color) {
        this.above(() -> {
            int line = y;
            for (IReorderingProcessor part : font.split(text, width)) {
                font.draw(this.pose, part, x, line, color);
                line += font.lineHeight;
            }
        });
    }

    /** Text has no depth of its own. */
    private void above(Runnable drawing) {
        this.pose.pushPose();
        this.pose.translate(0.0D, 0.0D, this.depth);
        drawing.run();
        this.pose.popPose();
    }

    public void renderItem(ItemStack stack, int x, int y) {
        ItemRenderer items = this.minecraft.getItemRenderer();
        float before = items.blitOffset;
        items.blitOffset = this.depth;
        items.renderAndDecorateItem(stack, x, y);
        items.blitOffset = before;
    }

    public void renderItemDecorations(FontRenderer font, ItemStack stack, int x, int y) {
        ItemRenderer items = this.minecraft.getItemRenderer();
        float before = items.blitOffset;
        items.blitOffset = this.depth;
        items.renderGuiItemDecorations(font, stack, x, y);
        items.blitOffset = before;
    }

    public void renderTooltip(FontRenderer font, ITextComponent text, int x, int y) {
        if (this.minecraft.screen != null) {
            this.minecraft.screen.renderTooltip(this.pose, J8.listOf(text.getVisualOrderText()), x, y);
        }
    }
}
