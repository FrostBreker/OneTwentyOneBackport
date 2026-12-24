package fr.frostbreker.onetwentyone.bundle;

import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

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
        CompoundTag tag = bundle.getTag();
        if (tag != null) {
            for (Tag item : tag.getList(ITEMS, Tag.TAG_COMPOUND)) {
                items.add(ItemStack.of((CompoundTag) item));
            }
        }
        return items;
    }

    private static void store(ItemStack bundle, List<ItemStack> items) {
        if (items.isEmpty()) {
            bundle.removeTagKey(ITEMS);
            return;
        }
        ListTag list = new ListTag();
        items.forEach(item -> list.add(item.save(new CompoundTag())));
        bundle.getOrCreateTag().put(ITEMS, list);
    }

    private static int weightOfOne(ItemStack stack) {
        if (stack.getItem() instanceof BundleItem) {
            return BUNDLE_WEIGHT + weight(stack);
        }
        if (stack.is(Items.BEEHIVE) || stack.is(Items.BEE_NEST)) {
            CompoundTag hive = BlockItem.getBlockEntityData(stack);
            if (hive != null && !hive.getList("Bees", Tag.TAG_COMPOUND).isEmpty()) {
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
        if (stack.isEmpty() || !stack.getItem().canFitInsideContainerItems()) {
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
                if (ItemStack.isSameItemSameTags(item, added)) {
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

    // ---- clicks in a menu ----

    /** A click on a slot with the bundle on the cursor. */
    public static boolean clickSlot(ItemStack bundle, Slot slot, ClickAction action, Player player) {
        ItemStack stack = slot.getItem();
        if (action == ClickAction.PRIMARY && !stack.isEmpty()) {
            boolean packed = stack.getItem().canFitInsideContainerItems()
                    && insert(bundle, slot.safeTake(stack.getCount(), room(bundle, stack), player)) > 0;
            play(player, packed ? SoundEvents.BUNDLE_INSERT : null);
        } else if (action == ClickAction.SECONDARY && stack.isEmpty()) {
            ItemStack removed = removeOne(bundle);
            if (!removed.isEmpty()) {
                ItemStack rest = slot.safeInsert(removed);
                if (rest.isEmpty()) {
                    play(player, SoundEvents.BUNDLE_REMOVE_ONE);
                } else {
                    insert(bundle, rest);
                }
            }
        } else {
            return false;
        }
        player.containerMenu.slotsChanged(player.getInventory());
        return true;
    }

    /** A click on the bundle in its slot. */
    public static boolean clickBundle(ItemStack bundle, ItemStack carried, Slot slot, ClickAction action, Player player, SlotAccess cursor) {
        if (action == ClickAction.PRIMARY && !carried.isEmpty()) {
            play(player, slot.allowModification(player) && insert(bundle, carried) > 0 ? SoundEvents.BUNDLE_INSERT : null);
        } else if (action == ClickAction.SECONDARY && carried.isEmpty()) {
            if (slot.allowModification(player)) {
                ItemStack removed = removeOne(bundle);
                if (!removed.isEmpty()) {
                    play(player, SoundEvents.BUNDLE_REMOVE_ONE);
                    cursor.set(removed);
                }
            }
        } else {
            choose(bundle, NONE);
            return false;
        }
        player.containerMenu.slotsChanged(player.getInventory());
        return true;
    }

    private static void play(Entity player, SoundEvent sound) {
        if (sound == null) {
            player.playSound(ModSounds.BUNDLE_INSERT_FAIL.get(), 1.0F, 1.0F);
        } else {
            player.playSound(sound, 0.8F, 0.8F + player.level().getRandom().nextFloat() * 0.4F);
        }
    }

    // ---- the use key ----

    public static int useTime() {
        return USE_TIME;
    }

    public static void useTick(Level level, Player player, ItemStack bundle, int remaining) {
        if (remaining != USE_TIME && (remaining >= USE_TIME - TICKS_AFTER_FIRST_THROW || remaining % TICKS_BETWEEN_THROWS != 0)) {
            return;
        }
        ItemStack removed = removeOne(bundle);
        if (!removed.isEmpty()) {
            play(player, SoundEvents.BUNDLE_REMOVE_ONE);
            player.drop(removed, true);
            level.playSound(null, player.blockPosition(), SoundEvents.BUNDLE_DROP_CONTENTS, SoundSource.PLAYERS, 0.8F, 0.8F + level.getRandom().nextFloat() * 0.4F);
            player.awardStat(Stats.ITEM_USED.get(bundle.getItem()));
        }
    }
}
