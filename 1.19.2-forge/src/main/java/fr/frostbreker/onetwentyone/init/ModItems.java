package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.item.MaceItem;
import fr.frostbreker.onetwentyone.item.OminousBottleItem;
import fr.frostbreker.onetwentyone.item.WindChargeItem;
import fr.frostbreker.onetwentyone.item.WolfArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.RecordItem;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, OneTwentyOneMod.MOD_ID);

    // Combat & Trial Chambers items
    public static final RegistryObject<Item> BREEZE_ROD = ITEMS.register("breeze_rod",
            () -> new Item(new Item.Properties().tab(ModCreativeTabs.ONE_TWENTY_ONE_TAB)));

    public static final RegistryObject<Item> WIND_CHARGE = ITEMS.register("wind_charge",
            () -> new WindChargeItem(new Item.Properties().tab(ModCreativeTabs.ONE_TWENTY_ONE_TAB)));

    public static final RegistryObject<Item> MACE = ITEMS.register("mace",
            () -> new MaceItem(new Item.Properties().tab(ModCreativeTabs.ONE_TWENTY_ONE_TAB).durability(500).rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> TRIAL_KEY = ITEMS.register("trial_key",
            () -> new Item(new Item.Properties().tab(ModCreativeTabs.ONE_TWENTY_ONE_TAB)));

    public static final RegistryObject<Item> OMINOUS_TRIAL_KEY = ITEMS.register("ominous_trial_key",
            () -> new Item(new Item.Properties().tab(ModCreativeTabs.ONE_TWENTY_ONE_TAB).rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> FLOW_BANNER_PATTERN = ITEMS.register("flow_banner_pattern",
            () -> new net.minecraft.world.item.BannerPatternItem(ModBannerPatterns.PATTERN_ITEM_FLOW, new Item.Properties().tab(ModCreativeTabs.ONE_TWENTY_ONE_TAB).stacksTo(1).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> GUSTER_BANNER_PATTERN = ITEMS.register("guster_banner_pattern",
            () -> new net.minecraft.world.item.BannerPatternItem(ModBannerPatterns.PATTERN_ITEM_GUSTER, new Item.Properties().tab(ModCreativeTabs.ONE_TWENTY_ONE_TAB).stacksTo(1).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> OMINOUS_BOTTLE = ITEMS.register("ominous_bottle",
            () -> new OminousBottleItem(new Item.Properties().tab(ModCreativeTabs.ONE_TWENTY_ONE_TAB).rarity(Rarity.UNCOMMON)));

    // Armadillo & Wolf Armor
    public static final RegistryObject<Item> ARMADILLO_SCUTE = ITEMS.register("armadillo_scute",
            () -> new Item(new Item.Properties().tab(ModCreativeTabs.ONE_TWENTY_ONE_TAB)));

    public static final RegistryObject<Item> WOLF_ARMOR = ITEMS.register("wolf_armor",
            () -> new WolfArmorItem(new Item.Properties().tab(ModCreativeTabs.ONE_TWENTY_ONE_TAB).durability(64)));

    // 1.21 Armor Trim Smithing Templates (Bolt & Flow)
    public static final RegistryObject<Item> BOLT_ARMOR_TRIM_SMITHING_TEMPLATE = ITEMS.register("bolt_armor_trim_smithing_template",
            () -> new Item(new Item.Properties().tab(ModCreativeTabs.ONE_TWENTY_ONE_TAB)));

    public static final RegistryObject<Item> FLOW_ARMOR_TRIM_SMITHING_TEMPLATE = ITEMS.register("flow_armor_trim_smithing_template",
            () -> new Item(new Item.Properties().tab(ModCreativeTabs.ONE_TWENTY_ONE_TAB)));

    // 1.21 Pottery Sherds (Flow, Guster, Scrape)
    public static final RegistryObject<Item> FLOW_POTTERY_SHERD = ITEMS.register("flow_pottery_sherd",
            () -> new Item(new Item.Properties().tab(ModCreativeTabs.ONE_TWENTY_ONE_TAB)));
    public static final RegistryObject<Item> GUSTER_POTTERY_SHERD = ITEMS.register("guster_pottery_sherd",
            () -> new Item(new Item.Properties().tab(ModCreativeTabs.ONE_TWENTY_ONE_TAB)));
    public static final RegistryObject<Item> SCRAPE_POTTERY_SHERD = ITEMS.register("scrape_pottery_sherd",
            () -> new Item(new Item.Properties().tab(ModCreativeTabs.ONE_TWENTY_ONE_TAB)));

    // 1.21 Music Discs
    public static final RegistryObject<Item> MUSIC_DISC_CREATOR = ITEMS.register("music_disc_creator",
            () -> new RecordItem(12, ModSounds.MUSIC_DISC_CREATOR, new Item.Properties().tab(ModCreativeTabs.ONE_TWENTY_ONE_TAB).stacksTo(1).rarity(Rarity.RARE), 3520));
    public static final RegistryObject<Item> MUSIC_DISC_CREATOR_MUSIC_BOX = ITEMS.register("music_disc_creator_music_box",
            () -> new RecordItem(11, ModSounds.MUSIC_DISC_CREATOR_MUSIC_BOX, new Item.Properties().tab(ModCreativeTabs.ONE_TWENTY_ONE_TAB).stacksTo(1).rarity(Rarity.UNCOMMON), 1460));
    public static final RegistryObject<Item> MUSIC_DISC_PRECIPICE = ITEMS.register("music_disc_precipice",
            () -> new RecordItem(13, ModSounds.MUSIC_DISC_PRECIPICE, new Item.Properties().tab(ModCreativeTabs.ONE_TWENTY_ONE_TAB).stacksTo(1).rarity(Rarity.UNCOMMON), 5980));

    // Spawn Eggs
    public static final RegistryObject<Item> BREEZE_SPAWN_EGG = ITEMS.register("breeze_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.BREEZE, 0xAF94DF, 0x9166DF, new Item.Properties().tab(ModCreativeTabs.ONE_TWENTY_ONE_TAB)));
    public static final RegistryObject<Item> BOGGED_SPAWN_EGG = ITEMS.register("bogged_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.BOGGED, 0x8A9C72, 0x314D1B, new Item.Properties().tab(ModCreativeTabs.ONE_TWENTY_ONE_TAB)));
    public static final RegistryObject<Item> ARMADILLO_SPAWN_EGG = ITEMS.register("armadillo_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.ARMADILLO, 0xAD716D, 0x824848, new Item.Properties().tab(ModCreativeTabs.ONE_TWENTY_ONE_TAB)));

    private ModItems() {
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
