package fr.frostbreker.onetwentyone.mounts.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.mounts.nautilus.AbstractNautilus;
import fr.frostbreker.onetwentyone.mounts.nautilus.NautilusMenu;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Shows a nautilus next to its saddle and its armor. */
@SideOnly(Side.CLIENT)
public class NautilusScreen extends GuiContainer {
    private static final ResourceLocation BACKGROUND = OneTwentyOneMod.id("textures/gui/container/nautilus.png");
    private static final ResourceLocation EMPTY_SLOT = OneTwentyOneMod.id("textures/gui/container/slot.png");
    private static final ResourceLocation SADDLE = OneTwentyOneMod.id("textures/gui/container/slot/saddle.png");
    private static final ResourceLocation ARMOR = OneTwentyOneMod.id("textures/gui/container/slot/nautilus_armor_inventory.png");
    private static final int TITLE = 4210752;
    private final AbstractNautilus nautilus;
    private final InventoryPlayer bag;

    public NautilusScreen(NautilusMenu menu, InventoryPlayer bag) {
        super(menu);
        this.nautilus = menu.getNautilus();
        this.bag = bag;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        this.fontRenderer.drawString(this.nautilus.getDisplayName().getUnformattedText(), 8, 6, TITLE);
        this.fontRenderer.drawString(this.bag.getDisplayName().getUnformattedText(), 8, this.ySize - 94, TITLE);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTick, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(BACKGROUND);
        this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
        this.drawSlot(0, SADDLE);
        this.drawSlot(1, ARMOR);
        GuiInventory.drawEntityOnScreen(this.guiLeft + 52, this.guiTop + 60, 17, this.guiLeft + 51 - mouseX, this.guiTop + 45 - mouseY, this.nautilus);
    }

    private void drawSlot(int index, ResourceLocation hint) {
        Slot slot = this.inventorySlots.getSlot(index);
        int x = this.guiLeft + slot.xPos;
        int y = this.guiTop + slot.yPos;
        this.mc.getTextureManager().bindTexture(EMPTY_SLOT);
        drawModalRectWithCustomSizedTexture(x - 1, y - 1, 0.0F, 0.0F, 18, 18, 18.0F, 18.0F);
        if (!slot.getHasStack()) {
            this.mc.getTextureManager().bindTexture(hint);
            drawModalRectWithCustomSizedTexture(x, y, 0.0F, 0.0F, 16, 16, 16.0F, 16.0F);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTick) {
        this.drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTick);
        this.renderHoveredToolTip(mouseX, mouseY);
    }
}
