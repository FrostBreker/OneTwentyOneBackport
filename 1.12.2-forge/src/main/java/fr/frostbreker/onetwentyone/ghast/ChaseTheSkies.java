package fr.frostbreker.onetwentyone.ghast;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.block.LaterItemBlock;
import fr.frostbreker.onetwentyone.common.compat.EntityType;
import fr.frostbreker.onetwentyone.common.compat.ItemProps;
import fr.frostbreker.onetwentyone.common.compat.J8;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.common.compat.RegistryObject;
import fr.frostbreker.onetwentyone.common.compat.Tag;
import fr.frostbreker.onetwentyone.common.item.ModRecord;
import fr.frostbreker.onetwentyone.common.item.ModSpawnEgg;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Everything of 1.21.6 and 1.21.7: the dried ghast, the happy ghast, its harnesses, and two music discs. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class ChaseTheSkies {
    public static final String FEATURE = "onetwentyone:chase_the_skies";

    public static final Tag<Item> GHAST_FOOD = Tag.item("happy_ghast_food");
    public static final Tag<Item> GHAST_TEMPT_ITEMS = Tag.item("happy_ghast_tempt_items");
    public static final Tag<Block> GHAST_AVOIDS = Tag.block("happy_ghast_avoids");
    public static final Tag<Block> DRIED_GHAST_SOUNDS = Tag.block("triggers_ambient_dried_ghast_block_sounds");
    public static final Tag<Entity> FOLLOWABLE = Tag.entity("followable_friendly_mobs");

    public static final RegistryObject<Block> DRIED_GHAST = ModBlocks.BLOCKS.register("dried_ghast", () -> new DriedGhastBlock(
            Props.of(Material.CLAY, MapColor.GRAY).instabreak().sound(ModSounds.DRIED_GHAST_TYPE).noOcclusion().randomTicks()));
    public static final RegistryObject<Item> DRIED_GHAST_ITEM = ModItems.ITEMS.register("dried_ghast", () -> new LaterItemBlock(DRIED_GHAST.get()));
    public static final RegistryObject<EntityType<HappyGhast>> HAPPY_GHAST = ModEntities.ENTITIES.register("happy_ghast",
            () -> EntityType.Builder.of(HappyGhast.class, HappyGhast::new, EnumCreatureType.CREATURE).sized(4.0F, 4.0F).clientTrackingRange(10).build("happy_ghast"));
    public static final RegistryObject<Item> HAPPY_GHAST_SPAWN_EGG = ModItems.ITEMS.register("happy_ghast_spawn_egg",
            () -> new ModSpawnEgg(OneTwentyOneMod.id("happy_ghast")));
    public static final Map<EnumDyeColor, RegistryObject<Item>> HARNESSES = new EnumMap<>(EnumDyeColor.class);
    public static final RegistryObject<Item> MUSIC_DISC_TEARS = ModItems.ITEMS.register("music_disc_tears",
            () -> new ModRecord("tears", ModSounds.MUSIC_DISC_TEARS.get()).rarity(EnumRarity.UNCOMMON));
    public static final RegistryObject<Item> MUSIC_DISC_LAVA_CHICKEN = ModItems.ITEMS.register("music_disc_lava_chicken",
            () -> new ModRecord("lava_chicken", ModSounds.MUSIC_DISC_LAVA_CHICKEN.get()).rarity(EnumRarity.RARE));

    static {
        for (EnumDyeColor color : EnumDyeColor.values()) {
            HARNESSES.put(color, ModItems.ITEMS.register(Later.nameOf(color) + "_harness", () -> new HarnessItem(color, new ItemProps().stacksTo(1))));
        }
    }

    private ChaseTheSkies() {
    }

    public static boolean isEnabled() {
        return BackportCapabilities.isFeatureEnabled(FEATURE);
    }

    /** Loads this class, and its objects with it, before the registries are filled. */
    public static void register() {
    }

    public static void setup() {
        HARNESSES.values().forEach(harness -> BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(harness.get(), HarnessItem.DISPENSE));
    }

    public static List<Object> creativeItems() {
        List<Object> items = new ArrayList<>(J8.listOf(DRIED_GHAST.get(), HAPPY_GHAST_SPAWN_EGG.get()));
        HARNESSES.values().forEach(harness -> items.add(harness.get()));
        items.add(MUSIC_DISC_TEARS.get());
        items.add(MUSIC_DISC_LAVA_CHICKEN.get());
        return items;
    }
}
