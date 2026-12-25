package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.DeferredRegister;
import fr.frostbreker.onetwentyone.common.compat.ItemProps;
import fr.frostbreker.onetwentyone.common.compat.RegistryObject;
import fr.frostbreker.onetwentyone.common.item.ModItem;
import fr.frostbreker.onetwentyone.common.item.ModRecord;
import fr.frostbreker.onetwentyone.common.item.ModSpawnEgg;
import fr.frostbreker.onetwentyone.bundle.BannerPatternItem;
import fr.frostbreker.onetwentyone.item.MaceItem;
import fr.frostbreker.onetwentyone.item.OminousBottleItem;
import fr.frostbreker.onetwentyone.item.TrimTemplateItem;
import fr.frostbreker.onetwentyone.item.WindChargeItem;
import fr.frostbreker.onetwentyone.item.WolfArmorItem;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Item.class);

    // Combat & Trial Chambers items
    public static final RegistryObject<Item> BREEZE_ROD = ITEMS.register("breeze_rod",
            () -> new ModItem(new ItemProps()));

    public static final RegistryObject<Item> WIND_CHARGE = ITEMS.register("wind_charge",
            () -> new WindChargeItem(new ItemProps()));

    public static final RegistryObject<Item> MACE = ITEMS.register("mace",
            () -> new MaceItem(new ItemProps().durability(500).rarity(EnumRarity.EPIC)));

    public static final RegistryObject<Item> TRIAL_KEY = ITEMS.register("trial_key",
            () -> new ModItem(new ItemProps()));

    public static final RegistryObject<Item> OMINOUS_TRIAL_KEY = ITEMS.register("ominous_trial_key",
            () -> new ModItem(new ItemProps().rarity(EnumRarity.UNCOMMON)));

    public static final RegistryObject<Item> FLOW_BANNER_PATTERN = ITEMS.register("flow_banner_pattern",
            () -> new BannerPatternItem(ModBannerPatterns.FLOW, new ItemProps().stacksTo(1).rarity(EnumRarity.RARE)));

    public static final RegistryObject<Item> GUSTER_BANNER_PATTERN = ITEMS.register("guster_banner_pattern",
            () -> new BannerPatternItem(ModBannerPatterns.GUSTER, new ItemProps().stacksTo(1).rarity(EnumRarity.RARE)));

    public static final RegistryObject<Item> OMINOUS_BOTTLE = ITEMS.register("ominous_bottle",
            () -> new OminousBottleItem(new ItemProps().rarity(EnumRarity.UNCOMMON)));

    // Armadillo & Wolf Armor
    public static final RegistryObject<Item> ARMADILLO_SCUTE = ITEMS.register("armadillo_scute",
            () -> new ModItem(new ItemProps()));

    public static final RegistryObject<Item> WOLF_ARMOR = ITEMS.register("wolf_armor",
            () -> new WolfArmorItem(new ItemProps().durability(64)));

    // 1.21 Armor Trim Smithing Templates (Bolt & Flow)
    public static final RegistryObject<Item> BOLT_ARMOR_TRIM_SMITHING_TEMPLATE = ITEMS.register("bolt_armor_trim_smithing_template",
            () -> new TrimTemplateItem("bolt"));

    public static final RegistryObject<Item> FLOW_ARMOR_TRIM_SMITHING_TEMPLATE = ITEMS.register("flow_armor_trim_smithing_template",
            () -> new TrimTemplateItem("flow"));

    // 1.21 Pottery Sherds (Flow, Guster, Scrape)
    public static final RegistryObject<Item> FLOW_POTTERY_SHERD = ITEMS.register("flow_pottery_sherd",
            () -> new ModItem(new ItemProps()));
    public static final RegistryObject<Item> GUSTER_POTTERY_SHERD = ITEMS.register("guster_pottery_sherd",
            () -> new ModItem(new ItemProps()));
    public static final RegistryObject<Item> SCRAPE_POTTERY_SHERD = ITEMS.register("scrape_pottery_sherd",
            () -> new ModItem(new ItemProps()));

    // 1.21 Music Discs
    public static final RegistryObject<Item> MUSIC_DISC_CREATOR = ITEMS.register("music_disc_creator",
            () -> new ModRecord("creator", ModSounds.MUSIC_DISC_CREATOR.get()));
    public static final RegistryObject<Item> MUSIC_DISC_CREATOR_MUSIC_BOX = ITEMS.register("music_disc_creator_music_box",
            () -> new ModRecord("creator_music_box", ModSounds.MUSIC_DISC_CREATOR_MUSIC_BOX.get()).rarity(EnumRarity.UNCOMMON));
    public static final RegistryObject<Item> MUSIC_DISC_PRECIPICE = ITEMS.register("music_disc_precipice",
            () -> new ModRecord("precipice", ModSounds.MUSIC_DISC_PRECIPICE.get()).rarity(EnumRarity.UNCOMMON));

    // Spawn Eggs
    public static final RegistryObject<Item> BREEZE_SPAWN_EGG = ITEMS.register("breeze_spawn_egg",
            () -> new ModSpawnEgg(OneTwentyOneMod.id("breeze")));
    public static final RegistryObject<Item> BOGGED_SPAWN_EGG = ITEMS.register("bogged_spawn_egg",
            () -> new ModSpawnEgg(OneTwentyOneMod.id("bogged")));
    public static final RegistryObject<Item> ARMADILLO_SPAWN_EGG = ITEMS.register("armadillo_spawn_egg",
            () -> new ModSpawnEgg(OneTwentyOneMod.id("armadillo")));

    private ModItems() {
    }
}
