package fr.frostbreker.onetwentyone.block.entity;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.init.ModEnchantments;
import fr.frostbreker.onetwentyone.init.ModItems;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Vanilla 1.21 vault loot tables, entry for entry:
 * {@code chests/trial_chambers/reward[_ominous]} and their {@code _common}, {@code _rare}, {@code _unique} sub-tables.
 */
public final class VaultRewards {
    private VaultRewards() {
    }

    /** reward / reward_ominous: 1 roll rare (8) or common (2), 1-3 rolls common, then unique at 25 % (75 % ominous). */
    public static List<ItemStack> roll(RandomSource r, boolean ominous) {
        List<ItemStack> out = new ArrayList<>();
        out.add(r.nextInt(10) < 8 ? rare(r, ominous) : common(r, ominous));
        int commons = 1 + r.nextInt(3);
        for (int i = 0; i < commons; i++) {
            out.add(common(r, ominous));
        }
        if (r.nextFloat() < (ominous ? 0.75F : 0.25F)) {
            out.add(unique(r, ominous));
        }
        List<ItemStack> gated = new ArrayList<>();
        for (ItemStack s : out) {
            ItemStack g = gate(s, r);
            if (!g.isEmpty()) gated.add(g);
        }
        return gated;
    }

    /** A random item for the vault's display slot (vanilla cycles through the loot table). */
    public static ItemStack displayItem(RandomSource r, boolean ominous) {
        List<ItemStack> items = roll(r, ominous);
        return items.isEmpty() ? ItemStack.EMPTY : items.get(r.nextInt(items.size()));
    }

    private static int between(RandomSource r, int min, int max) {
        return min + r.nextInt(max - min + 1);
    }

    private static ItemStack count(Item item, RandomSource r, int min, int max) {
        return new ItemStack(item, between(r, min, max));
    }

    private static ItemStack enchantLevels(Item item, RandomSource r, int min, int max) {
        return EnchantmentHelper.enchantItem(r, new ItemStack(item), between(r, min, max), false);
    }

    private static ItemStack randomBook(RandomSource r, Enchantment... options) {
        Enchantment e = options[r.nextInt(options.length)];
        return EnchantedBookItem.createForEnchantment(new EnchantmentInstance(e, between(r, e.getMinLevel(), e.getMaxLevel())));
    }

    private static ItemStack tipped(RandomSource r, net.minecraft.world.item.alchemy.Potion potion, int min, int max) {
        return PotionUtils.setPotion(count(Items.TIPPED_ARROW, r, min, max), potion);
    }

    private static ItemStack ominousBottle(int amplifier) {
        ItemStack s = new ItemStack(ModItems.OMINOUS_BOTTLE.get());
        s.getOrCreateTag().putInt("ominous_bottle_amplifier", amplifier);
        return s;
    }

