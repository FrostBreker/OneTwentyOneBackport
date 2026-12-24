package fr.frostbreker.onetwentyone.client.screen;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.screen.GuiGraphics;
import fr.frostbreker.onetwentyone.menu.CrafterMenu;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.ClickType;
import net.minecraft.inventory.container.Slot;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

public class CrafterScreen extends ContainerScreen<CrafterMenu> {
    private static final ResourceLocation BACKGROUND = OneTwentyOneMod.id("textures/gui/container/crafter.png");
    private static final ResourceLocation CLOSED_SLOT = OneTwentyOneMod.id("textures/gui/container/crafter/disabled_slot.png");
    private static final ResourceLocation POWERED = OneTwentyOneMod.id("textures/gui/container/crafter/powered_redstone.png");
    private static final ResourceLocation UNPOWERED = OneTwentyOneMod.id("textures/gui/container/crafter/unpowered_redstone.png");
    private static final ITextComponent CLOSE_TOOLTIP = new TranslationTextComponent("gui.onetwentyone.togglable_slot");

    private final PlayerEntity player;

    public CrafterScreen(CrafterMenu menu, PlayerInventory inventory, ITextComponent title) {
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
                } else if (Later.carried(this.player).isEmpty()) {
                    this.changeSlot(index, false);
                }
            } else if (click == ClickType.SWAP && isClosed && !this.player.inventory.getItem(button).isEmpty()) {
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
    public void render(MatrixStack pose, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(pose);
        super.render(pose, mouseX, mouseY, partialTick);
        GuiGraphics graphics = new GuiGraphics(pose);
        graphics.blit(this.menu.isPowered() ? POWERED : UNPOWERED, this.width / 2 + 9, this.height / 2 - 48, 0, 0, 16, 16, 16, 16);
        this.renderTooltip(pose, mouseX, mouseY);
        if (this.hoveredSlot instanceof CrafterMenu.GridSlot && !this.menu.isSlotDisabled(this.hoveredSlot.index) && Later.carried(this.player).isEmpty()
                && !this.hoveredSlot.hasItem() && !this.player.isSpectator()) {
            graphics.renderTooltip(this.font, CLOSE_TOOLTIP, mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(MatrixStack pose, float partialTick, int mouseX, int mouseY) {
        GuiGraphics graphics = new GuiGraphics(pose);
        graphics.blit(BACKGROUND, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
        for (int slot = 0; slot < 9; slot++) {
            if (this.menu.isSlotDisabled(slot)) {
                graphics.blit(CLOSED_SLOT, this.leftPos + 25 + slot % 3 * 18, this.topPos + 16 + slot / 3 * 18, 0, 0, 18, 18, 18, 18);
            }
        }
    }
}
