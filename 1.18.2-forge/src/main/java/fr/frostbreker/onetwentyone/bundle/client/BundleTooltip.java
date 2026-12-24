package fr.frostbreker.onetwentyone.bundle.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.bundle.BundleActions;
import fr.frostbreker.onetwentyone.bundle.BundleView;
import fr.frostbreker.onetwentyone.client.screen.GuiGraphics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** The contents of a bundle in rows of four, over a bar that tells how full it is. */
public class BundleTooltip implements ClientTooltipComponent {
    private static final ResourceLocation TEXTURE = OneTwentyOneMod.id("textures/gui/container/bundle.png");
    private static final Component FULL = new TranslatableComponent("item.onetwentyone.bundle.full");
    private static final Component EMPTY = new TranslatableComponent("item.onetwentyone.bundle.empty");
    private static final Component DESCRIPTION = new TranslatableComponent("item.onetwentyone.bundle.empty.description");
    private static final int COLUMNS = 4;
    private static final int CELLS = 12;
    private static final int CELL = 24;
    private static final int WIDTH = COLUMNS * CELL;
    private static final int BAR_HEIGHT = 13;
    private static final int BAR_MARGIN = 4;
    private static final int GRAY = 0xFFAAAAAA;
    private final BundleView view;

    public BundleTooltip(BundleView view) {
        this.view = view;
    }

    private int rows() {
        return Mth.positiveCeilDiv(Math.min(CELLS, this.view.items().size()), COLUMNS);
    }

    private int bodyHeight(Font font) {
        return this.view.items().isEmpty() ? font.split(DESCRIPTION, WIDTH).size() * font.lineHeight : this.rows() * CELL;
    }

    @Override
    public int getHeight() {
        return this.bodyHeight(Minecraft.getInstance().font) + BAR_HEIGHT + 2 * BAR_MARGIN;
    }

    @Override
    public int getWidth(Font font) {
        return WIDTH;
    }

    @Override
    public void renderImage(Font font, int x, int y, PoseStack pose, ItemRenderer items, int depth) {
        GuiGraphics graphics = new GuiGraphics(pose, depth);
        if (this.view.items().isEmpty()) {
            graphics.drawWordWrap(font, DESCRIPTION, x, y, WIDTH, GRAY);
        } else {
            this.drawItems(font, x, y, graphics);
        }
        this.drawBar(font, x, y + this.bodyHeight(font) + BAR_MARGIN, graphics);
        ItemStack chosen = this.view.chosen() < 0 || this.view.chosen() >= this.view.items().size() ? ItemStack.EMPTY : this.view.items().get(this.view.chosen());
        if (!chosen.isEmpty()) {
            Component name = chosen.getHoverName().copy().withStyle(chosen.getRarity().getStyleModifier());
            graphics.renderTooltip(font, name, x + WIDTH / 2 - 12 - font.width(name) / 2, y - 15);
        }
    }

    /** The newest item comes first, the last cell of an overfull bundle counts what is not shown. */
    private void drawItems(Font font, int x, int y, GuiGraphics graphics) {
        List<ItemStack> items = this.view.items();
        int shown = BundleActions.shown(items.size());
        int next = shown - 1;
        for (int cell = this.rows() * COLUMNS - 1; cell >= 0; cell--) {
            int left = x + cell % COLUMNS * CELL;
            int top = y + cell / COLUMNS * CELL;
            if (items.size() > CELLS && cell == this.rows() * COLUMNS - 1) {
                int hidden = items.stream().skip(shown).mapToInt(ItemStack::getCount).sum();
                graphics.drawCenteredString(font, "+" + hidden, left + CELL / 2, top + 10, 0xFFFFFFFF);
            } else if (next >= 0) {
                this.drawItem(font, left, top, items, next--, graphics);
            }
        }
    }

    private void drawItem(Font font, int x, int y, List<ItemStack> items, int index, GuiGraphics graphics) {
        boolean chosen = index == this.view.chosen();
        RenderSystem.enableBlend();
        graphics.blit(TEXTURE, x, y, chosen ? 32 : 0, 16, CELL, CELL);
        graphics.renderItem(items.get(index), x + 4, y + 4);
        graphics.renderItemDecorations(font, items.get(index), x + 4, y + 4);
        if (chosen) {
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, 0.0F, 200.0F);
            RenderSystem.enableBlend();
            graphics.blit(TEXTURE, x, y, 64, 16, CELL, CELL);
            graphics.pose().popPose();
        }
    }

    private void drawBar(Font font, int x, int y, GuiGraphics graphics) {
        boolean full = this.view.weight() >= BundleActions.CAPACITY;
        int length = Mth.clamp(this.view.weight() * (WIDTH - 2) / BundleActions.CAPACITY, 0, WIDTH - 2);
        if (length > 0) {
            graphics.blitNineSliced(TEXTURE, x + 1, y, length, BAR_HEIGHT, 2, 6, 6, full ? 24 : 16, 0);
        }
        graphics.blitNineSliced(TEXTURE, x, y, WIDTH, BAR_HEIGHT, 2, 12, 12, 0, 0);
        if (full || this.view.items().isEmpty()) {
            graphics.drawCenteredString(font, full ? FULL : EMPTY, x + WIDTH / 2, y + 3, 0xFFFFFFFF);
        }
    }
}
