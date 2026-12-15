package fr.frostbreker.onetwentyone.block.tile;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.init.ModEnchantments;
import fr.frostbreker.onetwentyone.init.ModItems;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Blocks;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.init.PotionTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemEnchantedBook;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionType;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Function;

/**
 * Vanilla 1.21 vault loot tables ({@code chests/trial_chambers/reward[_ominous]} and sub-tables),
 * adapted for Minecraft 1.12.2 items.
 */
public final class VaultRewards {
    private VaultRewards() {}

    public static List<ItemStack> roll(Random r, boolean ominous) {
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

    public static ItemStack displayItem(Random r, boolean ominous) {
        List<ItemStack> items = roll(r, ominous);
        return items.isEmpty() ? ItemStack.EMPTY : items.get(r.nextInt(items.size()));
    }

    private static int between(Random r, int min, int max) {
        return min + r.nextInt(max - min + 1);
    }

    private static ItemStack count(Item item, Random r, int min, int max) {
        return new ItemStack(item, between(r, min, max));
    }

    private static ItemStack enchantLevels(Item item, Random r, int min, int max) {
        return EnchantmentHelper.addRandomEnchantment(r, new ItemStack(item), between(r, min, max), false);
    }

    private static ItemStack randomBook(Random r, Enchantment... options) {
        Enchantment e = options[r.nextInt(options.length)];
        return ItemEnchantedBook.getEnchantedItemStack(new EnchantmentData(e, between(r, e.getMinLevel(), e.getMaxLevel())));
    }

    private static ItemStack tipped(Random r, PotionType potion, int min, int max) {
        return PotionUtils.addPotionToItemStack(count(Items.TIPPED_ARROW, r, min, max), potion);
    }

    private static ItemStack ominousBottle(int amplifier) {
        ItemStack s = new ItemStack(ModItems.OMINOUS_BOTTLE);
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger("ominous_bottle_amplifier", amplifier);
        s.setTagCompound(tag);
        return s;
    }

    private static ItemStack weighted(Random r, Object... weightAndSupplier) {
        int total = 0;
        for (int i = 0; i < weightAndSupplier.length; i += 2) total += (Integer) weightAndSupplier[i];
        int pick = r.nextInt(total);
        for (int i = 0; i < weightAndSupplier.length; i += 2) {
            pick -= (Integer) weightAndSupplier[i];
            if (pick < 0) {
                @SuppressWarnings("unchecked")
                Function<Random, ItemStack> f = (Function<Random, ItemStack>) weightAndSupplier[i + 1];
                return f.apply(r);
            }
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack common(Random r, boolean ominous) {
        if (ominous) {
            return weighted(r,
                    5, (Function<Random, ItemStack>) x -> count(Items.EMERALD, x, 4, 10),
                    4, (Function<Random, ItemStack>) x -> count(ModItems.WIND_CHARGE, x, 8, 12),
                    3, (Function<Random, ItemStack>) x -> tipped(x, PotionTypes.SLOWNESS, 4, 12),
                    2, (Function<Random, ItemStack>) x -> count(Items.DIAMOND, x, 2, 3),
                    1, (Function<Random, ItemStack>) x -> ominousBottle(between(x, 2, 4)));
        }
        return weighted(r,
                4, (Function<Random, ItemStack>) x -> count(Items.ARROW, x, 2, 8),
                4, (Function<Random, ItemStack>) x -> tipped(x, PotionTypes.POISON, 2, 8),
                4, (Function<Random, ItemStack>) x -> count(Items.EMERALD, x, 2, 4),
                3, (Function<Random, ItemStack>) x -> count(ModItems.WIND_CHARGE, x, 1, 3),
                3, (Function<Random, ItemStack>) x -> count(Items.IRON_INGOT, x, 1, 4),
                2, (Function<Random, ItemStack>) x -> ominousBottle(between(x, 0, 1)),
                1, (Function<Random, ItemStack>) x -> count(ModItems.WIND_CHARGE, x, 4, 12),
                1, (Function<Random, ItemStack>) x -> count(Items.DIAMOND, x, 1, 2));
    }

    private static ItemStack rare(Random r, boolean ominous) {
        if (ominous) {
            return weighted(r,
                    5, (Function<Random, ItemStack>) x -> new ItemStack(Blocks.EMERALD_BLOCK),
                    4, (Function<Random, ItemStack>) x -> new ItemStack(Blocks.IRON_BLOCK),
                    4, (Function<Random, ItemStack>) x -> enchantLevels(Items.BOW, x, 5, 20),
                    3, (Function<Random, ItemStack>) x -> new ItemStack(Items.GOLDEN_APPLE),
                    3, (Function<Random, ItemStack>) x -> enchantLevels(Items.DIAMOND_AXE, x, 10, 20),
                    3, (Function<Random, ItemStack>) x -> enchantLevels(Items.DIAMOND_CHESTPLATE, x, 10, 20),
                    2, (Function<Random, ItemStack>) x -> randomBook(x, Enchantments.KNOCKBACK, Enchantments.PUNCH,
                            Enchantments.SMITE, Enchantments.LOOTING),
                    2, (Function<Random, ItemStack>) x -> randomBook(x, ModEnchantments.BREACH, ModEnchantments.DENSITY),
                    2, (Function<Random, ItemStack>) x -> ItemEnchantedBook.getEnchantedItemStack(new EnchantmentData(ModEnchantments.WIND_BURST, 1)),
                    1, (Function<Random, ItemStack>) x -> new ItemStack(Blocks.DIAMOND_BLOCK));
        }
        return weighted(r,
                3, (Function<Random, ItemStack>) x -> count(Items.EMERALD, x, 2, 4),
                3, (Function<Random, ItemStack>) x -> {
                    ItemStack s = new ItemStack(Items.SHIELD);
                    float keep = 0.5F + x.nextFloat() * 0.5F;
                    s.setItemDamage(MathHelper.floor((1.0F - keep) * s.getMaxDamage()));
                    return s;
                },
                3, (Function<Random, ItemStack>) x -> enchantLevels(Items.BOW, x, 5, 15),
                2, (Function<Random, ItemStack>) x -> enchantLevels(Items.IRON_AXE, x, 0, 10),
                2, (Function<Random, ItemStack>) x -> enchantLevels(Items.IRON_CHESTPLATE, x, 0, 10),
                2, (Function<Random, ItemStack>) x -> count(Items.GOLDEN_CARROT, x, 1, 2),
                2, (Function<Random, ItemStack>) x -> randomBook(x, Enchantments.SHARPNESS, Enchantments.BANE_OF_ARTHROPODS,
                        Enchantments.EFFICIENCY, Enchantments.FORTUNE, Enchantments.SILK_TOUCH, Enchantments.FEATHER_FALLING),
                2, (Function<Random, ItemStack>) x -> randomBook(x, Enchantments.MENDING, Enchantments.UNBREAKING),
                1, (Function<Random, ItemStack>) x -> enchantLevels(Items.DIAMOND_CHESTPLATE, x, 5, 15),
                1, (Function<Random, ItemStack>) x -> enchantLevels(Items.DIAMOND_AXE, x, 5, 15));
    }

    private static ItemStack unique(Random r, boolean ominous) {
        if (ominous) {
            return weighted(r,
                    3, (Function<Random, ItemStack>) x -> new ItemStack(Items.GOLDEN_APPLE, 1, 1),
                    3, (Function<Random, ItemStack>) x -> new ItemStack(ModItems.FLOW_TRIM_TEMPLATE),
                    2, (Function<Random, ItemStack>) x -> new ItemStack(ModItems.FLOW_BANNER_PATTERN),
                    1, (Function<Random, ItemStack>) x -> new ItemStack(ModItems.MUSIC_DISC_CREATOR),
                    1, (Function<Random, ItemStack>) x -> new ItemStack(ModBlocks.HEAVY_CORE));
        }
        return weighted(r,
                4, (Function<Random, ItemStack>) x -> new ItemStack(Items.GOLDEN_APPLE),
                3, (Function<Random, ItemStack>) x -> new ItemStack(ModItems.BOLT_TRIM_TEMPLATE),
                2, (Function<Random, ItemStack>) x -> new ItemStack(ModItems.GUSTER_BANNER_PATTERN),
                2, (Function<Random, ItemStack>) x -> new ItemStack(ModItems.MUSIC_DISC_PRECIPICE));
    }

    private static ItemStack gate(ItemStack stack, Random r) {
        Item item = stack.getItem();
        String feature = null;
        if (item == ModItems.MUSIC_DISC_CREATOR || item == ModItems.MUSIC_DISC_PRECIPICE) {
            feature = "onetwentyone:music_discs";
        } else if (item == ModItems.FLOW_TRIM_TEMPLATE || item == ModItems.BOLT_TRIM_TEMPLATE) {
            feature = "onetwentyone:trims";
        }
        if (feature != null && !BackportCapabilities.isFeatureEnabled(feature)) {
            return new ItemStack(Items.EMERALD, 2 + r.nextInt(4));
        }
        return stack;
    }
}
