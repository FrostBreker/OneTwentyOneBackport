package fr.frostbreker.onetwentyone.common;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.bundle.Bundles;
import fr.frostbreker.onetwentyone.common.compat.DeferredRegister;
import fr.frostbreker.onetwentyone.common.compat.EntityType;
import fr.frostbreker.onetwentyone.common.compat.RegistryObject;
import fr.frostbreker.onetwentyone.init.ModEntities;
import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.Item;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionType;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.EntityEntry;

/** Fills the registries of the game from the {@link DeferredRegister} lists. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class Registration {
    private Registration() {
    }

    @SubscribeEvent
    public static void onBlocks(RegistryEvent.Register<Block> event) {
        DeferredRegister.onRegister(event);
    }

    @SubscribeEvent
    public static void onItems(RegistryEvent.Register<Item> event) {
        DeferredRegister.onRegister(event);
    }

    @SubscribeEvent
    public static void onSounds(RegistryEvent.Register<SoundEvent> event) {
        DeferredRegister.onRegister(event);
    }

    @SubscribeEvent
    public static void onPotions(RegistryEvent.Register<Potion> event) {
        DeferredRegister.onRegister(event);
    }

    @SubscribeEvent
    public static void onPotionTypes(RegistryEvent.Register<PotionType> event) {
        DeferredRegister.onRegister(event);
    }

    @SubscribeEvent
    public static void onBiomes(RegistryEvent.Register<Biome> event) {
        DeferredRegister.onRegister(event);
    }

    @SubscribeEvent
    public static void onEnchantments(RegistryEvent.Register<Enchantment> event) {
        DeferredRegister.onRegister(event);
    }

    @SubscribeEvent
    public static void onEntities(RegistryEvent.Register<EntityEntry> event) {
        for (RegistryObject<? extends EntityType<?>> holder : ModEntities.ENTITIES.getEntries()) {
            EntityType<?> type = holder.get();
            type.setRegistryName(holder.getId());
            event.getRegistry().register(type.entry());
        }
    }

    @SubscribeEvent
    public static void onRecipes(RegistryEvent.Register<IRecipe> event) {
        ItemMaps.registerOres();
        Bundles.addRecipes(event.getRegistry());
    }
}
