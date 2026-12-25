package fr.frostbreker.onetwentyone.client.screen;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.menu.CrafterMenu;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Slot;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

@SideOnly(Side.CLIENT)
public class CrafterScreen extends GuiContainer {
    private static final ResourceLocation BACKGROUND = OneTwentyOneMod.id("textures/gui/container/crafter.png");
    private static final ResourceLocation CLOSED_SLOT = OneTwentyOneMod.id("textures/gui/container/crafter/disabled_slot.png");
    private static final ResourceLocation POWERED = OneTwentyOneMod.id("textures/gui/container/crafter/powered_redstone.png");
    private static final ResourceLocation UNPOWERED = OneTwentyOneMod.id("textures/gui/container/crafter/unpowered_redstone.png");
    private static final String CLOSE_TOOLTIP = "gui.onetwentyone.togglable_slot";
    private static final int TITLE = 4210752;
    private final CrafterMenu menu;
    private final InventoryPlayer bag;

    public CrafterScreen(CrafterMenu menu, InventoryPlayer bag) {
        super(menu);
        this.menu = menu;
        this.bag = bag;
    }

    @Override
    protected void handleMouseClick(@Nullable Slot slot, int index, int button, ClickType click) {
        if (slot instanceof CrafterMenu.GridSlot && !slot.getHasStack() && !this.bag.player.isSpectator()) {
            boolean closed = this.menu.isSlotDisabled(index);
            if (click == ClickType.PICKUP) {
                if (closed) {
                    this.changeSlot(index, true);
                } else if (this.bag.getItemStack().isEmpty()) {
                    this.changeSlot(index, false);
                }
            } else if (click == ClickType.SWAP && closed && !this.bag.getStackInSlot(button).isEmpty()) {
                this.changeSlot(index, true);
            }
        }
        super.handleMouseClick(slot, index, button, click);
    }

    private void changeSlot(int slot, boolean open) {
        this.menu.setSlotState(slot, open);
        this.mc.playerController.sendEnchantPacket(this.menu.windowId, CrafterMenu.button(slot, open));
        this.bag.player.playSound(SoundEvents.UI_BUTTON_CLICK, 0.4F, open ? 1.0F : 0.75F);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTick) {
        this.drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTick);
        this.renderHoveredToolTip(mouseX, mouseY);
        Slot slot = this.getSlotUnderMouse();
        if (slot instanceof CrafterMenu.GridSlot && !this.menu.isSlotDisabled(slot.slotNumber) && this.bag.getItemStack().isEmpty() && !slot.getHasStack()
                && !this.bag.player.isSpectator()) {
            this.drawHoveringText(I18n.format(CLOSE_TOOLTIP), mouseX, mouseY);
        }
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = this.menu.crafter().getDisplayName().getFormattedText();
        this.fontRenderer.drawString(title, (this.xSize - this.fontRenderer.getStringWidth(title)) / 2, 6, TITLE);
        this.fontRenderer.drawString(this.bag.getDisplayName().getFormattedText(), 8, this.ySize - 94, TITLE);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTick, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GuiGraphics graphics = new GuiGraphics();
        graphics.blit(BACKGROUND, this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
        graphics.blit(this.menu.isPowered() ? POWERED : UNPOWERED, this.guiLeft + 97, this.guiTop + 35, 0, 0, 16, 16, 16, 16);
        for (int slot = 0; slot < 9; slot++) {
            if (this.menu.isSlotDisabled(slot)) {
                graphics.blit(CLOSED_SLOT, this.guiLeft + 25 + slot % 3 * 18, this.guiTop + 16 + slot / 3 * 18, 0, 0, 18, 18, 18, 18);
            }
        }
    }
}
