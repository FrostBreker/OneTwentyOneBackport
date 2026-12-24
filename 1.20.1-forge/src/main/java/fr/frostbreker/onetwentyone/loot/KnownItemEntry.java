package fr.frostbreker.onetwentyone.loot;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryType;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Gives the first of its items that is in the game. The others belong to another version or to a mod that is not there. */
public final class KnownItemEntry extends LootPoolSingletonContainer {
    private static final DeferredRegister<LootPoolEntryType> TYPES = DeferredRegister.create(Registries.LOOT_POOL_ENTRY_TYPE, OneTwentyOneMod.MOD_ID);
    private static final RegistryObject<LootPoolEntryType> TYPE = TYPES.register("first_known_item", () -> new LootPoolEntryType(new Serializer()));
    private final List<ResourceLocation> names;

    private KnownItemEntry(List<ResourceLocation> names, int weight, int quality, LootItemCondition[] conditions, LootItemFunction[] functions) {
        super(weight, quality, conditions, functions);
        this.names = names;
    }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
    }

    @Override
    public LootPoolEntryType getType() {
        return TYPE.get();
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

    private static final class Serializer extends LootPoolSingletonContainer.Serializer<KnownItemEntry> {
        @Override
        public void serializeCustom(JsonObject json, KnownItemEntry entry, JsonSerializationContext context) {
            super.serializeCustom(json, entry, context);
            JsonArray names = new JsonArray();
            entry.names.forEach(name -> names.add(name.toString()));
            json.add("names", names);
        }

        @Override
        protected KnownItemEntry deserialize(JsonObject json, JsonDeserializationContext context, int weight, int quality, LootItemCondition[] conditions, LootItemFunction[] functions) {
            List<ResourceLocation> names = new ArrayList<>();
            for (JsonElement name : GsonHelper.getAsJsonArray(json, "names")) {
                names.add(new ResourceLocation(name.getAsString()));
            }
            return new KnownItemEntry(names, weight, quality, conditions, functions);
        }
    }
}
