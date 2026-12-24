package fr.frostbreker.onetwentyone.loot;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootContext;
import net.minecraft.loot.LootPoolEntryType;
import net.minecraft.loot.StandaloneLootEntry;
import net.minecraft.loot.conditions.ILootCondition;
import net.minecraft.loot.functions.ILootFunction;
import net.minecraft.util.JSONUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Gives the first of its items that is in the game. The others belong to another version or to a mod that is not there. */
public final class KnownItemEntry extends StandaloneLootEntry {
    private static final LootPoolEntryType TYPE = Registry.register(Registry.LOOT_POOL_ENTRY_TYPE, OneTwentyOneMod.id("first_known_item"), new LootPoolEntryType(new Serializer()));
    private final List<ResourceLocation> names;

    private KnownItemEntry(List<ResourceLocation> names, int weight, int quality, ILootCondition[] conditions, ILootFunction[] functions) {
        super(weight, quality, conditions, functions);
        this.names = names;
    }

    /** Loads this class. */
    public static void register() {
    }

    @Override
    public LootPoolEntryType getType() {
        return TYPE;
    }

    @Override
    protected void createItemStack(Consumer<ItemStack> output, LootContext context) {
        for (ResourceLocation name : this.names) {
            if (ForgeRegistries.ITEMS.containsKey(name)) {
                output.accept(new ItemStack(ForgeRegistries.ITEMS.getValue(name)));
                return;
            }
        }
    }

    private static final class Serializer extends StandaloneLootEntry.Serializer<KnownItemEntry> {
        @Override
        public void serializeCustom(JsonObject json, KnownItemEntry entry, JsonSerializationContext context) {
            super.serializeCustom(json, entry, context);
            JsonArray names = new JsonArray();
            entry.names.forEach(name -> names.add(name.toString()));
            json.add("names", names);
        }

        @Override
        protected KnownItemEntry deserialize(JsonObject json, JsonDeserializationContext context, int weight, int quality, ILootCondition[] conditions, ILootFunction[] functions) {
            List<ResourceLocation> names = new ArrayList<>();
            for (JsonElement name : JSONUtils.getAsJsonArray(json, "names")) {
                names.add(new ResourceLocation(name.getAsString()));
            }
            return new KnownItemEntry(names, weight, quality, conditions, functions);
        }
    }
}
