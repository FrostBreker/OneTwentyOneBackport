package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.block.CopperBulbBlock;
import fr.frostbreker.onetwentyone.block.CopperDoorBlock;
import fr.frostbreker.onetwentyone.block.CopperGrateBlock;
import fr.frostbreker.onetwentyone.block.CopperTrapdoorBlock;
import fr.frostbreker.onetwentyone.block.CopperWeatheringHelper;
import fr.frostbreker.onetwentyone.block.CrafterBlock;
import fr.frostbreker.onetwentyone.block.HeavyCoreBlock;
import fr.frostbreker.onetwentyone.block.TrialSpawnerBlock;
import fr.frostbreker.onetwentyone.block.VaultBlock;
import fr.frostbreker.onetwentyone.block.WeatheringCopperBlock;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Supplier;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, OneTwentyOneMod.MOD_ID);

    // Copper Bulbs
    public static final RegistryObject<Block> COPPER_BULB = registerBlock("copper_bulb", () -> new CopperBulbBlock(copperBulbProps(MaterialColor.COLOR_ORANGE, 15), true));
    public static final RegistryObject<Block> EXPOSED_COPPER_BULB = registerBlock("exposed_copper_bulb", () -> new CopperBulbBlock(copperBulbProps(MaterialColor.TERRACOTTA_LIGHT_GRAY, 12), true));
    public static final RegistryObject<Block> WEATHERED_COPPER_BULB = registerBlock("weathered_copper_bulb", () -> new CopperBulbBlock(copperBulbProps(MaterialColor.WARPED_STEM, 8), true));
    public static final RegistryObject<Block> OXIDIZED_COPPER_BULB = registerBlock("oxidized_copper_bulb", () -> new CopperBulbBlock(copperBulbProps(MaterialColor.WARPED_NYLIUM, 4), true));
    public static final RegistryObject<Block> WAXED_COPPER_BULB = registerBlock("waxed_copper_bulb", () -> new CopperBulbBlock(copperBulbProps(MaterialColor.COLOR_ORANGE, 15), false));
    public static final RegistryObject<Block> WAXED_EXPOSED_COPPER_BULB = registerBlock("waxed_exposed_copper_bulb", () -> new CopperBulbBlock(copperBulbProps(MaterialColor.TERRACOTTA_LIGHT_GRAY, 12), false));
    public static final RegistryObject<Block> WAXED_WEATHERED_COPPER_BULB = registerBlock("waxed_weathered_copper_bulb", () -> new CopperBulbBlock(copperBulbProps(MaterialColor.WARPED_STEM, 8), false));
    public static final RegistryObject<Block> WAXED_OXIDIZED_COPPER_BULB = registerBlock("waxed_oxidized_copper_bulb", () -> new CopperBulbBlock(copperBulbProps(MaterialColor.WARPED_NYLIUM, 4), false));

    // Copper Grates
    public static final RegistryObject<Block> COPPER_GRATE = registerBlock("copper_grate", () -> new CopperGrateBlock(copperGrateProps(MaterialColor.COLOR_ORANGE), true));
    public static final RegistryObject<Block> EXPOSED_COPPER_GRATE = registerBlock("exposed_copper_grate", () -> new CopperGrateBlock(copperGrateProps(MaterialColor.TERRACOTTA_LIGHT_GRAY), true));
    public static final RegistryObject<Block> WEATHERED_COPPER_GRATE = registerBlock("weathered_copper_grate", () -> new CopperGrateBlock(copperGrateProps(MaterialColor.WARPED_STEM), true));
    public static final RegistryObject<Block> OXIDIZED_COPPER_GRATE = registerBlock("oxidized_copper_grate", () -> new CopperGrateBlock(copperGrateProps(MaterialColor.WARPED_NYLIUM), true));
    public static final RegistryObject<Block> WAXED_COPPER_GRATE = registerBlock("waxed_copper_grate", () -> new CopperGrateBlock(copperGrateProps(MaterialColor.COLOR_ORANGE), false));
    public static final RegistryObject<Block> WAXED_EXPOSED_COPPER_GRATE = registerBlock("waxed_exposed_copper_grate", () -> new CopperGrateBlock(copperGrateProps(MaterialColor.TERRACOTTA_LIGHT_GRAY), false));
    public static final RegistryObject<Block> WAXED_WEATHERED_COPPER_GRATE = registerBlock("waxed_weathered_copper_grate", () -> new CopperGrateBlock(copperGrateProps(MaterialColor.WARPED_STEM), false));
    public static final RegistryObject<Block> WAXED_OXIDIZED_COPPER_GRATE = registerBlock("waxed_oxidized_copper_grate", () -> new CopperGrateBlock(copperGrateProps(MaterialColor.WARPED_NYLIUM), false));

    // Chiseled Copper
    public static final RegistryObject<Block> CHISELED_COPPER = registerBlock("chiseled_copper", () -> new WeatheringCopperBlock(copperProps(MaterialColor.COLOR_ORANGE)));
    public static final RegistryObject<Block> EXPOSED_CHISELED_COPPER = registerBlock("exposed_chiseled_copper", () -> new WeatheringCopperBlock(copperProps(MaterialColor.TERRACOTTA_LIGHT_GRAY)));
    public static final RegistryObject<Block> WEATHERED_CHISELED_COPPER = registerBlock("weathered_chiseled_copper", () -> new WeatheringCopperBlock(copperProps(MaterialColor.WARPED_STEM)));
    public static final RegistryObject<Block> OXIDIZED_CHISELED_COPPER = registerBlock("oxidized_chiseled_copper", () -> new WeatheringCopperBlock(copperProps(MaterialColor.WARPED_NYLIUM)));
    public static final RegistryObject<Block> WAXED_CHISELED_COPPER = registerBlock("waxed_chiseled_copper", () -> new Block(copperProps(MaterialColor.COLOR_ORANGE)));
    public static final RegistryObject<Block> WAXED_EXPOSED_CHISELED_COPPER = registerBlock("waxed_exposed_chiseled_copper", () -> new Block(copperProps(MaterialColor.TERRACOTTA_LIGHT_GRAY)));
    public static final RegistryObject<Block> WAXED_WEATHERED_CHISELED_COPPER = registerBlock("waxed_weathered_chiseled_copper", () -> new Block(copperProps(MaterialColor.WARPED_STEM)));
    public static final RegistryObject<Block> WAXED_OXIDIZED_CHISELED_COPPER = registerBlock("waxed_oxidized_chiseled_copper", () -> new Block(copperProps(MaterialColor.WARPED_NYLIUM)));

    // Copper Doors
    public static final RegistryObject<Block> COPPER_DOOR = registerBlock("copper_door", () -> new CopperDoorBlock(copperDoorProps(MaterialColor.COLOR_ORANGE), true));
    public static final RegistryObject<Block> EXPOSED_COPPER_DOOR = registerBlock("exposed_copper_door", () -> new CopperDoorBlock(copperDoorProps(MaterialColor.TERRACOTTA_LIGHT_GRAY), true));
    public static final RegistryObject<Block> WEATHERED_COPPER_DOOR = registerBlock("weathered_copper_door", () -> new CopperDoorBlock(copperDoorProps(MaterialColor.WARPED_STEM), true));
    public static final RegistryObject<Block> OXIDIZED_COPPER_DOOR = registerBlock("oxidized_copper_door", () -> new CopperDoorBlock(copperDoorProps(MaterialColor.WARPED_NYLIUM), true));
    public static final RegistryObject<Block> WAXED_COPPER_DOOR = registerBlock("waxed_copper_door", () -> new CopperDoorBlock(copperDoorProps(MaterialColor.COLOR_ORANGE), false));
    public static final RegistryObject<Block> WAXED_EXPOSED_COPPER_DOOR = registerBlock("waxed_exposed_copper_door", () -> new CopperDoorBlock(copperDoorProps(MaterialColor.TERRACOTTA_LIGHT_GRAY), false));
    public static final RegistryObject<Block> WAXED_WEATHERED_COPPER_DOOR = registerBlock("waxed_weathered_copper_door", () -> new CopperDoorBlock(copperDoorProps(MaterialColor.WARPED_STEM), false));
    public static final RegistryObject<Block> WAXED_OXIDIZED_COPPER_DOOR = registerBlock("waxed_oxidized_copper_door", () -> new CopperDoorBlock(copperDoorProps(MaterialColor.WARPED_NYLIUM), false));

    // Copper Trapdoors
    public static final RegistryObject<Block> COPPER_TRAPDOOR = registerBlock("copper_trapdoor", () -> new CopperTrapdoorBlock(copperDoorProps(MaterialColor.COLOR_ORANGE), true));
    public static final RegistryObject<Block> EXPOSED_COPPER_TRAPDOOR = registerBlock("exposed_copper_trapdoor", () -> new CopperTrapdoorBlock(copperDoorProps(MaterialColor.TERRACOTTA_LIGHT_GRAY), true));
    public static final RegistryObject<Block> WEATHERED_COPPER_TRAPDOOR = registerBlock("weathered_copper_trapdoor", () -> new CopperTrapdoorBlock(copperDoorProps(MaterialColor.WARPED_STEM), true));
    public static final RegistryObject<Block> OXIDIZED_COPPER_TRAPDOOR = registerBlock("oxidized_copper_trapdoor", () -> new CopperTrapdoorBlock(copperDoorProps(MaterialColor.WARPED_NYLIUM), true));
    public static final RegistryObject<Block> WAXED_COPPER_TRAPDOOR = registerBlock("waxed_copper_trapdoor", () -> new CopperTrapdoorBlock(copperDoorProps(MaterialColor.COLOR_ORANGE), false));
    public static final RegistryObject<Block> WAXED_EXPOSED_COPPER_TRAPDOOR = registerBlock("waxed_exposed_copper_trapdoor", () -> new CopperTrapdoorBlock(copperDoorProps(MaterialColor.TERRACOTTA_LIGHT_GRAY), false));
    public static final RegistryObject<Block> WAXED_WEATHERED_COPPER_TRAPDOOR = registerBlock("waxed_weathered_copper_trapdoor", () -> new CopperTrapdoorBlock(copperDoorProps(MaterialColor.WARPED_STEM), false));
    public static final RegistryObject<Block> WAXED_OXIDIZED_COPPER_TRAPDOOR = registerBlock("waxed_oxidized_copper_trapdoor", () -> new CopperTrapdoorBlock(copperDoorProps(MaterialColor.WARPED_NYLIUM), false));

    // Tuff family
    public static final RegistryObject<Block> POLISHED_TUFF = registerBlock("polished_tuff", () -> new Block(tuffProps()));
    public static final RegistryObject<Block> TUFF_STAIRS = registerBlock("tuff_stairs", () -> new StairsBlock(() -> POLISHED_TUFF.get().defaultBlockState(), tuffProps()));
    public static final RegistryObject<Block> TUFF_SLAB = registerBlock("tuff_slab", () -> new SlabBlock(tuffProps()));
    public static final RegistryObject<Block> TUFF_WALL = registerBlock("tuff_wall", () -> new WallBlock(tuffProps()));
    public static final RegistryObject<Block> CHISELED_TUFF = registerBlock("chiseled_tuff", () -> new Block(tuffProps()));
    public static final RegistryObject<Block> POLISHED_TUFF_STAIRS = registerBlock("polished_tuff_stairs", () -> new StairsBlock(() -> POLISHED_TUFF.get().defaultBlockState(), tuffProps()));
    public static final RegistryObject<Block> POLISHED_TUFF_SLAB = registerBlock("polished_tuff_slab", () -> new SlabBlock(tuffProps()));
    public static final RegistryObject<Block> POLISHED_TUFF_WALL = registerBlock("polished_tuff_wall", () -> new WallBlock(tuffProps()));
    public static final RegistryObject<Block> TUFF_BRICKS = registerBlock("tuff_bricks", () -> new Block(tuffProps()));
    public static final RegistryObject<Block> TUFF_BRICK_STAIRS = registerBlock("tuff_brick_stairs", () -> new StairsBlock(() -> TUFF_BRICKS.get().defaultBlockState(), tuffProps()));
    public static final RegistryObject<Block> TUFF_BRICK_SLAB = registerBlock("tuff_brick_slab", () -> new SlabBlock(tuffProps()));
    public static final RegistryObject<Block> TUFF_BRICK_WALL = registerBlock("tuff_brick_wall", () -> new WallBlock(tuffProps()));
    public static final RegistryObject<Block> CHISELED_TUFF_BRICKS = registerBlock("chiseled_tuff_bricks", () -> new Block(tuffProps()));

    // Functional & Trial Chamber blocks
    public static final RegistryObject<Block> CRAFTER = registerBlock("crafter",
            () -> new CrafterBlock(AbstractBlock.Properties.of(Material.STONE, MaterialColor.STONE).strength(1.5F, 3.5F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> HEAVY_CORE = registerBlock("heavy_core",
            () -> new HeavyCoreBlock(AbstractBlock.Properties.of(Material.METAL, MaterialColor.METAL).strength(10.0F, 1200.0F).sound(SoundType.ANVIL).noOcclusion()));
    public static final RegistryObject<Block> TRIAL_SPAWNER = registerBlock("trial_spawner",
            () -> new TrialSpawnerBlock(AbstractBlock.Properties.of(Material.STONE, MaterialColor.STONE).strength(50.0F, 50.0F).sound(SoundType.METAL).noOcclusion()
                    .lightLevel(state -> { TrialSpawnerBlock.TrialState s = state.getValue(TrialSpawnerBlock.TRIAL_STATE); return s == TrialSpawnerBlock.TrialState.COOLDOWN ? 0 : s == TrialSpawnerBlock.TrialState.INACTIVE ? 4 : 8; })));
    public static final RegistryObject<Block> VAULT = registerBlock("vault",
            () -> new VaultBlock(AbstractBlock.Properties.of(Material.STONE, MaterialColor.STONE).strength(50.0F, 50.0F).sound(new net.minecraftforge.common.util.ForgeSoundType(1.0F, 1.0F,
                    ModSounds.VAULT_BREAK, ModSounds.VAULT_STEP, ModSounds.VAULT_PLACE, ModSounds.VAULT_STEP, ModSounds.VAULT_STEP)).noOcclusion()
                    .lightLevel(VaultBlock::lightLevel)));

    private ModBlocks() {}

    private static AbstractBlock.Properties copperProps(MaterialColor color) {
        return AbstractBlock.Properties.of(Material.METAL, color).strength(3.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops();
    }

    private static AbstractBlock.Properties copperBulbProps(MaterialColor color, int litLight) {
        return copperProps(color).lightLevel(state -> state.getValue(CopperBulbBlock.LIT) ? litLight : 0);
    }

    /** Vanilla 1.21 copper grate sound set (block.copper_grate.*). */
    public static final net.minecraft.block.SoundType COPPER_GRATE_SOUND = new net.minecraftforge.common.util.ForgeSoundType(1.0F, 1.0F,
            ModSounds.COPPER_GRATE_BREAK, ModSounds.COPPER_GRATE_STEP, ModSounds.COPPER_GRATE_PLACE,
            ModSounds.COPPER_GRATE_HIT, ModSounds.COPPER_GRATE_FALL);

    private static AbstractBlock.Properties copperGrateProps(MaterialColor color) {
        return copperProps(color).sound(COPPER_GRATE_SOUND).noOcclusion();
    }

    private static AbstractBlock.Properties copperDoorProps(MaterialColor color) {
        return copperProps(color).noOcclusion();
    }

    private static AbstractBlock.Properties tuffProps() {
        return AbstractBlock.Properties.copy(Blocks.ANDESITE);
    }

    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> supplier) {
        RegistryObject<T> block = BLOCKS.register(name, supplier);
        ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties().tab(ModCreativeTabs.ONE_TWENTY_ONE_TAB)));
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
