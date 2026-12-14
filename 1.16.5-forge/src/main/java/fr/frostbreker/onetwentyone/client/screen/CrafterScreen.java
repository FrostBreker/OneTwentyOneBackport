package fr.frostbreker.onetwentyone.client.screen;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.menu.CrafterMenu;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.ClickType;
import net.minecraft.inventory.container.Slot;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;

public class CrafterScreen extends ContainerScreen<CrafterMenu> {
    private static final ResourceLocation BG_TEXTURE = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/gui/container/crafter.png");
    private static final ResourceLocation DISABLED_SLOT_TEX = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/gui/container/crafter/disabled_slot.png");
    private static final ResourceLocation UNPOWERED_ARROW_TEX = new ResourceLocation(OneTwentyOneMod.MOD_ID, "textures/gui/container/crafter/unpowered_redstone.png");

    public CrafterScreen(CrafterMenu menu, PlayerInventory playerInventory, ITextComponent title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
    }

    @Override
    protected void slotClicked(Slot slot, int slotId, int mouseButton, ClickType type) {
        if (slot != null && slot.index < 9 && !slot.hasItem() && this.minecraft != null
                && this.minecraft.player != null && this.minecraft.player.inventory.getCarried().isEmpty()
                && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, slot.index);
            return;
        }
        super.slotClicked(slot, slotId, mouseButton, type);
    }

    @Override
    public void render(MatrixStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(poseStack);
        super.render(poseStack, mouseX, mouseY, partialTick);
        this.renderTooltip(poseStack, mouseX, mouseY);
    }

    @Override
    protected void renderBg(MatrixStack poseStack, float partialTick, int mouseX, int mouseY) {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        this.minecraft.getTextureManager().bind(BG_TEXTURE);
        this.blit(poseStack, x, y, 0, 0, this.imageWidth, this.imageHeight);

        this.minecraft.getTextureManager().bind(UNPOWERED_ARROW_TEX);
        blit(poseStack, x + 97, y + 36, 0, 0, 16, 16, 16, 16);

        this.minecraft.getTextureManager().bind(DISABLED_SLOT_TEX);
        for (int i = 0; i < 9; i++) {
            if (this.menu.isSlotDisabled(i)) {
                int col = i % 3;
                int row = i / 3;
                blit(poseStack, x + 25 + col * 18, y + 16 + row * 18, 0, 0, 18, 18, 18, 18);
            }
        }
    }
}
