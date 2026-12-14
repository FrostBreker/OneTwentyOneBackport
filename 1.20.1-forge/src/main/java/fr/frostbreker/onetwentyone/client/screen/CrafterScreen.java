package fr.frostbreker.onetwentyone.client.screen;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.menu.CrafterMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;

/**
 * Official 1.21 Crafter GUI screen using crafter.png, disabled_slot.png, and redstone arrow sprite.
 */
public class CrafterScreen extends AbstractContainerScreen<CrafterMenu> {
    private static final ResourceLocation BG_TEXTURE = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/gui/container/crafter.png");
    private static final ResourceLocation DISABLED_SLOT_TEX = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/gui/container/crafter/disabled_slot.png");
    private static final ResourceLocation UNPOWERED_ARROW_TEX = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/gui/container/crafter/unpowered_redstone.png");

    public CrafterScreen(CrafterMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
    }

    @Override
    protected void slotClicked(Slot slot, int slotId, int mouseButton, ClickType type) {
        if (slot != null && slot.index < 9 && !slot.hasItem() && this.menu.getCarried().isEmpty()
                && this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, slot.index);
            return;
        }
        super.slotClicked(slot, slotId, mouseButton, type);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        graphics.blit(BG_TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);

        // Redstone arrow between 3x3 grid and result preview slot
        graphics.blit(UNPOWERED_ARROW_TEX, x + 97, y + 36, 0, 0, 16, 16, 16, 16);

        // Official disabled_slot sprite on locked Crafter slots
        for (int i = 0; i < 9; i++) {
            if (this.menu.isSlotDisabled(i)) {
                int col = i % 3;
                int row = i / 3;
                int sx = x + 25 + col * 18;
                int sy = y + 16 + row * 18;
                graphics.blit(DISABLED_SLOT_TEX, sx, sy, 0, 0, 18, 18, 18, 18);
            }
        }
    }
}
