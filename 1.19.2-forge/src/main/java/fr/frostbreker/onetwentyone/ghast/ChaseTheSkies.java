package fr.frostbreker.onetwentyone.ghast;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.core.Registry;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.RecordItem;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Everything of 1.21.6 and 1.21.7: the dried ghast, the happy ghast, its harnesses, and two music discs. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ChaseTheSkies {
    public static final String FEATURE = "onetwentyone:chase_the_skies";

    public static final TagKey<Item> GHAST_FOOD = ItemTags.create(OneTwentyOneMod.id("happy_ghast_food"));
    public static final TagKey<Item> GHAST_TEMPT_ITEMS = ItemTags.create(OneTwentyOneMod.id("happy_ghast_tempt_items"));
    public static final TagKey<Block> GHAST_AVOIDS = BlockTags.create(OneTwentyOneMod.id("happy_ghast_avoids"));
    public static final TagKey<Block> DRIED_GHAST_SOUNDS = BlockTags.create(OneTwentyOneMod.id("triggers_ambient_dried_ghast_block_sounds"));
    public static final TagKey<EntityType<?>> FOLLOWABLE = TagKey.create(Registry.ENTITY_TYPE_REGISTRY, OneTwentyOneMod.id("followable_friendly_mobs"));

    public static final RegistryObject<Block> DRIED_GHAST = ModBlocks.BLOCKS.register("dried_ghast", () -> new DriedGhastBlock(
            BlockBehaviour.Properties.of(Material.CLAY, MaterialColor.COLOR_GRAY).instabreak().sound(ModSounds.DRIED_GHAST_TYPE).noOcclusion().randomTicks()));
    public static final RegistryObject<Item> DRIED_GHAST_ITEM = ModItems.ITEMS.register("dried_ghast", () -> new BlockItem(DRIED_GHAST.get(), new Item.Properties()));
    public static final RegistryObject<EntityType<HappyGhast>> HAPPY_GHAST = ModEntities.ENTITIES.register("happy_ghast",
            () -> EntityType.Builder.of(HappyGhast::new, MobCategory.CREATURE).sized(4.0F, 4.0F).clientTrackingRange(10).build("happy_ghast"));
    public static final RegistryObject<Item> HAPPY_GHAST_SPAWN_EGG = ModItems.ITEMS.register("happy_ghast_spawn_egg",
            () -> new ForgeSpawnEggItem(HAPPY_GHAST, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    public static final Map<DyeColor, RegistryObject<Item>> HARNESSES = new EnumMap<>(DyeColor.class);
    public static final RegistryObject<Item> MUSIC_DISC_TEARS = ModItems.ITEMS.register("music_disc_tears",
            () -> new RecordItem(10, ModSounds.MUSIC_DISC_TEARS, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON), 3500));
    public static final RegistryObject<Item> MUSIC_DISC_LAVA_CHICKEN = ModItems.ITEMS.register("music_disc_lava_chicken",
            () -> new RecordItem(9, ModSounds.MUSIC_DISC_LAVA_CHICKEN, new Item.Properties().stacksTo(1).rarity(Rarity.RARE), 2680));

    static {
        for (DyeColor color : DyeColor.values()) {
            HARNESSES.put(color, ModItems.ITEMS.register(color.getName() + "_harness", () -> new HarnessItem(color, new Item.Properties().stacksTo(1))));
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
        HARNESSES.values().forEach(harness -> DispenserBlock.registerBehavior(harness.get(), HarnessItem.DISPENSE));
    }

    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(HAPPY_GHAST.get(), HappyGhast.createAttributes().build());
    }

    public static List<ItemLike> creativeItems() {
        List<ItemLike> items = new ArrayList<>(List.of(DRIED_GHAST.get(), HAPPY_GHAST_SPAWN_EGG.get()));
        HARNESSES.values().forEach(harness -> items.add(harness.get()));
        items.add(MUSIC_DISC_TEARS.get());
        items.add(MUSIC_DISC_LAVA_CHICKEN.get());
        return items;
    }
}
