package fr.frostbreker.onetwentyone.menu;

import fr.frostbreker.onetwentyone.block.CrafterBlock;
import fr.frostbreker.onetwentyone.block.entity.CrafterBlockEntity;
import fr.frostbreker.onetwentyone.init.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;

/** The screen of the crafter: its grid, the inventory of the player and a view of the result, which nobody can take. */
public class CrafterMenu extends AbstractContainerMenu implements ContainerListener {
    private static final int GRID = CrafterBlockEntity.SLOT_COUNT;
    private static final int INVENTORY_END = 45;
    private static final int POWERED = 9;

    private final CraftingContainer container;
    private final ContainerData data;
    private final Player player;
    private final ResultContainer result = new ResultContainer();

    public CrafterMenu(int id, Inventory inventory, FriendlyByteBuf extra) {
        super(ModMenuTypes.CRAFTER.get(), id);
        this.player = inventory.player;
        this.data = new SimpleContainerData(CrafterBlockEntity.DATA_COUNT);
        this.container = new TransientCraftingContainer(this, 3, 3);
        this.addSlots(inventory);
    }

    public CrafterMenu(int id, Inventory inventory, CraftingContainer container, ContainerData data) {
        super(ModMenuTypes.CRAFTER.get(), id);
        this.player = inventory.player;
        this.data = data;
        this.container = container;
        container.startOpen(this.player);
        this.addSlots(inventory);
        this.addSlotListener(this);
    }

    private void addSlots(Inventory inventory) {
        for (int slot = 0; slot < GRID; slot++) {
            this.addSlot(new GridSlot(slot, 26 + slot % 3 * 18, 17 + slot / 3 * 18));
        }
        for (int slot = 0; slot < 27; slot++) {
            this.addSlot(new Slot(inventory, slot + 9, 8 + slot % 9 * 18, 84 + slot / 9 * 18));
        }
        for (int slot = 0; slot < 9; slot++) {
            this.addSlot(new Slot(inventory, slot, 8 + slot * 18, 142));
        }
        this.addSlot(new Slot(this.result, 0, 134, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public boolean mayPickup(Player player) {
                return false;
            }
        });
        this.addDataSlots(this.data);
        this.refreshResult();
    }

    public boolean isSlotDisabled(int slot) {
        return slot >= 0 && slot < GRID && this.data.get(slot) == 1;
    }

    public boolean isPowered() {
        return this.data.get(POWERED) == 1;
    }

    /** Used by the screen, before the server answers. */
    public void setSlotState(int slot, boolean open) {
        this.data.set(slot, open ? 0 : 1);
        this.broadcastChanges();
    }

    /** The number of the button that opens or closes a slot. */
    public static int button(int slot, boolean open) {
        return open ? slot : slot + GRID;
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button < 0 || button >= GRID * 2 || player.isSpectator() || !(this.container instanceof CrafterBlockEntity crafter)) {
            return false;
        }
        crafter.setSlotState(button % GRID, button < GRID);
        return true;
    }

    private void refreshResult() {
        if (this.player instanceof ServerPlayer serverPlayer) {
            this.result.setItem(0, CrafterBlock.findRecipe(serverPlayer.level(), this.container)
                    .map(recipe -> recipe.assemble(this.container, serverPlayer.level().registryAccess())).orElse(ItemStack.EMPTY));
        }
    }

    @Override
    public void slotChanged(AbstractContainerMenu menu, int slot, ItemStack stack) {
        this.refreshResult();
    }

    @Override
    public void dataChanged(AbstractContainerMenu menu, int index, int value) {
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem() || index == INVENTORY_END) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        if (index < GRID ? !this.moveItemStackTo(stack, GRID, INVENTORY_END, true) : !this.moveItemStackTo(stack, 0, GRID, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == before.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return before;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    /** A slot of the grid. It takes nothing while it is closed. */
    public final class GridSlot extends Slot {
        private GridSlot(int slot, int x, int y) {
            super(CrafterMenu.this.container, slot, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return !CrafterMenu.this.isSlotDisabled(this.index) && super.mayPlace(stack);
        }

        @Override
        public void setChanged() {
            super.setChanged();
            CrafterMenu.this.slotsChanged(this.container);
        }
    }
}
