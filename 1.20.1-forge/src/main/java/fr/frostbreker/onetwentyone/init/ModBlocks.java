package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.block.CopperBulbBlock;
import fr.frostbreker.onetwentyone.block.CopperGrateBlock;
import fr.frostbreker.onetwentyone.block.CopperWeatheringHelper;
import fr.frostbreker.onetwentyone.block.CrafterBlock;
import fr.frostbreker.onetwentyone.block.HeavyCoreBlock;
import fr.frostbreker.onetwentyone.block.TrialSpawnerBlock;
import fr.frostbreker.onetwentyone.block.VaultBlock;
import fr.frostbreker.onetwentyone.block.WeatheringChiseledCopperBlock;
import fr.frostbreker.onetwentyone.block.WeatheringCopperBulbBlock;
import fr.frostbreker.onetwentyone.block.WeatheringCopperDoorBlock;
import fr.frostbreker.onetwentyone.block.WeatheringCopperGrateBlock;
import fr.frostbreker.onetwentyone.block.WeatheringCopperTrapdoorBlock;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, OneTwentyOneMod.MOD_ID);

    public static final BlockSetType COPPER_SET = BlockSetType.register(
            new BlockSetType("onetwentyone:copper", true, SoundType.COPPER,
                    ModSounds.event("block.copper_door.close"), ModSounds.event("block.copper_door.open"),
                    ModSounds.event("block.copper_trapdoor.close"), ModSounds.event("block.copper_trapdoor.open"),
                    SoundEvents.METAL_PRESSURE_PLATE_CLICK_OFF, SoundEvents.METAL_PRESSURE_PLATE_CLICK_ON,
                    SoundEvents.STONE_BUTTON_CLICK_OFF, SoundEvents.STONE_BUTTON_CLICK_ON));

    // --- Copper Bulbs (4 oxidation states + 4 waxed) ---
    public static final RegistryObject<Block> COPPER_BULB = registerBlock("copper_bulb",
            () -> new WeatheringCopperBulbBlock(WeatherState.UNAFFECTED, copperBulbProps(MapColor.COLOR_ORANGE, 15)));
    public static final RegistryObject<Block> EXPOSED_COPPER_BULB = registerBlock("exposed_copper_bulb",
            () -> new WeatheringCopperBulbBlock(WeatherState.EXPOSED, copperBulbProps(MapColor.TERRACOTTA_LIGHT_GRAY, 12)));
    public static final RegistryObject<Block> WEATHERED_COPPER_BULB = registerBlock("weathered_copper_bulb",
            () -> new WeatheringCopperBulbBlock(WeatherState.WEATHERED, copperBulbProps(MapColor.WARPED_STEM, 8)));
    public static final RegistryObject<Block> OXIDIZED_COPPER_BULB = registerBlock("oxidized_copper_bulb",
            () -> new WeatheringCopperBulbBlock(WeatherState.OXIDIZED, copperBulbProps(MapColor.WARPED_NYLIUM, 4)));

    public static final RegistryObject<Block> WAXED_COPPER_BULB = registerBlock("waxed_copper_bulb",
            () -> new CopperBulbBlock(copperBulbProps(MapColor.COLOR_ORANGE, 15)));
    public static final RegistryObject<Block> WAXED_EXPOSED_COPPER_BULB = registerBlock("waxed_exposed_copper_bulb",
            () -> new CopperBulbBlock(copperBulbProps(MapColor.TERRACOTTA_LIGHT_GRAY, 12)));
    public static final RegistryObject<Block> WAXED_WEATHERED_COPPER_BULB = registerBlock("waxed_weathered_copper_bulb",
            () -> new CopperBulbBlock(copperBulbProps(MapColor.WARPED_STEM, 8)));
    public static final RegistryObject<Block> WAXED_OXIDIZED_COPPER_BULB = registerBlock("waxed_oxidized_copper_bulb",
            () -> new CopperBulbBlock(copperBulbProps(MapColor.WARPED_NYLIUM, 4)));

    // --- Copper Grates (4 + 4 waxed) ---
    public static final RegistryObject<Block> COPPER_GRATE = registerBlock("copper_grate",
            () -> new WeatheringCopperGrateBlock(WeatherState.UNAFFECTED, copperGrateProps(MapColor.COLOR_ORANGE)));
    public static final RegistryObject<Block> EXPOSED_COPPER_GRATE = registerBlock("exposed_copper_grate",
            () -> new WeatheringCopperGrateBlock(WeatherState.EXPOSED, copperGrateProps(MapColor.TERRACOTTA_LIGHT_GRAY)));
    public static final RegistryObject<Block> WEATHERED_COPPER_GRATE = registerBlock("weathered_copper_grate",
            () -> new WeatheringCopperGrateBlock(WeatherState.WEATHERED, copperGrateProps(MapColor.WARPED_STEM)));
    public static final RegistryObject<Block> OXIDIZED_COPPER_GRATE = registerBlock("oxidized_copper_grate",
            () -> new WeatheringCopperGrateBlock(WeatherState.OXIDIZED, copperGrateProps(MapColor.WARPED_NYLIUM)));

    public static final RegistryObject<Block> WAXED_COPPER_GRATE = registerBlock("waxed_copper_grate",
            () -> new CopperGrateBlock(copperGrateProps(MapColor.COLOR_ORANGE)));
    public static final RegistryObject<Block> WAXED_EXPOSED_COPPER_GRATE = registerBlock("waxed_exposed_copper_grate",
            () -> new CopperGrateBlock(copperGrateProps(MapColor.TERRACOTTA_LIGHT_GRAY)));
    public static final RegistryObject<Block> WAXED_WEATHERED_COPPER_GRATE = registerBlock("waxed_weathered_copper_grate",
            () -> new CopperGrateBlock(copperGrateProps(MapColor.WARPED_STEM)));
    public static final RegistryObject<Block> WAXED_OXIDIZED_COPPER_GRATE = registerBlock("waxed_oxidized_copper_grate",
            () -> new CopperGrateBlock(copperGrateProps(MapColor.WARPED_NYLIUM)));

    // --- Chiseled Copper (4 + 4 waxed) ---
    public static final RegistryObject<Block> CHISELED_COPPER = registerBlock("chiseled_copper",
            () -> new WeatheringChiseledCopperBlock(WeatherState.UNAFFECTED, copperProps(MapColor.COLOR_ORANGE)));
    public static final RegistryObject<Block> EXPOSED_CHISELED_COPPER = registerBlock("exposed_chiseled_copper",
            () -> new WeatheringChiseledCopperBlock(WeatherState.EXPOSED, copperProps(MapColor.TERRACOTTA_LIGHT_GRAY)));
    public static final RegistryObject<Block> WEATHERED_CHISELED_COPPER = registerBlock("weathered_chiseled_copper",
            () -> new WeatheringChiseledCopperBlock(WeatherState.WEATHERED, copperProps(MapColor.WARPED_STEM)));
    public static final RegistryObject<Block> OXIDIZED_CHISELED_COPPER = registerBlock("oxidized_chiseled_copper",
            () -> new WeatheringChiseledCopperBlock(WeatherState.OXIDIZED, copperProps(MapColor.WARPED_NYLIUM)));

    public static final RegistryObject<Block> WAXED_CHISELED_COPPER = registerBlock("waxed_chiseled_copper",
            () -> new Block(copperProps(MapColor.COLOR_ORANGE)));
    public static final RegistryObject<Block> WAXED_EXPOSED_CHISELED_COPPER = registerBlock("waxed_exposed_chiseled_copper",
            () -> new Block(copperProps(MapColor.TERRACOTTA_LIGHT_GRAY)));
    public static final RegistryObject<Block> WAXED_WEATHERED_CHISELED_COPPER = registerBlock("waxed_weathered_chiseled_copper",
            () -> new Block(copperProps(MapColor.WARPED_STEM)));
    public static final RegistryObject<Block> WAXED_OXIDIZED_CHISELED_COPPER = registerBlock("waxed_oxidized_chiseled_copper",
            () -> new Block(copperProps(MapColor.WARPED_NYLIUM)));

    // --- Copper Doors (4 + 4 waxed) ---
    public static final RegistryObject<Block> COPPER_DOOR = registerBlock("copper_door",
            () -> new WeatheringCopperDoorBlock(WeatherState.UNAFFECTED, copperDoorProps(MapColor.COLOR_ORANGE), COPPER_SET));
    public static final RegistryObject<Block> EXPOSED_COPPER_DOOR = registerBlock("exposed_copper_door",
            () -> new WeatheringCopperDoorBlock(WeatherState.EXPOSED, copperDoorProps(MapColor.TERRACOTTA_LIGHT_GRAY), COPPER_SET));
    public static final RegistryObject<Block> WEATHERED_COPPER_DOOR = registerBlock("weathered_copper_door",
            () -> new WeatheringCopperDoorBlock(WeatherState.WEATHERED, copperDoorProps(MapColor.WARPED_STEM), COPPER_SET));
    public static final RegistryObject<Block> OXIDIZED_COPPER_DOOR = registerBlock("oxidized_copper_door",
            () -> new WeatheringCopperDoorBlock(WeatherState.OXIDIZED, copperDoorProps(MapColor.WARPED_NYLIUM), COPPER_SET));

    public static final RegistryObject<Block> WAXED_COPPER_DOOR = registerBlock("waxed_copper_door",
            () -> new DoorBlock(copperDoorProps(MapColor.COLOR_ORANGE), COPPER_SET));
    public static final RegistryObject<Block> WAXED_EXPOSED_COPPER_DOOR = registerBlock("waxed_exposed_copper_door",
            () -> new DoorBlock(copperDoorProps(MapColor.TERRACOTTA_LIGHT_GRAY), COPPER_SET));
    public static final RegistryObject<Block> WAXED_WEATHERED_COPPER_DOOR = registerBlock("waxed_weathered_copper_door",
            () -> new DoorBlock(copperDoorProps(MapColor.WARPED_STEM), COPPER_SET));
    public static final RegistryObject<Block> WAXED_OXIDIZED_COPPER_DOOR = registerBlock("waxed_oxidized_copper_door",
            () -> new DoorBlock(copperDoorProps(MapColor.WARPED_NYLIUM), COPPER_SET));

    // --- Copper Trapdoors (4 + 4 waxed) ---
    public static final RegistryObject<Block> COPPER_TRAPDOOR = registerBlock("copper_trapdoor",
            () -> new WeatheringCopperTrapdoorBlock(WeatherState.UNAFFECTED, copperTrapdoorProps(MapColor.COLOR_ORANGE), COPPER_SET));
    public static final RegistryObject<Block> EXPOSED_COPPER_TRAPDOOR = registerBlock("exposed_copper_trapdoor",
            () -> new WeatheringCopperTrapdoorBlock(WeatherState.EXPOSED, copperTrapdoorProps(MapColor.TERRACOTTA_LIGHT_GRAY), COPPER_SET));
    public static final RegistryObject<Block> WEATHERED_COPPER_TRAPDOOR = registerBlock("weathered_copper_trapdoor",
            () -> new WeatheringCopperTrapdoorBlock(WeatherState.WEATHERED, copperTrapdoorProps(MapColor.WARPED_STEM), COPPER_SET));
    public static final RegistryObject<Block> OXIDIZED_COPPER_TRAPDOOR = registerBlock("oxidized_copper_trapdoor",
            () -> new WeatheringCopperTrapdoorBlock(WeatherState.OXIDIZED, copperTrapdoorProps(MapColor.WARPED_NYLIUM), COPPER_SET));

    public static final RegistryObject<Block> WAXED_COPPER_TRAPDOOR = registerBlock("waxed_copper_trapdoor",
            () -> new TrapDoorBlock(copperTrapdoorProps(MapColor.COLOR_ORANGE), COPPER_SET));
    public static final RegistryObject<Block> WAXED_EXPOSED_COPPER_TRAPDOOR = registerBlock("waxed_exposed_copper_trapdoor",
            () -> new TrapDoorBlock(copperTrapdoorProps(MapColor.TERRACOTTA_LIGHT_GRAY), COPPER_SET));
    public static final RegistryObject<Block> WAXED_WEATHERED_COPPER_TRAPDOOR = registerBlock("waxed_weathered_copper_trapdoor",
            () -> new TrapDoorBlock(copperTrapdoorProps(MapColor.WARPED_STEM), COPPER_SET));
    public static final RegistryObject<Block> WAXED_OXIDIZED_COPPER_TRAPDOOR = registerBlock("waxed_oxidized_copper_trapdoor",
            () -> new TrapDoorBlock(copperTrapdoorProps(MapColor.WARPED_NYLIUM), COPPER_SET));

    // --- Tuff family (13 blocks) ---
    public static final RegistryObject<Block> TUFF_STAIRS = registerBlock("tuff_stairs",
            () -> new StairBlock(Blocks.TUFF::defaultBlockState, tuffProps()));
    public static final RegistryObject<Block> TUFF_SLAB = registerBlock("tuff_slab",
            () -> new SlabBlock(tuffProps()));
    public static final RegistryObject<Block> TUFF_WALL = registerBlock("tuff_wall",
            () -> new WallBlock(tuffProps().forceSolidOn()));
    public static final RegistryObject<Block> CHISELED_TUFF = registerBlock("chiseled_tuff",
            () -> new Block(tuffProps()));

    public static final RegistryObject<Block> POLISHED_TUFF = registerBlock("polished_tuff",
            () -> new Block(tuffProps().sound(ModSounds.POLISHED_TUFF_TYPE)));
    public static final RegistryObject<Block> POLISHED_TUFF_STAIRS = registerBlock("polished_tuff_stairs",
            () -> new StairBlock(() -> POLISHED_TUFF.get().defaultBlockState(), tuffProps().sound(ModSounds.POLISHED_TUFF_TYPE)));
    public static final RegistryObject<Block> POLISHED_TUFF_SLAB = registerBlock("polished_tuff_slab",
            () -> new SlabBlock(tuffProps().sound(ModSounds.POLISHED_TUFF_TYPE)));
    public static final RegistryObject<Block> POLISHED_TUFF_WALL = registerBlock("polished_tuff_wall",
            () -> new WallBlock(tuffProps().sound(ModSounds.POLISHED_TUFF_TYPE).forceSolidOn()));

    public static final RegistryObject<Block> TUFF_BRICKS = registerBlock("tuff_bricks",
            () -> new Block(tuffProps().sound(ModSounds.TUFF_BRICKS_TYPE)));
    public static final RegistryObject<Block> TUFF_BRICK_STAIRS = registerBlock("tuff_brick_stairs",
            () -> new StairBlock(() -> TUFF_BRICKS.get().defaultBlockState(), tuffProps().sound(ModSounds.TUFF_BRICKS_TYPE)));
    public static final RegistryObject<Block> TUFF_BRICK_SLAB = registerBlock("tuff_brick_slab",
            () -> new SlabBlock(tuffProps().sound(ModSounds.TUFF_BRICKS_TYPE)));
    public static final RegistryObject<Block> TUFF_BRICK_WALL = registerBlock("tuff_brick_wall",
            () -> new WallBlock(tuffProps().sound(ModSounds.TUFF_BRICKS_TYPE).forceSolidOn()));
    public static final RegistryObject<Block> CHISELED_TUFF_BRICKS = registerBlock("chiseled_tuff_bricks",
            () -> new Block(tuffProps().sound(ModSounds.TUFF_BRICKS_TYPE)));

    // --- Functional & Trial Chamber blocks ---
    public static final RegistryObject<Block> CRAFTER = registerBlock("crafter",
            () -> new CrafterBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.5F, 3.5F)));

    public static final RegistryObject<Block> HEAVY_CORE = registerBlock("heavy_core",
            () -> new HeavyCoreBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).instrument(NoteBlockInstrument.SNARE)
                    .sound(ModSounds.HEAVY_CORE_TYPE).strength(10.0F, 1200.0F).pushReaction(PushReaction.NORMAL)), Rarity.EPIC);

    public static final RegistryObject<Block> TRIAL_SPAWNER = registerBlock("trial_spawner",
            () -> new TrialSpawnerBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM)
                    .lightLevel(state -> state.getValue(TrialSpawnerBlock.STATE).lightLevel()).strength(50.0F)
                    .sound(ModSounds.TRIAL_SPAWNER_TYPE).isViewBlocking((state, level, pos) -> false).noOcclusion()));

    public static final RegistryObject<Block> VAULT = registerBlock("vault",
            () -> new VaultBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM)
                    .lightLevel(VaultBlock::lightLevel).strength(50.0F)
                    .sound(ModSounds.VAULT_TYPE).isViewBlocking((state, level, pos) -> false).noOcclusion()));

    private ModBlocks() {
    }

    private static BlockBehaviour.Properties copperProps(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(3.0F, 6.0F).sound(SoundType.COPPER).requiresCorrectToolForDrops();
    }

    private static BlockBehaviour.Properties copperBulbProps(MapColor color, int litLight) {
        return copperProps(color).sound(ModSounds.COPPER_BULB_TYPE).isRedstoneConductor((state, level, pos) -> false).lightLevel(state -> state.getValue(CopperBulbBlock.LIT) ? litLight : 0);
    }

    private static BlockBehaviour.Properties copperGrateProps(MapColor color) {
        return copperProps(color).sound(ModSounds.COPPER_GRATE_TYPE).noOcclusion().isValidSpawn((s, l, p, e) -> false).isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false);
    }

    private static BlockBehaviour.Properties copperDoorProps(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(3.0F, 6.0F).noOcclusion().requiresCorrectToolForDrops().pushReaction(PushReaction.DESTROY);
    }

    private static BlockBehaviour.Properties copperTrapdoorProps(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(3.0F, 6.0F).noOcclusion().requiresCorrectToolForDrops()
                .isValidSpawn((state, level, pos, type) -> false);
    }

    private static BlockBehaviour.Properties tuffProps() {
        return BlockBehaviour.Properties.copy(Blocks.TUFF);
    }

    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> supplier) {
        return registerBlock(name, supplier, Rarity.COMMON);
    }

    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> supplier, Rarity rarity) {
        RegistryObject<T> block = BLOCKS.register(name, supplier);
        ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties().rarity(rarity)));
        return block;
    }

    public static void initCopperWeathering() {
        CopperWeatheringHelper.registerOxidationChain(COPPER_BULB, EXPOSED_COPPER_BULB, WEATHERED_COPPER_BULB, OXIDIZED_COPPER_BULB);
        CopperWeatheringHelper.registerOxidationChain(COPPER_GRATE, EXPOSED_COPPER_GRATE, WEATHERED_COPPER_GRATE, OXIDIZED_COPPER_GRATE);
        CopperWeatheringHelper.registerOxidationChain(CHISELED_COPPER, EXPOSED_CHISELED_COPPER, WEATHERED_CHISELED_COPPER, OXIDIZED_CHISELED_COPPER);
        CopperWeatheringHelper.registerOxidationChain(COPPER_DOOR, EXPOSED_COPPER_DOOR, WEATHERED_COPPER_DOOR, OXIDIZED_COPPER_DOOR);
        CopperWeatheringHelper.registerOxidationChain(COPPER_TRAPDOOR, EXPOSED_COPPER_TRAPDOOR, WEATHERED_COPPER_TRAPDOOR, OXIDIZED_COPPER_TRAPDOOR);

        CopperWeatheringHelper.registerWaxable(COPPER_BULB, WAXED_COPPER_BULB);
        CopperWeatheringHelper.registerWaxable(EXPOSED_COPPER_BULB, WAXED_EXPOSED_COPPER_BULB);
        CopperWeatheringHelper.registerWaxable(WEATHERED_COPPER_BULB, WAXED_WEATHERED_COPPER_BULB);
        CopperWeatheringHelper.registerWaxable(OXIDIZED_COPPER_BULB, WAXED_OXIDIZED_COPPER_BULB);

        CopperWeatheringHelper.registerWaxable(COPPER_GRATE, WAXED_COPPER_GRATE);
        CopperWeatheringHelper.registerWaxable(EXPOSED_COPPER_GRATE, WAXED_EXPOSED_COPPER_GRATE);
        CopperWeatheringHelper.registerWaxable(WEATHERED_COPPER_GRATE, WAXED_WEATHERED_COPPER_GRATE);
        CopperWeatheringHelper.registerWaxable(OXIDIZED_COPPER_GRATE, WAXED_OXIDIZED_COPPER_GRATE);

        CopperWeatheringHelper.registerWaxable(CHISELED_COPPER, WAXED_CHISELED_COPPER);
        CopperWeatheringHelper.registerWaxable(EXPOSED_CHISELED_COPPER, WAXED_EXPOSED_CHISELED_COPPER);
        CopperWeatheringHelper.registerWaxable(WEATHERED_CHISELED_COPPER, WAXED_WEATHERED_CHISELED_COPPER);
        CopperWeatheringHelper.registerWaxable(OXIDIZED_CHISELED_COPPER, WAXED_OXIDIZED_CHISELED_COPPER);

        CopperWeatheringHelper.registerWaxable(COPPER_DOOR, WAXED_COPPER_DOOR);
        CopperWeatheringHelper.registerWaxable(EXPOSED_COPPER_DOOR, WAXED_EXPOSED_COPPER_DOOR);
        CopperWeatheringHelper.registerWaxable(WEATHERED_COPPER_DOOR, WAXED_WEATHERED_COPPER_DOOR);
        CopperWeatheringHelper.registerWaxable(OXIDIZED_COPPER_DOOR, WAXED_OXIDIZED_COPPER_DOOR);

        CopperWeatheringHelper.registerWaxable(COPPER_TRAPDOOR, WAXED_COPPER_TRAPDOOR);
        CopperWeatheringHelper.registerWaxable(EXPOSED_COPPER_TRAPDOOR, WAXED_EXPOSED_COPPER_TRAPDOOR);
        CopperWeatheringHelper.registerWaxable(WEATHERED_COPPER_TRAPDOOR, WAXED_WEATHERED_COPPER_TRAPDOOR);
        CopperWeatheringHelper.registerWaxable(OXIDIZED_COPPER_TRAPDOOR, WAXED_OXIDIZED_COPPER_TRAPDOOR);
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
