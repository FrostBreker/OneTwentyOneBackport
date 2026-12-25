package fr.frostbreker.onetwentyone.bundle;

import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.compat.Cliffs;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockShulkerBox;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.stats.StatList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** How bundles behave since 1.21.2: a left click packs, a right click unpacks, the wheel chooses, and the use key empties them bit by bit. */
public final class BundleActions {
    public static final int CAPACITY = 64;
    public static final int NONE = -1;
    private static final int BUNDLE_WEIGHT = 4;
    private static final int GRID_WIDTH = 4;
    private static final int GRID_CELLS = 12;
    private static final int USE_TIME = 200;
    private static final int TICKS_AFTER_FIRST_THROW = 10;
    private static final int TICKS_BETWEEN_THROWS = 2;
    private static final String ITEMS = "Items";
    /** The chosen item is not part of the stack: it is forgotten with it, and it makes no difference when stacks are compared. */
    private static final Map<ItemStack, Integer> CHOSEN = Collections.synchronizedMap(new WeakHashMap<>());

    private BundleActions() {
    }

    // ---- contents ----

    public static List<ItemStack> contents(ItemStack bundle) {
        List<ItemStack> items = new ArrayList<>();
        NBTTagCompound tag = bundle.getTagCompound();
        if (tag != null) {
            for (NBTBase item : tag.getTagList(ITEMS, Constants.NBT.TAG_COMPOUND)) {
                items.add(new ItemStack((NBTTagCompound) item));
            }
        }
        return items;
    }

    private static void store(ItemStack bundle, List<ItemStack> items) {
        if (items.isEmpty()) {
            NBTTagCompound tag = bundle.getTagCompound();
            if (tag != null) {
                tag.removeTag(ITEMS);
                if (tag.isEmpty()) {
                    bundle.setTagCompound(null);
                }
            }
            return;
        }
        NBTTagList list = new NBTTagList();
        items.forEach(item -> list.appendTag(item.writeToNBT(new NBTTagCompound())));
        C.getOrCreateTag(bundle).setTag(ITEMS, list);
    }

    private static int weightOfOne(ItemStack stack) {
        if (stack.getItem() instanceof BundleItem) {
            return BUNDLE_WEIGHT + weight(stack);
        }
        return CAPACITY / stack.getMaxStackSize();
    }

    public static int weight(ItemStack bundle) {
        return contents(bundle).stream().mapToInt(item -> weightOfOne(item) * item.getCount()).sum();
    }

    private static int room(ItemStack bundle, ItemStack stack) {
        return Math.max(0, (CAPACITY - weight(bundle)) / Math.max(1, weightOfOne(stack)));
    }

    /** Takes from the stack what fits into the bundle. */
    private static int insert(ItemStack bundle, ItemStack stack) {
        if (stack.isEmpty() || !fits(stack)) {
            return 0;
        }
        int count = Math.min(stack.getCount(), room(bundle, stack));
        if (count == 0) {
            return 0;
        }
        List<ItemStack> items = contents(bundle);
        ItemStack added = stack.splitStack(count);
        if (added.isStackable()) {
            for (ItemStack item : items) {
                if (Later.isSameItemSameTags(item, added)) {
                    items.remove(item);
                    added.grow(item.getCount());
                    break;
                }
            }
        }
        items.add(0, added);
        store(bundle, items);
        return count;
    }

    private static ItemStack removeOne(ItemStack bundle) {
        List<ItemStack> items = contents(bundle);
        if (items.isEmpty()) {
            return ItemStack.EMPTY;
        }
        int chosen = chosen(bundle);
        ItemStack removed = items.remove(chosen < 0 || chosen >= items.size() ? 0 : chosen);
        store(bundle, items);
        choose(bundle, NONE);
        return removed;
    }

    // ---- the chosen item ----

    public static int chosen(ItemStack bundle) {
        return CHOSEN.getOrDefault(bundle, NONE);
    }

    public static ItemStack chosenItem(ItemStack bundle) {
        int chosen = chosen(bundle);
        if (chosen == NONE) {
            return ItemStack.EMPTY;
        }
        List<ItemStack> items = contents(bundle);
        return chosen < items.size() ? items.get(chosen) : ItemStack.EMPTY;
    }

    /** Choosing the same item twice drops the choice. */
    public static void choose(ItemStack bundle, int index) {
        if (index >= 0 && index < contents(bundle).size() && chosen(bundle) != index) {
            CHOSEN.put(bundle, index);
        } else {
            CHOSEN.remove(bundle);
        }
    }

    /** The last cell counts what is not shown, and the first row may be incomplete. */
    public static int shown(int size) {
        int cells = size > GRID_CELLS ? GRID_CELLS - 1 : GRID_CELLS;
        int lastRow = size % GRID_WIDTH;
        return Math.min(size, cells - (lastRow == 0 ? 0 : GRID_WIDTH - lastRow));
    }

    /** Boxes with contents of their own stay outside. */
    private static boolean fits(ItemStack stack) {
        return !(stack.getItem() instanceof ItemBlock item && item.getBlock() instanceof BlockShulkerBox);
    }

