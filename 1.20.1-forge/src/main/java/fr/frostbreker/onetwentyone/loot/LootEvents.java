package fr.frostbreker.onetwentyone.loot;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.ghast.ChaseTheSkies;
import fr.frostbreker.onetwentyone.mixin.LootPoolAccessor;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.LootTableReference;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Arrays;

/** What the new versions add to the loot of the game. The added pools are the loot tables of the folder "inject". */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class LootEvents {
    private static final int DRIED_GHAST_WEIGHT = 10;

    private LootEvents() {
    }

    @SubscribeEvent
    public static void onLoad(LootTableLoadEvent event) {
        if (!event.getName().getNamespace().equals("minecraft")) {
            return;
        }
        String table = event.getName().getPath();
        switch (table) {
            case "entities/ghast" -> inject(event.getTable(), table, ChaseTheSkies.FEATURE);
            case "entities/zombie" -> {
                inject(event.getTable(), table, ChaseTheSkies.FEATURE);
                inject(event.getTable(), "mounts/zombie", MountsOfMayhem.FEATURE);
            }
            case "entities/husk" -> inject(event.getTable(), "mounts/husk", MountsOfMayhem.FEATURE);
            case "entities/zombie_horse" -> {
                if (MountsOfMayhem.isEnabled()) {
                    LootTable horse = LootTable.lootTable().setParamSet(LootContextParamSets.ENTITY).build();
                    inject(horse, "mounts/zombie_horse", MountsOfMayhem.FEATURE);
                    event.setTable(horse);
                }
            }
            case "gameplay/piglin_bartering" -> addEntry(event.getTable(), ChaseTheSkies.DRIED_GHAST_ITEM.get(), DRIED_GHAST_WEIGHT, ChaseTheSkies.FEATURE);
            default -> {
            }
        }
    }

    private static void inject(LootTable table, String path, String feature) {
        if (BackportCapabilities.isFeatureEnabled(feature)) {
            table.addPool(LootPool.lootPool().name("onetwentyone_" + path).add(LootTableReference.lootTableReference(OneTwentyOneMod.id("inject/" + path))).build());
        }
    }

    private static void addEntry(LootTable table, ItemLike item, int weight, String feature) {
        LootPool pool = table.getPool("main");
        if (pool != null && BackportCapabilities.isFeatureEnabled(feature)) {
            LootPoolAccessor access = (LootPoolAccessor) pool;
            LootPoolEntryContainer[] entries = Arrays.copyOf(access.getEntries(), access.getEntries().length + 1);
            entries[entries.length - 1] = LootItem.lootTableItem(item).setWeight(weight).build();
            access.setEntries(entries);
        }
    }
}
