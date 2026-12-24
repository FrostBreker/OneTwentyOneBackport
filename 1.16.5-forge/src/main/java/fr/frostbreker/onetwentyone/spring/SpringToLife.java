package fr.frostbreker.onetwentyone.spring;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.compat.BiomeTag;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.spring.worldgen.AttachedToLogsDecorator;
import fr.frostbreker.onetwentyone.spring.worldgen.PlaceOnGroundDecorator;
import fr.frostbreker.onetwentyone.util.J8;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.dispenser.IPosition;
import net.minecraft.dispenser.ProjectileDispenseBehavior;
import net.minecraft.entity.projectile.EggEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.EggItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ITag;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.IItemProvider;
import net.minecraft.world.World;
import net.minecraft.world.gen.treedecorator.TreeDecoratorType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Supplier;

/** Everything of 1.21.5: small plants, fallen trees, and the farm animals of warm and cold places. */
public final class SpringToLife {
    public static final String FEATURE = "onetwentyone:spring_to_life";
    /** Burning time of a small dry plant in a furnace. */
    private static final int DRY_FUEL = 100;

    public static final ITag.INamedTag<Block> DRY_VEGETATION_MAY_PLACE_ON = blockTag("dry_vegetation_may_place_on");
    public static final ITag.INamedTag<Block> SAND_SOUNDS = blockTag("triggers_ambient_desert_sand_block_sounds");
    public static final ITag.INamedTag<Block> DRY_VEGETATION_SOUNDS = blockTag("triggers_ambient_desert_dry_vegetation_block_sounds");
    public static final ITag.INamedTag<Block> EDIBLE_FOR_SHEEP = blockTag("edible_for_sheep");
    public static final ITag.INamedTag<Block> CAMELS_SPAWNABLE_ON = blockTag("camels_spawnable_on");
    public static final ITag.INamedTag<Item> EGGS = ItemTags.createOptional(OneTwentyOneMod.id("eggs"));
    public static final BiomeTag WARM_ANIMALS = new BiomeTag("spawns_warm_variant_farm_animals");
    public static final BiomeTag COLD_ANIMALS = new BiomeTag("spawns_cold_variant_farm_animals");

    public static final RegistryObject<Block> LEAF_LITTER = block("leaf_litter", DRY_FUEL, () -> new LeafLitterBlock(plant(MaterialColor.COLOR_BROWN).sound(ModSounds.LEAF_LITTER_TYPE)));
    public static final RegistryObject<Block> WILDFLOWERS = block("wildflowers", 0, () -> new WildflowersBlock(plant(MaterialColor.PLANT).sound(SoundType.GRASS)));
    public static final RegistryObject<Block> BUSH = block("bush", 0, () -> new SpreadingBushBlock(plant(MaterialColor.PLANT).instabreak().sound(SoundType.GRASS)));
    public static final RegistryObject<Block> FIREFLY_BUSH = block("firefly_bush", 0,
            () -> new FireflyBushBlock(plant(MaterialColor.PLANT).instabreak().lightLevel(state -> 2).sound(SoundType.SWEET_BERRY_BUSH)));
    public static final RegistryObject<Block> CACTUS_FLOWER = block("cactus_flower", 0,
            () -> new CactusFlowerBlock(plant(MaterialColor.COLOR_PINK).instabreak().sound(ModSounds.CACTUS_FLOWER_TYPE)));
    public static final RegistryObject<Block> SHORT_DRY_GRASS = block("short_dry_grass", DRY_FUEL, () -> new DryGrassBlock(false, dryGrass()));
    public static final RegistryObject<Block> TALL_DRY_GRASS = block("tall_dry_grass", DRY_FUEL, () -> new DryGrassBlock(true, dryGrass()));
    public static final RegistryObject<Item> BLUE_EGG = ModItems.ITEMS.register("blue_egg", () -> new EggItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> BROWN_EGG = ModItems.ITEMS.register("brown_egg", () -> new EggItem(new Item.Properties().stacksTo(16)));

    private static final DeferredRegister<TreeDecoratorType<?>> DECORATORS = DeferredRegister.create(ForgeRegistries.TREE_DECORATOR_TYPES, OneTwentyOneMod.MOD_ID);
    public static final RegistryObject<TreeDecoratorType<AttachedToLogsDecorator>> ATTACHED_TO_LOGS = DECORATORS.register("attached_to_logs",
            () -> new TreeDecoratorType<>(AttachedToLogsDecorator.CODEC));
    public static final RegistryObject<TreeDecoratorType<PlaceOnGroundDecorator>> PLACE_ON_GROUND = DECORATORS.register("place_on_ground",
            () -> new TreeDecoratorType<>(PlaceOnGroundDecorator.CODEC));

    private SpringToLife() {
    }

    public static boolean isEnabled() {
        return BackportCapabilities.isFeatureEnabled(FEATURE);
    }

    private static ITag.INamedTag<Block> blockTag(String name) {
        return BlockTags.createOptional(OneTwentyOneMod.id(name));
    }

    private static AbstractBlock.Properties plant(MaterialColor color) {
        return AbstractBlock.Properties.of(Material.PLANT, color).noCollission();
    }

    private static AbstractBlock.Properties dryGrass() {
        return plant(MaterialColor.COLOR_YELLOW).instabreak().sound(SoundType.GRASS);
    }

    private static RegistryObject<Block> block(String name, int fuel, Supplier<Block> supplier) {
        RegistryObject<Block> block = ModBlocks.BLOCKS.register(name, supplier);
        ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()) {
            @Override
            public int getBurnTime(ItemStack stack, @Nullable IRecipeType<?> type) {
                return fuel;
            }
        });
        return block;
    }

    public static void register(IEventBus modEventBus) {
        DECORATORS.register(modEventBus);
    }

    public static void setup() {
        PaleGarden.flammable(60, 100, LEAF_LITTER, WILDFLOWERS, BUSH, FIREFLY_BUSH, CACTUS_FLOWER, SHORT_DRY_GRASS, TALL_DRY_GRASS);
        PaleGarden.compost(0.3F, LEAF_LITTER, WILDFLOWERS, BUSH, FIREFLY_BUSH, CACTUS_FLOWER);
        for (RegistryObject<Item> egg : J8.listOf(BLUE_EGG, BROWN_EGG)) {
            DispenserBlock.registerBehavior(egg.get(), new ProjectileDispenseBehavior() {
                @Override
                protected ProjectileEntity getProjectile(World level, IPosition position, ItemStack stack) {
                    EggEntity thrown = new EggEntity(level, position.x(), position.y(), position.z());
                    thrown.setItem(stack);
                    return thrown;
                }
            });
        }
    }

    /** The egg of a chicken of this climate. */
    public static IItemProvider egg(Climate climate, IItemProvider usual) {
        return switch (climate) {
            case WARM -> BROWN_EGG.get();
            case COLD -> BLUE_EGG.get();
            case TEMPERATE -> usual;
        };
    }

    public static Climate climateOfEgg(ItemStack egg) {
        return Later.is(egg, BROWN_EGG.get()) ? Climate.WARM : Later.is(egg, BLUE_EGG.get()) ? Climate.COLD : Climate.TEMPERATE;
    }

    public static List<IItemProvider> creativeItems() {
        return J8.listOf(LEAF_LITTER.get(), WILDFLOWERS.get(), BUSH.get(), FIREFLY_BUSH.get(), CACTUS_FLOWER.get(), SHORT_DRY_GRASS.get(), TALL_DRY_GRASS.get(),
                BLUE_EGG.get(), BROWN_EGG.get());
    }
}