    // ---- clicks in a menu ----

    private static ItemStack take(Slot slot, int count, EntityPlayer player) {
        // What a crafting grid gives cannot be split.
        if (count <= 0 || !slot.canTakeStack(player) || count < slot.getStack().getCount() && !slot.isItemValid(slot.getStack())) {
            return ItemStack.EMPTY;
        }
        ItemStack taken = slot.decrStackSize(count);
        if (!taken.isEmpty()) {
            if (slot.getStack().isEmpty()) {
                slot.putStack(ItemStack.EMPTY);
            }
            slot.onTake(player, taken);
        }
        return taken;
    }

    private static ItemStack put(Slot slot, ItemStack stack) {
        if (slot.isItemValid(stack)) {
            slot.putStack(stack.splitStack(Math.min(stack.getCount(), slot.getItemStackLimit(stack))));
        }
        return stack;
    }

    /** Whether a click on this slot concerns a bundle. */
    public static boolean concerns(Slot slot, ItemStack carried, boolean right) {
        if (!Bundles.isEnabled()) {
            return false;
        }
        if (carried.getItem() instanceof BundleItem) {
            return right ? !slot.getHasStack() : slot.getHasStack();
        }
        return slot.getStack().getItem() instanceof BundleItem && right == carried.isEmpty();
    }

    public static void click(Slot slot, boolean right, EntityPlayer player) {
        ItemStack carried = player.inventory.getItemStack();
        if (!concerns(slot, carried, right)) {
            return;
        }
        if (carried.getItem() instanceof BundleItem) {
            clickSlot(carried, slot, right, player);
        } else {
            clickBundle(slot.getStack(), carried, slot, right, player);
        }
        slot.onSlotChanged();
    }

    /** A click on a slot with the bundle on the cursor. */
    public static boolean clickSlot(ItemStack bundle, Slot slot, boolean right, EntityPlayer player) {
        ItemStack stack = slot.getStack();
        if (!right && !stack.isEmpty()) {
            boolean packed = fits(stack)
                    && insert(bundle, take(slot, Math.min(stack.getCount(), room(bundle, stack)), player)) > 0;
            play(player, packed ? Cliffs.sound("item.bundle.insert", SoundEvents.ITEM_ARMOR_EQUIP_LEATHER) : null);
        } else if (right && stack.isEmpty()) {
            ItemStack removed = removeOne(bundle);
            if (!removed.isEmpty()) {
                ItemStack rest = put(slot, removed);
                if (rest.isEmpty()) {
                    play(player, Cliffs.sound("item.bundle.remove_one", SoundEvents.ITEM_ARMOR_EQUIP_LEATHER));
                } else {
                    insert(bundle, rest);
                }
            }
        } else {
            return false;
        }
        player.openContainer.onCraftMatrixChanged(player.inventory);
        return true;
    }

    /** A click on the bundle in its slot. */
    public static boolean clickBundle(ItemStack bundle, ItemStack carried, Slot slot, boolean right, EntityPlayer player) {
        if (!right && !carried.isEmpty()) {
            play(player, slot.canTakeStack(player) && insert(bundle, carried) > 0 ? Cliffs.sound("item.bundle.insert", SoundEvents.ITEM_ARMOR_EQUIP_LEATHER) : null);
        } else if (right && carried.isEmpty()) {
            if (slot.canTakeStack(player)) {
                ItemStack removed = removeOne(bundle);
                if (!removed.isEmpty()) {
                    play(player, Cliffs.sound("item.bundle.remove_one", SoundEvents.ITEM_ARMOR_EQUIP_LEATHER));
                    player.inventory.setItemStack(removed);
                }
            }
        } else {
            choose(bundle, NONE);
            return false;
        }
        player.openContainer.onCraftMatrixChanged(player.inventory);
        return true;
    }

    private static void play(Entity player, SoundEvent sound) {
        if (sound == null) {
            player.playSound(ModSounds.BUNDLE_INSERT_FAIL.get(), 1.0F, 1.0F);
        } else {
            player.playSound(sound, 0.8F, 0.8F + player.world.rand.nextFloat() * 0.4F);
        }
    }

    // ---- the use key ----

    public static int useTime() {
        return USE_TIME;
    }

    public static void useTick(World level, EntityPlayer player, ItemStack bundle, int remaining) {
        if (remaining != USE_TIME && (remaining >= USE_TIME - TICKS_AFTER_FIRST_THROW || remaining % TICKS_BETWEEN_THROWS != 0)) {
            return;
        }
        ItemStack removed = removeOne(bundle);
        if (!removed.isEmpty()) {
            play(player, Cliffs.sound("item.bundle.remove_one", SoundEvents.ITEM_ARMOR_EQUIP_LEATHER));
            player.dropItem(removed, true);
            level.playSound(null, new BlockPos(player), Cliffs.sound("item.bundle.drop_contents", SoundEvents.ITEM_ARMOR_EQUIP_LEATHER), SoundCategory.PLAYERS, 0.8F, 0.8F + level.rand.nextFloat() * 0.4F);
            player.addStat(StatList.getObjectUseStats(bundle.getItem()));
        }
    }
}
