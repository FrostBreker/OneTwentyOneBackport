package fr.frostbreker.onetwentyone.common;

import com.google.gson.JsonObject;
import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.Flat;
import fr.frostbreker.onetwentyone.common.gen.Gen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.oredict.OreDictionary;

import java.util.HashMap;
import java.util.Map;

/** Ore dictionary names, burn times and furnace recipes of the items of the mod (data/onetwentyone/item_maps.json). */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class ItemMaps {
    private static final Map<Item, Integer> FUELS = new HashMap<>();

    private ItemMaps() {
    }

    /** Called before the recipes are read. */
    static void registerOres() {
        maps().getAsJsonObject("ores").entrySet().forEach(ore -> ore.getValue().getAsJsonArray().forEach(name -> {
            ItemStack stack = Flat.item(name.getAsString());
            if (!stack.isEmpty()) {
                OreDictionary.registerOre(ore.getKey(), new ItemStack(stack.getItem(), 1, stack.getItem() instanceof ItemBlock ? stack.getMetadata() : OreDictionary.WILDCARD_VALUE));
            }
        }));
    }

    public static void setup() {
        maps().getAsJsonObject("fuels").entrySet().forEach(fuel -> {
            ItemStack stack = Flat.item(fuel.getKey());
            if (!stack.isEmpty()) {
                FUELS.put(stack.getItem(), fuel.getValue().getAsInt());
            }
        });
        maps().getAsJsonArray("smelting").forEach(element -> {
            JsonObject recipe = element.getAsJsonObject();
            ItemStack result = Flat.item(recipe.get("result").getAsString());
            recipe.getAsJsonArray("ingredients").forEach(name -> {
                ItemStack input = Flat.item(name.getAsString());
                if (!input.isEmpty() && !result.isEmpty() && BackportCapabilities.isFeatureEnabled(recipe.get("feature").getAsString())) {
                    GameRegistry.addSmelting(input.getHasSubtypes() ? input : new ItemStack(input.getItem(), 1, OreDictionary.WILDCARD_VALUE), result, recipe.get("experience").getAsFloat());
                }
            });
        });
    }

    private static JsonObject maps() {
        return Gen.json("/data/onetwentyone/item_maps.json");
    }

    @SubscribeEvent
    public static void onFuel(FurnaceFuelBurnTimeEvent event) {
        Integer time = FUELS.get(event.getItemStack().getItem());
        if (time != null) {
            event.setBurnTime(time);
        }
    }
}
