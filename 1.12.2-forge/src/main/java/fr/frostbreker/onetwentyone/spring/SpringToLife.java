package fr.frostbreker.onetwentyone.spring;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.common.block.LaterItemBlock;
import fr.frostbreker.onetwentyone.common.compat.EntityType;
import fr.frostbreker.onetwentyone.common.compat.J8;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.common.compat.RegistryObject;
import fr.frostbreker.onetwentyone.common.compat.Tag;
import fr.frostbreker.onetwentyone.compat.BiomeTag;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.List;
import java.util.function.Supplier;

/** Everything of 1.21.5: small plants, fallen trees, and the farm animals of warm and cold places. */
public final class SpringToLife {
    public static final String FEATURE = "onetwentyone:spring_to_life";
    /** Burning time of a small dry plant in a furnace. */
    private static final int DRY_FUEL = 100;

    public static final Tag<Block> DRY_VEGETATION_MAY_PLACE_ON = blockTag("dry_vegetation_may_place_on");
    public static final Tag<Block> SAND_SOUNDS = blockTag("triggers_ambient_desert_sand_block_sounds");
    public static final Tag<Block> DRY_VEGETATION_SOUNDS = blockTag("triggers_ambient_desert_dry_vegetation_block_sounds");
    public static final Tag<Block> EDIBLE_FOR_SHEEP = blockTag("edible_for_sheep");
    public static final Tag<Item> EGGS = Tag.item("eggs");
    public static final BiomeTag WARM_ANIMALS = new BiomeTag("spawns_warm_variant_farm_animals");
    public static final BiomeTag COLD_ANIMALS = new BiomeTag("spawns_cold_variant_farm_animals");

    public static final RegistryObject<Block> LEAF_LITTER = block("leaf_litter", DRY_FUEL, () -> new LeafLitterBlock(plant(MapColor.BROWN).sound(ModSounds.LEAF_LITTER_TYPE)));
    public static final RegistryObject<Block> WILDFLOWERS = block("wildflowers", 0, () -> new WildflowersBlock(plant(MapColor.FOLIAGE).sound(SoundType.PLANT)));
    public static final RegistryObject<Block> BUSH = block("bush", 0, () -> new SpreadingBushBlock(plant(MapColor.FOLIAGE).instabreak().sound(SoundType.PLANT)));
    public static final RegistryObject<Block> FIREFLY_BUSH = block("firefly_bush", 0,
            () -> new FireflyBushBlock(plant(MapColor.FOLIAGE).instabreak().lightLevel(state -> 2).sound(SoundType.PLANT)));
    public static final RegistryObject<Block> CACTUS_FLOWER = block("cactus_flower", 0,
            () -> new CactusFlowerBlock(plant(MapColor.PINK).instabreak().sound(ModSounds.CACTUS_FLOWER_TYPE)));
    public static final RegistryObject<Block> SHORT_DRY_GRASS = block("short_dry_grass", DRY_FUEL, () -> new DryGrassBlock(false, dryGrass()));
    public static final RegistryObject<Block> TALL_DRY_GRASS = block("tall_dry_grass", DRY_FUEL, () -> new DryGrassBlock(true, dryGrass()));
    public static final RegistryObject<Item> BLUE_EGG = ModItems.ITEMS.register("blue_egg", () -> new ClimateEggItem(Climate.COLD));
    public static final RegistryObject<Item> BROWN_EGG = ModItems.ITEMS.register("brown_egg", () -> new ClimateEggItem(Climate.WARM));
    public static final RegistryObject<EntityType<ClimateEgg>> EGG = ModEntities.ENTITIES.register("egg",
            () -> EntityType.Builder.<ClimateEgg>of(ClimateEgg.class, ClimateEgg::new, null).sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build("egg"));


    private SpringToLife() {
    }

    public static boolean isEnabled() {
        return BackportCapabilities.isFeatureEnabled(FEATURE);
    }

    private static Tag<Block> blockTag(String name) {
        return Tag.block(name);
    }

    private static Props plant(MapColor color) {
        return Props.of(Material.PLANTS, color).noCollission();
    }

    private static Props dryGrass() {
        return plant(MapColor.YELLOW).instabreak().sound(SoundType.PLANT);
    }

    private static RegistryObject<Block> block(String name, int fuel, Supplier<Block> supplier) {
        RegistryObject<Block> block = ModBlocks.BLOCKS.register(name, supplier);
        ModItems.ITEMS.register(name, () -> new LaterItemBlock(block.get()).burnTime(fuel));
        return block;
    }

    public static void setup() {
        PaleGarden.flammable(60, 100, LEAF_LITTER, WILDFLOWERS, BUSH, FIREFLY_BUSH, CACTUS_FLOWER, SHORT_DRY_GRASS, TALL_DRY_GRASS);
    }

    /** The egg of a chicken of this climate. */
    public static Object egg(Climate climate, Object usual) {
        return switch (climate) {
            case WARM -> BROWN_EGG.get();
            case COLD -> BLUE_EGG.get();
            case TEMPERATE -> usual;
        };
    }

    public static Climate climateOfEgg(ItemStack egg) {
        return Later.is(egg, BROWN_EGG.get()) ? Climate.WARM : Later.is(egg, BLUE_EGG.get()) ? Climate.COLD : Climate.TEMPERATE;
    }

    public static List<Object> creativeItems() {
        return J8.listOf(LEAF_LITTER.get(), WILDFLOWERS.get(), BUSH.get(), FIREFLY_BUSH.get(), CACTUS_FLOWER.get(), SHORT_DRY_GRASS.get(), TALL_DRY_GRASS.get(),
                BLUE_EGG.get(), BROWN_EGG.get());
    }
}
