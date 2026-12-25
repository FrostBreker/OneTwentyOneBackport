package fr.frostbreker.onetwentyone.loot;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.bundle.Bundles;
import fr.frostbreker.onetwentyone.copper.CopperAge;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import fr.frostbreker.onetwentyone.ghast.ChaseTheSkies;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.loot.LootEntry;
import net.minecraft.world.storage.loot.LootEntryEmpty;
import net.minecraft.world.storage.loot.LootEntryItem;
import net.minecraft.world.storage.loot.LootPool;
import net.minecraft.world.storage.loot.LootTable;
import net.minecraft.world.storage.loot.RandomValueRange;
import net.minecraft.world.storage.loot.conditions.LootCondition;
import net.minecraft.world.storage.loot.functions.EnchantRandomly;
import net.minecraft.world.storage.loot.functions.EnchantWithLevels;
import net.minecraft.world.storage.loot.functions.LootFunction;
import net.minecraft.world.storage.loot.functions.SetCount;
import net.minecraft.world.storage.loot.functions.SetDamage;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import javax.annotation.Nullable;

/** The changes of 1.21.2 to 1.21.11 to the chests of the game and of the other backports. */
final class ChestLoot {
    private static final LootCondition[] ALWAYS = {};

    private ChestLoot() {
    }

    static void change(LootTable table, String chest) {
        switch (chest) {
            case "ancient_city" -> leatherForSaddle(table, chest, 2);
            case "bastion_treasure" -> {
                spear(table, "main", chest, "diamond", 6, new SetDamage(ALWAYS, new RandomValueRange(0.8F, 1.0F)), new EnchantRandomly(ALWAYS, null));
                spear(table, "main", chest, "diamond", 6);
            }
            case "underwater_ruin_big", "underwater_ruin_small" -> {
                spear(table, "main", chest, "stone", 2);
                nautilusArmor(table);
            }
            case "desert_pyramid", "simple_dungeon" -> {
                leatherForSaddle(table, chest, 20);
                horseArmor(table, 15);
            }
            case "end_city_treasure" -> {
                horseArmor(table, 1);
                spear(table, "main", chest, "diamond", 3, new EnchantWithLevels(ALWAYS, new RandomValueRange(20.0F, 39.0F), true));
            }
            case "jungle_temple" -> {
                leatherForSaddle(table, chest, 3);
                horseArmor(table, 1);
            }
            case "nether_bridge" -> horseArmor(table, 5);
            case "stronghold_corridor" -> {
                leatherForSaddle(table, chest, 1);
                horseArmor(table, 1);
            }
            case "ruined_portal" -> {
                Item lodestone = ForgeRegistries.ITEMS.getValue(new ResourceLocation("netherite", "lodestone"));
                if (ChaseTheSkies.isEnabled() && lodestone != null) {
                    pool(table, "lodestone", item(lodestone, 2, "lodestone", count(1.0F, 2.0F)), nothing(1));
                }
            }
            // The smith is the only villager with a chest.
            case "village_blacksmith" -> {
                if (Bundles.isEnabled()) {
                    pool(table, "bundle", item(Bundles.BUNDLE.get(), 1, "bundle"), nothing(2));
                }
                horseArmor(table, 1);
                spear(table, "main", chest, "copper", 7);
                spear(table, "main", chest, "iron", 5);
            }
            case "woodland_mansion" -> {
                if (PaleGarden.isEnabled()) {
                    add(table, "pool1", chest, item(PaleGarden.RESIN_CLUMP_ITEM.get(), 50, "resin_clump", count(2.0F, 4.0F)));
                }
            }
            default -> {
            }
        }
    }

    private static LootEntryItem item(Item item, int weight, String name, LootFunction... functions) {
        return new LootEntryItem(item, weight, 0, functions, ALWAYS, "onetwentyone:" + name);
    }

    private static LootEntry nothing(int weight) {
        return new LootEntryEmpty(weight, 0, ALWAYS, "onetwentyone:nothing");
    }

    private static LootFunction count(float from, float to) {
        return new SetCount(ALWAYS, new RandomValueRange(from, to));
    }

    private static void pool(LootTable table, String name, LootEntry... entries) {
        table.addPool(new LootPool(entries, ALWAYS, new RandomValueRange(1.0F), new RandomValueRange(0.0F), "onetwentyone_" + name));
    }

    private static void nautilusArmor(LootTable table) {
        if (MountsOfMayhem.isEnabled()) {
            pool(table, "nautilus_armor", nothing(148),
                    item(MountsOfMayhem.COPPER_NAUTILUS_ARMOR.get(), 20, "copper_nautilus_armor"),
                    item(MountsOfMayhem.IRON_NAUTILUS_ARMOR.get(), 10, "iron_nautilus_armor"),
                    item(MountsOfMayhem.GOLDEN_NAUTILUS_ARMOR.get(), 5, "golden_nautilus_armor"),
                    item(MountsOfMayhem.DIAMOND_NAUTILUS_ARMOR.get(), 2, "diamond_nautilus_armor"));
        }
    }

    private static void spear(LootTable table, String pool, String chest, String material, int weight, LootFunction... functions) {
        if (MountsOfMayhem.isEnabled()) {
            Item spear = ForgeRegistries.ITEMS.getValue(OneTwentyOneMod.id(material + "_spear"));
            add(table, pool, chest, item(spear, weight, material + "_spear" + (functions.length == 0 ? "" : "_enchanted"), functions));
        }
    }

    private static void horseArmor(LootTable table, int weight) {
        if (CopperAge.isEnabled()) {
            add(table, "main", "", item(CopperAge.HORSE_ARMOR.get(), weight, "copper_horse_armor"));
        }
    }

    /** Saddles can be crafted since 1.21.6: most chests hold the leather for one instead. */
    private static void leatherForSaddle(LootTable table, String chest, int weight) {
        LootPool pool = find(table, "main", chest);
        if (pool != null && ChaseTheSkies.isEnabled()) {
            pool.removeEntry("minecraft:saddle");
            add(table, "main", chest, item(Items.LEATHER, weight, "leather", count(1.0F, 5.0F)));
        }
    }

    /** The first pool of the tables of Nether Update Backport has the name of the chest. */
    @Nullable
    private static LootPool find(LootTable table, String name, String chest) {
        LootPool pool = table.getPool(name);
        return pool == null ? table.getPool(chest + "_0") : pool;
    }

    private static void add(LootTable table, String name, String chest, LootEntry entry) {
        LootPool pool = find(table, name, chest);
        if (pool != null) {
            pool.addEntry(entry);
        }
    }
}
