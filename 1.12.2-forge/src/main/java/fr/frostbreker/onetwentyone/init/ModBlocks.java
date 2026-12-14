package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.block.BlockCopperBulb;
import fr.frostbreker.onetwentyone.block.BlockCopperGrate;
import fr.frostbreker.onetwentyone.block.BlockCopperTrapdoor;
import fr.frostbreker.onetwentyone.block.BlockCrafter;
import fr.frostbreker.onetwentyone.block.BlockHeavyCore;
import fr.frostbreker.onetwentyone.block.BlockSimple121;
import fr.frostbreker.onetwentyone.block.BlockStairs121;
import fr.frostbreker.onetwentyone.block.BlockTrialSpawner;
import fr.frostbreker.onetwentyone.block.BlockVault;
import fr.frostbreker.onetwentyone.block.BlockWall121;
import fr.frostbreker.onetwentyone.block.CopperWeatheringHelper;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class ModBlocks {
    public static final List<Block> ALL_BLOCKS = new ArrayList<>();

    public static final Block COPPER_BULB = add(new BlockCopperBulb("copper_bulb", 15, true));
    public static final Block EXPOSED_COPPER_BULB = add(new BlockCopperBulb("exposed_copper_bulb", 12, true));
    public static final Block WEATHERED_COPPER_BULB = add(new BlockCopperBulb("weathered_copper_bulb", 8, true));
    public static final Block OXIDIZED_COPPER_BULB = add(new BlockCopperBulb("oxidized_copper_bulb", 4, true));
    public static final Block WAXED_COPPER_BULB = add(new BlockCopperBulb("waxed_copper_bulb", 15, false));
    public static final Block WAXED_EXPOSED_COPPER_BULB = add(new BlockCopperBulb("waxed_exposed_copper_bulb", 12, false));
    public static final Block WAXED_WEATHERED_COPPER_BULB = add(new BlockCopperBulb("waxed_weathered_copper_bulb", 8, false));
    public static final Block WAXED_OXIDIZED_COPPER_BULB = add(new BlockCopperBulb("waxed_oxidized_copper_bulb", 4, false));

    public static final Block COPPER_GRATE = add(new BlockCopperGrate("copper_grate", true));
    public static final Block EXPOSED_COPPER_GRATE = add(new BlockCopperGrate("exposed_copper_grate", true));
    public static final Block WEATHERED_COPPER_GRATE = add(new BlockCopperGrate("weathered_copper_grate", true));
    public static final Block OXIDIZED_COPPER_GRATE = add(new BlockCopperGrate("oxidized_copper_grate", true));
    public static final Block WAXED_COPPER_GRATE = add(new BlockCopperGrate("waxed_copper_grate", false));
    public static final Block WAXED_EXPOSED_COPPER_GRATE = add(new BlockCopperGrate("waxed_exposed_copper_grate", false));
    public static final Block WAXED_WEATHERED_COPPER_GRATE = add(new BlockCopperGrate("waxed_weathered_copper_grate", false));
    public static final Block WAXED_OXIDIZED_COPPER_GRATE = add(new BlockCopperGrate("waxed_oxidized_copper_grate", false));

    public static final Block CHISELED_COPPER = add(new BlockSimple121("chiseled_copper", Material.IRON, SoundType.METAL, 3.0F, 6.0F, true));
    public static final Block EXPOSED_CHISELED_COPPER = add(new BlockSimple121("exposed_chiseled_copper", Material.IRON, SoundType.METAL, 3.0F, 6.0F, true));
    public static final Block WEATHERED_CHISELED_COPPER = add(new BlockSimple121("weathered_chiseled_copper", Material.IRON, SoundType.METAL, 3.0F, 6.0F, true));
    public static final Block OXIDIZED_CHISELED_COPPER = add(new BlockSimple121("oxidized_chiseled_copper", Material.IRON, SoundType.METAL, 3.0F, 6.0F, true));
    public static final Block WAXED_CHISELED_COPPER = add(new BlockSimple121("waxed_chiseled_copper", Material.IRON, SoundType.METAL, 3.0F, 6.0F, false));
    public static final Block WAXED_EXPOSED_CHISELED_COPPER = add(new BlockSimple121("waxed_exposed_chiseled_copper", Material.IRON, SoundType.METAL, 3.0F, 6.0F, false));
    public static final Block WAXED_WEATHERED_CHISELED_COPPER = add(new BlockSimple121("waxed_weathered_chiseled_copper", Material.IRON, SoundType.METAL, 3.0F, 6.0F, false));
    public static final Block WAXED_OXIDIZED_CHISELED_COPPER = add(new BlockSimple121("waxed_oxidized_chiseled_copper", Material.IRON, SoundType.METAL, 3.0F, 6.0F, false));

    public static final Block COPPER_TRAPDOOR = add(new BlockCopperTrapdoor("copper_trapdoor", true));
    public static final Block EXPOSED_COPPER_TRAPDOOR = add(new BlockCopperTrapdoor("exposed_copper_trapdoor", true));
    public static final Block WEATHERED_COPPER_TRAPDOOR = add(new BlockCopperTrapdoor("weathered_copper_trapdoor", true));
    public static final Block OXIDIZED_COPPER_TRAPDOOR = add(new BlockCopperTrapdoor("oxidized_copper_trapdoor", true));
    public static final Block WAXED_COPPER_TRAPDOOR = add(new BlockCopperTrapdoor("waxed_copper_trapdoor", false));
    public static final Block WAXED_EXPOSED_COPPER_TRAPDOOR = add(new BlockCopperTrapdoor("waxed_exposed_copper_trapdoor", false));
    public static final Block WAXED_WEATHERED_COPPER_TRAPDOOR = add(new BlockCopperTrapdoor("waxed_weathered_copper_trapdoor", false));
    public static final Block WAXED_OXIDIZED_COPPER_TRAPDOOR = add(new BlockCopperTrapdoor("waxed_oxidized_copper_trapdoor", false));

    public static final Block POLISHED_TUFF = add(new BlockSimple121("polished_tuff", Material.ROCK, SoundType.STONE, 1.5F, 6.0F, false));
    public static final Block TUFF_BRICKS = add(new BlockSimple121("tuff_bricks", Material.ROCK, SoundType.STONE, 1.5F, 6.0F, false));
    public static final Block CHISELED_TUFF = add(new BlockSimple121("chiseled_tuff", Material.ROCK, SoundType.STONE, 1.5F, 6.0F, false));
    public static final Block CHISELED_TUFF_BRICKS = add(new BlockSimple121("chiseled_tuff_bricks", Material.ROCK, SoundType.STONE, 1.5F, 6.0F, false));
    public static final Block TUFF_STAIRS = add(new BlockStairs121("tuff_stairs", POLISHED_TUFF.getDefaultState()));
    public static final Block POLISHED_TUFF_STAIRS = add(new BlockStairs121("polished_tuff_stairs", POLISHED_TUFF.getDefaultState()));
    public static final Block TUFF_BRICK_STAIRS = add(new BlockStairs121("tuff_brick_stairs", TUFF_BRICKS.getDefaultState()));
    public static final Block TUFF_WALL = add(new BlockWall121("tuff_wall", POLISHED_TUFF));
    public static final Block POLISHED_TUFF_WALL = add(new BlockWall121("polished_tuff_wall", POLISHED_TUFF));
    public static final Block TUFF_BRICK_WALL = add(new BlockWall121("tuff_brick_wall", TUFF_BRICKS));

    public static final Block CRAFTER = add(new BlockCrafter());
    public static final Block HEAVY_CORE = add(new BlockHeavyCore());
    public static final Block TRIAL_SPAWNER = add(new BlockTrialSpawner());
    public static final Block VAULT = add(new BlockVault());

    private ModBlocks() {}

    private static Block add(Block b) {
        ALL_BLOCKS.add(b);
        return b;
    }

    public static void initCopperWeathering() {
        CopperWeatheringHelper.registerChain(COPPER_BULB, EXPOSED_COPPER_BULB, WEATHERED_COPPER_BULB, OXIDIZED_COPPER_BULB);
        CopperWeatheringHelper.registerChain(COPPER_GRATE, EXPOSED_COPPER_GRATE, WEATHERED_COPPER_GRATE, OXIDIZED_COPPER_GRATE);
        CopperWeatheringHelper.registerChain(CHISELED_COPPER, EXPOSED_CHISELED_COPPER, WEATHERED_CHISELED_COPPER, OXIDIZED_CHISELED_COPPER);
        CopperWeatheringHelper.registerChain(COPPER_TRAPDOOR, EXPOSED_COPPER_TRAPDOOR, WEATHERED_COPPER_TRAPDOOR, OXIDIZED_COPPER_TRAPDOOR);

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
        CopperWeatheringHelper.registerWaxable(COPPER_TRAPDOOR, WAXED_COPPER_TRAPDOOR);
        CopperWeatheringHelper.registerWaxable(EXPOSED_COPPER_TRAPDOOR, WAXED_EXPOSED_COPPER_TRAPDOOR);
        CopperWeatheringHelper.registerWaxable(WEATHERED_COPPER_TRAPDOOR, WAXED_WEATHERED_COPPER_TRAPDOOR);
        CopperWeatheringHelper.registerWaxable(OXIDIZED_COPPER_TRAPDOOR, WAXED_OXIDIZED_COPPER_TRAPDOOR);
    }

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        event.getRegistry().registerAll(ALL_BLOCKS.toArray(new Block[0]));
    }

    @SubscribeEvent
    public static void registerItemBlocks(RegistryEvent.Register<Item> event) {
        for (Block b : ALL_BLOCKS) {
            ItemBlock ib = new ItemBlock(b);
            ib.setRegistryName(b.getRegistryName());
            event.getRegistry().register(ib);
        }
    }
}
