package fr.frostbreker.onetwentyone.spring;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import com.mojang.serialization.Codec;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.spring.worldgen.AttachedToLogsDecorator;
import fr.frostbreker.onetwentyone.spring.worldgen.FallenTreeConfiguration;
import fr.frostbreker.onetwentyone.spring.worldgen.FallenTreeFeature;
import fr.frostbreker.onetwentyone.spring.worldgen.InsertFeature;
import fr.frostbreker.onetwentyone.spring.worldgen.PlaceOnGroundDecorator;
import fr.frostbreker.onetwentyone.spring.worldgen.ReplaceFeatures;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.AbstractProjectileDispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownEgg;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.EggItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Supplier;

/** Everything of 1.21.5: small plants, fallen trees, and the farm animals of warm and cold places. */
public final class SpringToLife {
    public static final String FEATURE = "onetwentyone:spring_to_life";
    /** Burning time of a small dry plant in a furnace. */
    private static final int DRY_FUEL = 100;

    public static final TagKey<Block> DRY_VEGETATION_MAY_PLACE_ON = blockTag("dry_vegetation_may_place_on");
    public static final TagKey<Block> SAND_SOUNDS = blockTag("triggers_ambient_desert_sand_block_sounds");
    public static final TagKey<Block> DRY_VEGETATION_SOUNDS = blockTag("triggers_ambient_desert_dry_vegetation_block_sounds");
    public static final TagKey<Block> EDIBLE_FOR_SHEEP = blockTag("edible_for_sheep");
    public static final TagKey<Block> CAMELS_SPAWNABLE_ON = blockTag("camels_spawnable_on");
    public static final TagKey<Item> EGGS = ItemTags.create(OneTwentyOneMod.id("eggs"));
    public static final TagKey<Biome> WARM_ANIMALS = TagKey.create(Registries.BIOME, OneTwentyOneMod.id("spawns_warm_variant_farm_animals"));
    public static final TagKey<Biome> COLD_ANIMALS = TagKey.create(Registries.BIOME, OneTwentyOneMod.id("spawns_cold_variant_farm_animals"));

    public static final RegistryObject<Block> LEAF_LITTER = block("leaf_litter", DRY_FUEL, () -> new LeafLitterBlock(plant(MapColor.COLOR_BROWN).replaceable().sound(ModSounds.LEAF_LITTER_TYPE)));
    public static final RegistryObject<Block> WILDFLOWERS = block("wildflowers", 0, () -> new WildflowersBlock(plant(MapColor.PLANT).sound(SoundType.PINK_PETALS)));
    public static final RegistryObject<Block> BUSH = block("bush", 0, () -> new SpreadingBushBlock(plant(MapColor.PLANT).replaceable().instabreak().sound(SoundType.GRASS).ignitedByLava()));
    public static final RegistryObject<Block> FIREFLY_BUSH = block("firefly_bush", 0,
            () -> new FireflyBushBlock(plant(MapColor.PLANT).instabreak().lightLevel(state -> 2).sound(SoundType.SWEET_BERRY_BUSH).ignitedByLava()));
    public static final RegistryObject<Block> CACTUS_FLOWER = block("cactus_flower", 0,
            () -> new CactusFlowerBlock(plant(MapColor.COLOR_PINK).instabreak().sound(ModSounds.CACTUS_FLOWER_TYPE).ignitedByLava()));
    public static final RegistryObject<Block> SHORT_DRY_GRASS = block("short_dry_grass", DRY_FUEL, () -> new DryGrassBlock(false, dryGrass()));
    public static final RegistryObject<Block> TALL_DRY_GRASS = block("tall_dry_grass", DRY_FUEL, () -> new DryGrassBlock(true, dryGrass()));
    public static final RegistryObject<Item> BLUE_EGG = ModItems.ITEMS.register("blue_egg", () -> new EggItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> BROWN_EGG = ModItems.ITEMS.register("brown_egg", () -> new EggItem(new Item.Properties().stacksTo(16)));

    private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, OneTwentyOneMod.MOD_ID);
    public static final RegistryObject<Feature<FallenTreeConfiguration>> FALLEN_TREE = FEATURES.register("fallen_tree", () -> new FallenTreeFeature(FallenTreeConfiguration.CODEC));
    private static final DeferredRegister<TreeDecoratorType<?>> DECORATORS = DeferredRegister.create(ForgeRegistries.TREE_DECORATOR_TYPES, OneTwentyOneMod.MOD_ID);
    public static final RegistryObject<TreeDecoratorType<AttachedToLogsDecorator>> ATTACHED_TO_LOGS = DECORATORS.register("attached_to_logs",
            () -> new TreeDecoratorType<>(AttachedToLogsDecorator.CODEC));
    public static final RegistryObject<TreeDecoratorType<PlaceOnGroundDecorator>> PLACE_ON_GROUND = DECORATORS.register("place_on_ground",
            () -> new TreeDecoratorType<>(PlaceOnGroundDecorator.CODEC));
    private static final DeferredRegister<Codec<? extends BiomeModifier>> MODIFIERS =
            DeferredRegister.create(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, OneTwentyOneMod.MOD_ID);
    public static final RegistryObject<Codec<ReplaceFeatures>> REPLACE_FEATURES = MODIFIERS.register("replace_features", () -> ReplaceFeatures.CODEC);
    public static final RegistryObject<Codec<InsertFeature>> INSERT_FEATURE = MODIFIERS.register("insert_feature", () -> InsertFeature.CODEC);

