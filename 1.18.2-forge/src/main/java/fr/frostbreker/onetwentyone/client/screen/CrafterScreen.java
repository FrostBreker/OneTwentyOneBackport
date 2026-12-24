package fr.frostbreker.onetwentyone.client.screen;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.screen.GuiGraphics;
import fr.frostbreker.onetwentyone.menu.CrafterMenu;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;

public class CrafterScreen extends AbstractContainerScreen<CrafterMenu> {
    private static final ResourceLocation BACKGROUND = OneTwentyOneMod.id("textures/gui/container/crafter.png");
    private static final ResourceLocation CLOSED_SLOT = OneTwentyOneMod.id("textures/gui/container/crafter/disabled_slot.png");
    private static final ResourceLocation POWERED = OneTwentyOneMod.id("textures/gui/container/crafter/powered_redstone.png");
    private static final ResourceLocation UNPOWERED = OneTwentyOneMod.id("textures/gui/container/crafter/unpowered_redstone.png");
    private static final Component CLOSE_TOOLTIP = new TranslatableComponent("gui.onetwentyone.togglable_slot");

    private final Player player;

    public CrafterScreen(CrafterMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.player = inventory.player;
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
    }

    @Override
    protected void slotClicked(Slot slot, int index, int button, ClickType click) {
        if (slot instanceof CrafterMenu.GridSlot && !slot.hasItem() && !this.player.isSpectator()) {
            boolean isClosed = this.menu.isSlotDisabled(index);
            if (click == ClickType.PICKUP) {
                if (isClosed) {
                    this.changeSlot(index, true);
                } else if (this.menu.getCarried().isEmpty()) {
                    this.changeSlot(index, false);
                }
            } else if (click == ClickType.SWAP && isClosed && !this.player.getInventory().getItem(button).isEmpty()) {
                this.changeSlot(index, true);
            }
        }
        super.slotClicked(slot, index, button, click);
    }

    private void changeSlot(int slot, boolean open) {
        this.menu.setSlotState(slot, open);
        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, CrafterMenu.button(slot, open));
        this.player.playSound(SoundEvents.UI_BUTTON_CLICK, 0.4F, open ? 1.0F : 0.75F);
    }

    @Override
    public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(pose);
        super.render(pose, mouseX, mouseY, partialTick);
        GuiGraphics graphics = new GuiGraphics(pose);
        graphics.blit(this.menu.isPowered() ? POWERED : UNPOWERED, this.width / 2 + 9, this.height / 2 - 48, 0, 0, 16, 16, 16, 16);
        this.renderTooltip(pose, mouseX, mouseY);
        if (this.hoveredSlot instanceof CrafterMenu.GridSlot && !this.menu.isSlotDisabled(this.hoveredSlot.index) && this.menu.getCarried().isEmpty()
                && !this.hoveredSlot.hasItem() && !this.player.isSpectator()) {
            graphics.renderTooltip(this.font, CLOSE_TOOLTIP, mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(PoseStack pose, float partialTick, int mouseX, int mouseY) {
        GuiGraphics graphics = new GuiGraphics(pose);
        graphics.blit(BACKGROUND, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
        for (int slot = 0; slot < 9; slot++) {
            if (this.menu.isSlotDisabled(slot)) {
                graphics.blit(CLOSED_SLOT, this.leftPos + 25 + slot % 3 * 18, this.topPos + 16 + slot / 3 * 18, 0, 0, 18, 18, 18, 18);
            }
        }
    }
}
