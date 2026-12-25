package fr.frostbreker.onetwentyone.loot;

import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraft.world.storage.loot.LootTable;
import net.minecraft.world.storage.loot.LootTableList;
import net.minecraftforge.fml.common.FMLCommonHandler;

import javax.annotation.Nullable;

/** The loot tables of the game, for the tables of the mod that name one. */
final class OldTables {
    private OldTables() {
    }

    @Nullable
    private static WorldServer overworld() {
        return FMLCommonHandler.instance().getMinecraftServerInstance() == null ? null : FMLCommonHandler.instance().getMinecraftServerInstance().getWorld(0);
    }

    @Nullable
    static LootTable get(ResourceLocation id) {
        WorldServer level = overworld();
        return level == null || !LootTableList.getAll().contains(id) ? null : level.getLootTableManager().getLootTableFromLocation(id);
    }

    static LootContext context(Loot.Context context) {
        return new LootContext.Builder(overworld()).withLuck(context.luck).build();
    }
}
