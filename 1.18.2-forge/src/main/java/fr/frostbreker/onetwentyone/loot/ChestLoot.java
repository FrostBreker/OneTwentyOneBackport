package fr.frostbreker.onetwentyone.loot;

import fr.frostbreker.onetwentyone.bundle.Bundles;
import fr.frostbreker.onetwentyone.copper.CopperAge;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import fr.frostbreker.onetwentyone.ghast.ChaseTheSkies;
import fr.frostbreker.onetwentyone.mixin.LootItemAccessor;
import fr.frostbreker.onetwentyone.mixin.LootPoolAccessor;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;
import net.minecraft.world.level.storage.loot.functions.EnchantWithLevelsFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemDamageFunction;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.Arrays;

/** The changes of 1.21.2 to 1.21.11 to the chests of the game. */
final class ChestLoot {
    private static final String FIRST_POOL = "main";

    private ChestLoot() {
    }

    static void change(LootTable table, String chest) {
        switch (chest) {
            case "ancient_city" -> leatherForSaddle(table, 2);
            case "bastion_treasure" -> {
                spear(table, FIRST_POOL, LootItem.lootTableItem(MountsOfMayhem.DIAMOND_SPEAR.get()).setWeight(6)
                        .apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.8F, 1.0F))).apply(EnchantRandomlyFunction.randomApplicableEnchantment()));
                spear(table, FIRST_POOL, LootItem.lootTableItem(MountsOfMayhem.DIAMOND_SPEAR.get()).setWeight(6));
            }
            case "buried_treasure" -> {
                spear(table, "pool3", LootItem.lootTableItem(MountsOfMayhem.IRON_SPEAR.get()));
                nautilusArmor(table);
            }
            case "shipwreck_map", "shipwreck_supply", "shipwreck_treasure" -> nautilusArmor(table);
            case "underwater_ruin_big", "underwater_ruin_small" -> {
                spear(table, FIRST_POOL, LootItem.lootTableItem(MountsOfMayhem.STONE_SPEAR.get()).setWeight(2));
                nautilusArmor(table);
            }
            case "desert_pyramid", "simple_dungeon" -> {
                leatherForSaddle(table, 20);
                horseArmor(table, 15);
            }
            case "end_city_treasure" -> {
                horseArmor(table, 1);
                spear(table, FIRST_POOL, LootItem.lootTableItem(MountsOfMayhem.DIAMOND_SPEAR.get()).setWeight(3)
                        .apply(EnchantWithLevelsFunction.enchantWithLevels(UniformGenerator.between(20.0F, 39.0F))));
            }
            case "jungle_temple" -> {
                leatherForSaddle(table, 3);
                horseArmor(table, 1);
            }
            case "nether_bridge" -> horseArmor(table, 5);
            case "stronghold_corridor" -> {
                leatherForSaddle(table, 1);
                horseArmor(table, 1);
            }
            case "ruined_portal" -> {
                if (ChaseTheSkies.isEnabled()) {
                    table.addPool(pool("lodestone").add(LootItem.lootTableItem(Items.LODESTONE).setWeight(2).apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))
                            .add(EmptyLootItem.emptyItem()).build());
                }
            }
            case "village/village_cartographer", "village/village_tannery", "village/village_desert_house", "village/village_plains_house", "village/village_savanna_house",
                 "village/village_snowy_house", "village/village_taiga_house" -> bundle(table);
            case "village/village_weaponsmith" -> {
                bundle(table);
                horseArmor(table, 1);
                spear(table, FIRST_POOL, LootItem.lootTableItem(MountsOfMayhem.COPPER_SPEAR.get()).setWeight(7));
                spear(table, FIRST_POOL, LootItem.lootTableItem(MountsOfMayhem.IRON_SPEAR.get()).setWeight(5));
            }
            case "woodland_mansion" -> {
                if (PaleGarden.isEnabled()) {
                    add(table, "pool1", LootItem.lootTableItem(PaleGarden.RESIN_CLUMP.get()).setWeight(50).apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 4.0F))));
                }
            }
            default -> {
            }
        }
    }

    private static LootPool.Builder pool(String name) {
        return LootPool.lootPool().name("onetwentyone_" + name);
    }

    private static void bundle(LootTable table) {
        if (Bundles.isEnabled()) {
            table.addPool(pool("bundle").add(LootItem.lootTableItem(Items.BUNDLE)).add(EmptyLootItem.emptyItem().setWeight(2)).build());
        }
    }

    private static void nautilusArmor(LootTable table) {
        if (MountsOfMayhem.isEnabled()) {
            table.addPool(pool("nautilus_armor").add(EmptyLootItem.emptyItem().setWeight(148))
                    .add(LootItem.lootTableItem(MountsOfMayhem.COPPER_NAUTILUS_ARMOR.get()).setWeight(20))
                    .add(LootItem.lootTableItem(MountsOfMayhem.IRON_NAUTILUS_ARMOR.get()).setWeight(10))
                    .add(LootItem.lootTableItem(MountsOfMayhem.GOLDEN_NAUTILUS_ARMOR.get()).setWeight(5))
                    .add(LootItem.lootTableItem(MountsOfMayhem.DIAMOND_NAUTILUS_ARMOR.get()).setWeight(2)).build());
        }
    }

    private static void spear(LootTable table, String pool, LootPoolSingletonContainer.Builder<?> spear) {
        if (MountsOfMayhem.isEnabled()) {
            add(table, pool, spear);
        }
    }

    private static void horseArmor(LootTable table, int weight) {
        if (CopperAge.isEnabled()) {
            add(table, FIRST_POOL, LootItem.lootTableItem(CopperAge.HORSE_ARMOR.get()).setWeight(weight));
        }
    }

    /** Saddles can be crafted since 1.21.6: most chests hold the leather for one instead. */
    private static void leatherForSaddle(LootTable table, int weight) {
        LootPool pool = table.getPool(FIRST_POOL);
        if (pool != null && ChaseTheSkies.isEnabled()) {
            LootPoolAccessor access = (LootPoolAccessor) pool;
            access.setEntries(Arrays.stream(access.getEntries()).filter(entry -> !holds(entry, Items.SADDLE)).toArray(LootPoolEntryContainer[]::new));
            add(table, FIRST_POOL, LootItem.lootTableItem(Items.LEATHER).setWeight(weight).apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 5.0F))));
        }
    }

    private static boolean holds(LootPoolEntryContainer entry, ItemLike item) {
        return entry instanceof LootItem && ((LootItemAccessor) entry).getItem() == item.asItem();
    }

    static void add(LootTable table, String name, LootPoolEntryContainer.Builder<?> entry) {
        LootPool pool = table.getPool(name);
        if (pool != null) {
            LootPoolAccessor access = (LootPoolAccessor) pool;
            LootPoolEntryContainer[] entries = Arrays.copyOf(access.getEntries(), access.getEntries().length + 1);
            entries[entries.length - 1] = entry.build();
            access.setEntries(entries);
        }
    }
}
