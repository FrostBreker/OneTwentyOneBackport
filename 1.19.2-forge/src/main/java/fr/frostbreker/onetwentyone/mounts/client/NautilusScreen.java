package fr.frostbreker.onetwentyone.mounts.client;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.client.screen.GuiGraphics;
import fr.frostbreker.onetwentyone.mounts.nautilus.NautilusMenu;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/** Shows a nautilus next to its saddle and its armor. */
public class NautilusScreen extends AbstractContainerScreen<NautilusMenu> {
    private static final ResourceLocation BACKGROUND = OneTwentyOneMod.id("textures/gui/container/nautilus.png");
    private static final ResourceLocation EMPTY_SLOT = OneTwentyOneMod.id("textures/gui/container/slot.png");
    private static final ResourceLocation SADDLE = OneTwentyOneMod.id("textures/gui/container/slot/saddle.png");
    private static final ResourceLocation ARMOR = OneTwentyOneMod.id("textures/gui/container/slot/nautilus_armor_inventory.png");

    public NautilusScreen(NautilusMenu menu, Inventory bag, Component title) {
        super(menu, bag, title);
    }

    @Override
    protected void renderBg(PoseStack pose, float partialTick, int mouseX, int mouseY) {
        GuiGraphics graphics = new GuiGraphics(pose);
        graphics.blit(BACKGROUND, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
        this.drawSlot(graphics, 0, SADDLE);
        this.drawSlot(graphics, 1, ARMOR);
        if (this.menu.getNautilus() != null) {
            InventoryScreen.renderEntityInInventory(this.leftPos + 52, this.topPos + 60, 17, this.leftPos + 51 - mouseX, this.topPos + 45 - mouseY, this.menu.getNautilus());
        }
    }

    private void drawSlot(GuiGraphics graphics, int index, ResourceLocation hint) {
        Slot slot = this.menu.getSlot(index);
        graphics.blit(EMPTY_SLOT, this.leftPos + slot.x - 1, this.topPos + slot.y - 1, 0.0F, 0.0F, 18, 18, 18, 18);
        if (!slot.hasItem()) {
            graphics.blit(hint, this.leftPos + slot.x, this.topPos + slot.y, 0.0F, 0.0F, 16, 16, 16, 16);
        }
    }

    @Override
    public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(pose);
        super.render(pose, mouseX, mouseY, partialTick);
        this.renderTooltip(pose, mouseX, mouseY);
    }
}