    private static ItemStack weighted(RandomSource r, Object... weightAndSupplier) {
        int total = 0;
        for (int i = 0; i < weightAndSupplier.length; i += 2) total += (Integer) weightAndSupplier[i];
        int pick = r.nextInt(total);
        for (int i = 0; i < weightAndSupplier.length; i += 2) {
            pick -= (Integer) weightAndSupplier[i];
            if (pick < 0) {
                @SuppressWarnings("unchecked")
                Function<RandomSource, ItemStack> f = (Function<RandomSource, ItemStack>) weightAndSupplier[i + 1];
                return f.apply(r);
            }
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack common(RandomSource r, boolean ominous) {
        if (ominous) {
            return weighted(r,
                    5, (Function<RandomSource, ItemStack>) x -> count(Items.EMERALD, x, 4, 10),
                    4, (Function<RandomSource, ItemStack>) x -> count(ModItems.WIND_CHARGE.get(), x, 8, 12),
                    3, (Function<RandomSource, ItemStack>) x -> tipped(x, Potions.STRONG_SLOWNESS, 4, 12),
                    2, (Function<RandomSource, ItemStack>) x -> count(Items.DIAMOND, x, 2, 3),
                    1, (Function<RandomSource, ItemStack>) x -> ominousBottle(between(x, 2, 4)));
        }
        return weighted(r,
                4, (Function<RandomSource, ItemStack>) x -> count(Items.ARROW, x, 2, 8),
                4, (Function<RandomSource, ItemStack>) x -> tipped(x, Potions.POISON, 2, 8),
                4, (Function<RandomSource, ItemStack>) x -> count(Items.EMERALD, x, 2, 4),
                3, (Function<RandomSource, ItemStack>) x -> count(ModItems.WIND_CHARGE.get(), x, 1, 3),
                3, (Function<RandomSource, ItemStack>) x -> count(Items.IRON_INGOT, x, 1, 4),
                3, (Function<RandomSource, ItemStack>) x -> count(Items.HONEY_BOTTLE, x, 1, 2),
                2, (Function<RandomSource, ItemStack>) x -> ominousBottle(between(x, 0, 1)),
                1, (Function<RandomSource, ItemStack>) x -> count(ModItems.WIND_CHARGE.get(), x, 4, 12),
                1, (Function<RandomSource, ItemStack>) x -> count(Items.DIAMOND, x, 1, 2));
    }

    private static ItemStack rare(RandomSource r, boolean ominous) {
        if (ominous) {
            return weighted(r,
                    5, (Function<RandomSource, ItemStack>) x -> new ItemStack(Items.EMERALD_BLOCK),
                    4, (Function<RandomSource, ItemStack>) x -> new ItemStack(Items.IRON_BLOCK),
                    4, (Function<RandomSource, ItemStack>) x -> enchantLevels(Items.CROSSBOW, x, 5, 20),
                    3, (Function<RandomSource, ItemStack>) x -> new ItemStack(Items.GOLDEN_APPLE),
                    3, (Function<RandomSource, ItemStack>) x -> enchantLevels(Items.DIAMOND_AXE, x, 10, 20),
                    3, (Function<RandomSource, ItemStack>) x -> enchantLevels(Items.DIAMOND_CHESTPLATE, x, 10, 20),
                    2, (Function<RandomSource, ItemStack>) x -> randomBook(x, Enchantments.KNOCKBACK, Enchantments.PUNCH_ARROWS,
                            Enchantments.SMITE, Enchantments.MOB_LOOTING, Enchantments.MULTISHOT),
                    2, (Function<RandomSource, ItemStack>) x -> randomBook(x, ModEnchantments.BREACH.get(), ModEnchantments.DENSITY.get()),
                    2, (Function<RandomSource, ItemStack>) x -> EnchantedBookItem.createForEnchantment(new EnchantmentInstance(ModEnchantments.WIND_BURST.get(), 1)),
                    1, (Function<RandomSource, ItemStack>) x -> new ItemStack(Items.DIAMOND_BLOCK));
        }
        return weighted(r,
                3, (Function<RandomSource, ItemStack>) x -> count(Items.EMERALD, x, 2, 4),
                3, (Function<RandomSource, ItemStack>) x -> {
                    ItemStack s = new ItemStack(Items.SHIELD);
                    float keep = 0.5F + x.nextFloat() * 0.5F;
                    s.setDamageValue(net.minecraft.util.Mth.floor((1.0F - keep) * s.getMaxDamage()));
                    return s;
                },
                3, (Function<RandomSource, ItemStack>) x -> enchantLevels(Items.BOW, x, 5, 15),
                2, (Function<RandomSource, ItemStack>) x -> enchantLevels(Items.CROSSBOW, x, 5, 20),
                2, (Function<RandomSource, ItemStack>) x -> enchantLevels(Items.IRON_AXE, x, 0, 10),
                2, (Function<RandomSource, ItemStack>) x -> enchantLevels(Items.IRON_CHESTPLATE, x, 0, 10),
                2, (Function<RandomSource, ItemStack>) x -> count(Items.GOLDEN_CARROT, x, 1, 2),
                2, (Function<RandomSource, ItemStack>) x -> randomBook(x, Enchantments.SHARPNESS, Enchantments.BANE_OF_ARTHROPODS,
                        Enchantments.BLOCK_EFFICIENCY, Enchantments.BLOCK_FORTUNE, Enchantments.SILK_TOUCH, Enchantments.FALL_PROTECTION),
                2, (Function<RandomSource, ItemStack>) x -> randomBook(x, Enchantments.RIPTIDE, Enchantments.LOYALTY,
                        Enchantments.CHANNELING, Enchantments.IMPALING, Enchantments.MENDING),
                1, (Function<RandomSource, ItemStack>) x -> enchantLevels(Items.DIAMOND_CHESTPLATE, x, 5, 15),
                1, (Function<RandomSource, ItemStack>) x -> enchantLevels(Items.DIAMOND_AXE, x, 5, 15));
    }

    private static ItemStack unique(RandomSource r, boolean ominous) {
        if (ominous) {
            return weighted(r,
                    3, (Function<RandomSource, ItemStack>) x -> new ItemStack(Items.ENCHANTED_GOLDEN_APPLE),
                    3, (Function<RandomSource, ItemStack>) x -> new ItemStack(ModItems.FLOW_ARMOR_TRIM_SMITHING_TEMPLATE.get()),
                    2, (Function<RandomSource, ItemStack>) x -> new ItemStack(ModItems.FLOW_BANNER_PATTERN.get()),
                    1, (Function<RandomSource, ItemStack>) x -> new ItemStack(ModItems.MUSIC_DISC_CREATOR.get()),
                    1, (Function<RandomSource, ItemStack>) x -> new ItemStack(ModBlocks.HEAVY_CORE.get()));
        }
        return weighted(r,
                4, (Function<RandomSource, ItemStack>) x -> new ItemStack(Items.GOLDEN_APPLE),
                3, (Function<RandomSource, ItemStack>) x -> new ItemStack(ModItems.BOLT_ARMOR_TRIM_SMITHING_TEMPLATE.get()),
                2, (Function<RandomSource, ItemStack>) x -> new ItemStack(ModItems.GUSTER_BANNER_PATTERN.get()),
                2, (Function<RandomSource, ItemStack>) x -> new ItemStack(ModItems.MUSIC_DISC_PRECIPICE.get()),
                1, (Function<RandomSource, ItemStack>) x -> new ItemStack(Items.TRIDENT));
    }

    /** Disabled FrostBackportLib features never drop: their reward becomes emeralds. */
    private static ItemStack gate(ItemStack stack, RandomSource r) {
        Item item = stack.getItem();
        String feature = null;
        if (item == ModItems.MUSIC_DISC_CREATOR.get() || item == ModItems.MUSIC_DISC_PRECIPICE.get()) {
            feature = "onetwentyone:music_discs";
        } else if (item == ModItems.FLOW_ARMOR_TRIM_SMITHING_TEMPLATE.get() || item == ModItems.BOLT_ARMOR_TRIM_SMITHING_TEMPLATE.get()) {
            feature = "onetwentyone:trims";
        }
        if (feature != null && !BackportCapabilities.isFeatureEnabled(feature)) {
            return new ItemStack(Items.EMERALD, 2 + r.nextInt(4));
        }
        return stack;
    }
}
