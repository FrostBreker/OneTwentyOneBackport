package fr.frostbreker.onetwentyone.gui;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import fr.frostbreker.onetwentyone.network.PacketToggleCrafterSlot;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Slot;
import net.minecraft.util.ResourceLocation;

public class GuiCrafter extends GuiContainer {
    private static final ResourceLocation BG = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/gui/container/crafter.png");
    private static final ResourceLocation DISABLED_SLOT = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/gui/container/crafter/disabled_slot.png");
    private static final ResourceLocation ARROW = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/gui/container/crafter/unpowered_redstone.png");

    private final ContainerCrafter crafterContainer;

    public GuiCrafter(ContainerCrafter container) {
        super(container);
        this.crafterContainer = container;
    }

    @Override
    protected void handleMouseClick(Slot slotIn, int slotId, int mouseButton, ClickType type) {
        if (slotIn != null && slotIn.slotNumber < 9 && !slotIn.getHasStack() && mc.player.inventory.getItemStack().isEmpty()) {
            ModNetwork.CHANNEL.sendToServer(new PacketToggleCrafterSlot(slotIn.slotNumber));
            return;
        }
        super.handleMouseClick(slotIn, slotId, mouseButton, type);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        this.renderHoveredToolTip(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        int x = (this.width - this.xSize) / 2;
        int y = (this.height - this.ySize) / 2;
        this.mc.getTextureManager().bindTexture(BG);
        this.drawTexturedModalRect(x, y, 0, 0, this.xSize, this.ySize);

        this.mc.getTextureManager().bindTexture(ARROW);
        Gui.drawModalRectWithCustomSizedTexture(x + 97, y + 36, 0, 0, 16, 16, 16, 16);

        this.mc.getTextureManager().bindTexture(DISABLED_SLOT);
        for (int i = 0; i < 9; i++) {
            if (crafterContainer.isSlotDisabled(i)) {
                int col = i % 3;
                int row = i / 3;
                Gui.drawModalRectWithCustomSizedTexture(x + 25 + col * 18, y + 16 + row * 18, 0, 0, 18, 18, 18, 18);
            }
        }
    }
}
