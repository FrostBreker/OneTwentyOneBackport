package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.block.CopperBulbBlock;
import fr.frostbreker.onetwentyone.block.CopperDoorBlock;
import fr.frostbreker.onetwentyone.block.CopperGrateBlock;
import fr.frostbreker.onetwentyone.block.CopperTrapdoorBlock;
import fr.frostbreker.onetwentyone.block.CrafterBlock;
import fr.frostbreker.onetwentyone.block.HeavyCoreBlock;
import fr.frostbreker.onetwentyone.block.TrialSpawnerBlock;
import fr.frostbreker.onetwentyone.block.VaultBlock;
import fr.frostbreker.onetwentyone.common.block.ItemModSlab;
import fr.frostbreker.onetwentyone.common.block.LaterBlock;
import fr.frostbreker.onetwentyone.common.block.LaterItemBlock;
import fr.frostbreker.onetwentyone.common.block.ModSlab;
import fr.frostbreker.onetwentyone.common.block.ModStairs;
import fr.frostbreker.onetwentyone.common.block.ModWall;
import fr.frostbreker.onetwentyone.common.compat.DeferredRegister;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.common.compat.RegistryObject;
import fr.frostbreker.onetwentyone.compat.Cliffs;
import fr.frostbreker.onetwentyone.compat.WeatheringCopper.WeatherState;
import fr.frostbreker.onetwentyone.copper.AgingBulbBlock;
import fr.frostbreker.onetwentyone.copper.AgingDoorBlock;
import fr.frostbreker.onetwentyone.copper.AgingFullBlock;
import fr.frostbreker.onetwentyone.copper.AgingGrateBlock;
import fr.frostbreker.onetwentyone.copper.AgingTrapdoorBlock;
import fr.frostbreker.onetwentyone.copper.CopperFamily;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemDoor;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Block.class);

    // --- copper: four ages, each with and without wax ---
    public static final CopperFamily COPPER_BULBS = new CopperFamily("copper_bulb", ModBlocks::bulb, AgingBulbBlock::new, CopperBulbBlock::new);
    public static final CopperFamily COPPER_GRATES = new CopperFamily("copper_grate", ModBlocks::grate, AgingGrateBlock::new, CopperGrateBlock::new);
    public static final CopperFamily CHISELED_COPPER = new CopperFamily("chiseled_copper", ModBlocks::copper, AgingFullBlock::new, LaterBlock::new);
    public static final CopperFamily COPPER_DOORS = new CopperFamily("copper_door", null, ModBlocks::door, AgingDoorBlock::new, (age, props) -> new CopperDoorBlock(props), ItemDoor::new);
    public static final CopperFamily COPPER_TRAPDOORS = new CopperFamily("copper_trapdoor", ModBlocks::door, AgingTrapdoorBlock::new, CopperTrapdoorBlock::new);

    // --- tuff ---
    public static final RegistryObject<Block> TUFF_STAIRS = registerBlock("tuff_stairs", () -> new ModStairs(tuff(Cliffs.TUFF)));
    public static final RegistryObject<Block> TUFF_SLAB = registerBlock("tuff_slab", () -> new ModSlab(tuff(Cliffs.TUFF)), ItemModSlab::new);
    public static final RegistryObject<Block> TUFF_WALL = registerBlock("tuff_wall", () -> new ModWall(tuff(Cliffs.TUFF)));
    public static final RegistryObject<Block> CHISELED_TUFF = registerBlock("chiseled_tuff", () -> new LaterBlock(tuff(Cliffs.TUFF)));
    public static final RegistryObject<Block> POLISHED_TUFF = registerBlock("polished_tuff", () -> new LaterBlock(tuff(ModSounds.POLISHED_TUFF_TYPE)));
    public static final RegistryObject<Block> POLISHED_TUFF_STAIRS = registerBlock("polished_tuff_stairs", () -> new ModStairs(tuff(ModSounds.POLISHED_TUFF_TYPE)));
    public static final RegistryObject<Block> POLISHED_TUFF_SLAB = registerBlock("polished_tuff_slab", () -> new ModSlab(tuff(ModSounds.POLISHED_TUFF_TYPE)), ItemModSlab::new);
    public static final RegistryObject<Block> POLISHED_TUFF_WALL = registerBlock("polished_tuff_wall", () -> new ModWall(tuff(ModSounds.POLISHED_TUFF_TYPE)));
    public static final RegistryObject<Block> TUFF_BRICKS = registerBlock("tuff_bricks", () -> new LaterBlock(tuff(ModSounds.TUFF_BRICKS_TYPE)));
    public static final RegistryObject<Block> TUFF_BRICK_STAIRS = registerBlock("tuff_brick_stairs", () -> new ModStairs(tuff(ModSounds.TUFF_BRICKS_TYPE)));
    public static final RegistryObject<Block> TUFF_BRICK_SLAB = registerBlock("tuff_brick_slab", () -> new ModSlab(tuff(ModSounds.TUFF_BRICKS_TYPE)), ItemModSlab::new);
    public static final RegistryObject<Block> TUFF_BRICK_WALL = registerBlock("tuff_brick_wall", () -> new ModWall(tuff(ModSounds.TUFF_BRICKS_TYPE)));
    public static final RegistryObject<Block> CHISELED_TUFF_BRICKS = registerBlock("chiseled_tuff_bricks", () -> new LaterBlock(tuff(ModSounds.TUFF_BRICKS_TYPE)));

    // --- crafter and trial chambers ---
    public static final RegistryObject<Block> CRAFTER = registerBlock("crafter",
            () -> new CrafterBlock(Props.of(Material.ROCK, MapColor.STONE).strength(1.5F, 3.5F)));
    public static final RegistryObject<Block> HEAVY_CORE = registerBlock("heavy_core",
            () -> new HeavyCoreBlock(Props.of(Material.IRON, MapColor.IRON).sound(ModSounds.HEAVY_CORE_TYPE).strength(10.0F, 1200.0F).noOcclusion()),
            block -> new LaterItemBlock(block).rarity(EnumRarity.EPIC));
    public static final RegistryObject<Block> TRIAL_SPAWNER = registerBlock("trial_spawner",
            () -> new TrialSpawnerBlock(Props.of(Material.ROCK, MapColor.STONE).lightLevel(state -> state.getValue(TrialSpawnerBlock.STATE).lightLevel())
                    .strength(50.0F).sound(ModSounds.TRIAL_SPAWNER_TYPE).noOcclusion()));
    public static final RegistryObject<Block> VAULT = registerBlock("vault",
            () -> new VaultBlock(Props.of(Material.ROCK, MapColor.STONE).lightLevel(VaultBlock::lightLevel)
                    .strength(50.0F).sound(ModSounds.VAULT_TYPE).noOcclusion()));

    private ModBlocks() {
    }

    private static Props copper(WeatherState age) {
        return Props.of(Material.IRON, CopperFamily.colorOf(age)).strength(3.0F, 6.0F).sound(Cliffs.COPPER).requiresCorrectToolForDrops();
    }

    /** A bulb shines less when it is older. */
    private static Props bulb(WeatherState age) {
        int light = switch (age) {
            case UNAFFECTED -> 15;
            case EXPOSED -> 12;
            case WEATHERED -> 8;
            case OXIDIZED -> 4;
        };
        return copper(age).sound(ModSounds.COPPER_BULB_TYPE).noRedstoneConductor().lightLevel(state -> state.getValue(CopperBulbBlock.LIT) ? light : 0);
    }

    private static Props grate(WeatherState age) {
        return copper(age).sound(ModSounds.COPPER_GRATE_TYPE).noOcclusion();
    }

    private static Props door(WeatherState age) {
        return copper(age).noOcclusion();
    }

    private static Props tuff(SoundType sound) {
        return Props.of(Material.ROCK, MapColor.GRAY).strength(1.5F, 6.0F).sound(sound).requiresCorrectToolForDrops();
    }

    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> supplier) {
        return registerBlock(name, supplier, LaterItemBlock::new);
    }

    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> supplier, Function<Block, Item> item) {
        RegistryObject<T> block = BLOCKS.register(name, supplier);
        ModItems.ITEMS.register(name, () -> item.apply(block.get()));
        return block;
    }

    public static List<CopperFamily> copperFamilies() {
        return Arrays.asList(COPPER_BULBS, COPPER_GRATES, CHISELED_COPPER, COPPER_DOORS, COPPER_TRAPDOORS);
    }

    public static void initCopperWeathering() {
        copperFamilies().forEach(CopperFamily::link);
    }
}