    private SpringToLife() {
    }

    public static boolean isEnabled() {
        return BackportCapabilities.isFeatureEnabled(FEATURE);
    }

    private static TagKey<Block> blockTag(String name) {
        return BlockTags.create(OneTwentyOneMod.id(name));
    }

    private static BlockBehaviour.Properties plant(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).noCollission().pushReaction(PushReaction.DESTROY);
    }

    private static BlockBehaviour.Properties dryGrass() {
        return plant(MapColor.COLOR_YELLOW).replaceable().instabreak().sound(SoundType.GRASS).ignitedByLava().offsetType(BlockBehaviour.OffsetType.XYZ);
    }

    private static RegistryObject<Block> block(String name, int fuel, Supplier<Block> supplier) {
        RegistryObject<Block> block = ModBlocks.BLOCKS.register(name, supplier);
        ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()) {
            @Override
            public int getBurnTime(ItemStack stack, @Nullable RecipeType<?> type) {
                return fuel;
            }
        });
        return block;
    }

    public static void register(IEventBus modEventBus) {
        FEATURES.register(modEventBus);
        DECORATORS.register(modEventBus);
        MODIFIERS.register(modEventBus);
    }

    public static void setup() {
        PaleGarden.flammable(60, 100, LEAF_LITTER, WILDFLOWERS, BUSH, FIREFLY_BUSH, CACTUS_FLOWER, SHORT_DRY_GRASS, TALL_DRY_GRASS);
        PaleGarden.compost(0.3F, LEAF_LITTER, WILDFLOWERS, BUSH, FIREFLY_BUSH, CACTUS_FLOWER);
        for (RegistryObject<Item> egg : List.of(BLUE_EGG, BROWN_EGG)) {
            DispenserBlock.registerBehavior(egg.get(), new AbstractProjectileDispenseBehavior() {
                @Override
                protected Projectile getProjectile(Level level, Position position, ItemStack stack) {
                    ThrownEgg thrown = new ThrownEgg(level, position.x(), position.y(), position.z());
                    thrown.setItem(stack);
                    return thrown;
                }
            });
        }
    }

    /** The egg of a chicken of this climate. */
    public static ItemLike egg(Climate climate, ItemLike usual) {
        return switch (climate) {
            case WARM -> BROWN_EGG.get();
            case COLD -> BLUE_EGG.get();
            case TEMPERATE -> usual;
        };
    }

    public static Climate climateOfEgg(ItemStack egg) {
        return egg.is(BROWN_EGG.get()) ? Climate.WARM : egg.is(BLUE_EGG.get()) ? Climate.COLD : Climate.TEMPERATE;
    }

    public static List<ItemLike> creativeItems() {
        return List.of(LEAF_LITTER.get(), WILDFLOWERS.get(), BUSH.get(), FIREFLY_BUSH.get(), CACTUS_FLOWER.get(), SHORT_DRY_GRASS.get(), TALL_DRY_GRASS.get(),
                BLUE_EGG.get(), BROWN_EGG.get());
    }
}
