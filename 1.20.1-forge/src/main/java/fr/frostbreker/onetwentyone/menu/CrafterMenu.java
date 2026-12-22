package fr.frostbreker.onetwentyone.menu;

import fr.frostbreker.onetwentyone.block.entity.CrafterBlockEntity;
import fr.frostbreker.onetwentyone.init.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * Menu for the 1.21 Crafter using the official 1.21 layout:
 * 3x3 grid at (26, 17), live non-interactive result preview at (134, 35), and player inventory.
 */
public class CrafterMenu extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;
    private final ResultContainer resultContainer = new ResultContainer();
    private final Level level;

    public CrafterMenu(int containerId, Inventory playerInv, FriendlyByteBuf extraData) {
        this(containerId, playerInv, new SimpleContainer(CrafterBlockEntity.SLOT_COUNT), new SimpleContainerData(CrafterBlockEntity.SLOT_COUNT));
    }

    public CrafterMenu(int containerId, Inventory playerInv, Container container, ContainerData data) {
        super(ModMenuTypes.CRAFTER.get(), containerId);
        this.container = container;
        this.data = data;
        this.level = playerInv.player.level();

        // 3x3 Crafter grid aligned to official 1.21 crafter.png (26, 17)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int slotIndex = col + row * 3;
                this.addSlot(new Slot(container, slotIndex, 26 + col * 18, 17 + row * 18) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return !isSlotDisabled(slotIndex);
                    }

                    @Override
                    public void setChanged() {
                        super.setChanged();
                        refreshResultPreview();
                    }
                });
            }
        }

        // Non-interactive result preview slot (index 9) at (134, 35)
        this.addSlot(new Slot(resultContainer, 0, 134, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public boolean mayPickup(Player player) {
                return false;
            }
        });

        // Player inventory
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }

        // Hotbar
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInv, col, 8 + col * 18, 142));
        }

        this.addDataSlots(data);
        refreshResultPreview();
    }

    public void refreshResultPreview() {
        CraftingContainer tmp = new TransientCraftingContainer(this, 3, 3);
        for (int i = 0; i < CrafterBlockEntity.SLOT_COUNT; i++) {
            tmp.setItem(i, container.getItem(i));
        }
        ItemStack preview = level.getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, tmp, level)
                .map(recipe -> recipe.assemble(tmp, level.registryAccess()))
                .orElse(ItemStack.EMPTY);
        resultContainer.setItem(0, preview);
    }

    /**
     * The preview grid built by {@link #refreshResultPreview()} reports every change to this menu. The default
     * reaction refreshes the menu, which builds the preview again and never ends.
     */
    @Override
    public void slotsChanged(Container changed) {
    }

    public boolean isSlotDisabled(int slot) {
        return slot >= 0 && slot < CrafterBlockEntity.SLOT_COUNT && data.get(slot) != 0;
    }

    @Override
    public void broadcastChanges() {
        refreshResultPreview();
        super.broadcastChanges();
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id >= 0 && id < CrafterBlockEntity.SLOT_COUNT && container instanceof CrafterBlockEntity crafter) {
            crafter.toggleSlotDisabled(id);
            return true;
        }
        return false;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem() && index != 9) {
            ItemStack stack = slot.getItem();
            copy = stack.copy();
            if (index < CrafterBlockEntity.SLOT_COUNT) {
                if (!this.moveItemStackTo(stack, 10, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(stack, 0, CrafterBlockEntity.SLOT_COUNT, false)) {
                return ItemStack.EMPTY;
            }

            if (stack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            refreshResultPreview();
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }
}
