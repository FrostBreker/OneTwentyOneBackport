package fr.frostbreker.onetwentyone.bundle;

import fr.frostbreker.onetwentyone.compat.Cliffs;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.INBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.stats.Stats;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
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
        CompoundNBT tag = bundle.getTag();
        if (tag != null) {
            for (INBT item : tag.getList(ITEMS, Constants.NBT.TAG_COMPOUND)) {
                items.add(ItemStack.of((CompoundNBT) item));
            }
        }
        return items;
    }

    private static void store(ItemStack bundle, List<ItemStack> items) {
        if (items.isEmpty()) {
            bundle.removeTagKey(ITEMS);
            return;
        }
        ListNBT list = new ListNBT();
        items.forEach(item -> list.add(item.save(new CompoundNBT())));
        bundle.getOrCreateTag().put(ITEMS, list);
    }

    private static int weightOfOne(ItemStack stack) {
        if (stack.getItem() instanceof BundleItem) {
            return BUNDLE_WEIGHT + weight(stack);
        }
        if (Later.is(stack, Items.BEEHIVE) || Later.is(stack, Items.BEE_NEST)) {
            CompoundNBT hive = stack.getTagElement("BlockEntityTag");
            if (hive != null && !hive.getList("Bees", Constants.NBT.TAG_COMPOUND).isEmpty()) {
                return CAPACITY;
            }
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
        ItemStack added = stack.split(count);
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
        return !(stack.getItem() instanceof BlockItem item && item.getBlock() instanceof ShulkerBoxBlock);
    }

    // ---- clicks in a menu ----

    private static ItemStack take(Slot slot, int count, PlayerEntity player) {
        // What a crafting grid gives cannot be split.
        if (count <= 0 || !slot.mayPickup(player) || count < slot.getItem().getCount() && !slot.mayPlace(slot.getItem())) {
            return ItemStack.EMPTY;
        }
        ItemStack taken = slot.remove(count);
        if (!taken.isEmpty()) {
            if (slot.getItem().isEmpty()) {
                slot.set(ItemStack.EMPTY);
            }
            slot.onTake(player, taken);
        }
        return taken;
    }

    private static ItemStack put(Slot slot, ItemStack stack) {
        if (slot.mayPlace(stack)) {
            slot.set(stack.split(Math.min(stack.getCount(), slot.getMaxStackSize(stack))));
        }
        return stack;
    }

    /** A click on a slot with the bundle on the cursor. */
    public static boolean clickSlot(ItemStack bundle, Slot slot, boolean right, PlayerEntity player) {
        ItemStack stack = slot.getItem();
        if (!right && !stack.isEmpty()) {
            boolean packed = fits(stack)
                    && insert(bundle, take(slot, Math.min(stack.getCount(), room(bundle, stack)), player)) > 0;
            play(player, packed ? Cliffs.sound("item.bundle.insert", SoundEvents.ARMOR_EQUIP_LEATHER) : null);
        } else if (right && stack.isEmpty()) {
            ItemStack removed = removeOne(bundle);
            if (!removed.isEmpty()) {
                ItemStack rest = put(slot, removed);
                if (rest.isEmpty()) {
                    play(player, Cliffs.sound("item.bundle.remove_one", SoundEvents.ARMOR_EQUIP_LEATHER));
                } else {
                    insert(bundle, rest);
                }
            }
        } else {
            return false;
        }
        player.containerMenu.slotsChanged(player.inventory);
        return true;
    }

    /** A click on the bundle in its slot. */
    public static boolean clickBundle(ItemStack bundle, ItemStack carried, Slot slot, boolean right, PlayerEntity player) {
        if (!right && !carried.isEmpty()) {
            play(player, slot.mayPickup(player) && insert(bundle, carried) > 0 ? Cliffs.sound("item.bundle.insert", SoundEvents.ARMOR_EQUIP_LEATHER) : null);
        } else if (right && carried.isEmpty()) {
            if (slot.mayPickup(player)) {
                ItemStack removed = removeOne(bundle);
                if (!removed.isEmpty()) {
                    play(player, Cliffs.sound("item.bundle.remove_one", SoundEvents.ARMOR_EQUIP_LEATHER));
                    player.inventory.setCarried(removed);
                }
            }
        } else {
            choose(bundle, NONE);
            return false;
        }
        player.containerMenu.slotsChanged(player.inventory);
        return true;
    }

    private static void play(Entity player, SoundEvent sound) {
        if (sound == null) {
            player.playSound(ModSounds.BUNDLE_INSERT_FAIL.get(), 1.0F, 1.0F);
        } else {
            player.playSound(sound, 0.8F, 0.8F + player.level.getRandom().nextFloat() * 0.4F);
        }
    }

    // ---- the use key ----

    public static int useTime() {
        return USE_TIME;
    }

    public static void useTick(World level, PlayerEntity player, ItemStack bundle, int remaining) {
        if (remaining != USE_TIME && (remaining >= USE_TIME - TICKS_AFTER_FIRST_THROW || remaining % TICKS_BETWEEN_THROWS != 0)) {
            return;
        }
        ItemStack removed = removeOne(bundle);
        if (!removed.isEmpty()) {
            play(player, Cliffs.sound("item.bundle.remove_one", SoundEvents.ARMOR_EQUIP_LEATHER));
            player.drop(removed, true);
            level.playSound(null, player.blockPosition(), Cliffs.sound("item.bundle.drop_contents", SoundEvents.ARMOR_EQUIP_LEATHER), SoundCategory.PLAYERS, 0.8F, 0.8F + level.getRandom().nextFloat() * 0.4F);
            player.awardStat(Stats.ITEM_USED.get(bundle.getItem()));
        }
    }
}
