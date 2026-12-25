package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.block.ItemModSlab;
import fr.frostbreker.onetwentyone.common.block.LaterBlock;
import fr.frostbreker.onetwentyone.common.block.LaterItemBlock;
import fr.frostbreker.onetwentyone.common.block.ModButton;
import fr.frostbreker.onetwentyone.common.block.ModDoor;
import fr.frostbreker.onetwentyone.common.block.ModFence;
import fr.frostbreker.onetwentyone.common.block.ModFenceGate;
import fr.frostbreker.onetwentyone.common.block.ModPressurePlate;
import fr.frostbreker.onetwentyone.common.block.ModSlab;
import fr.frostbreker.onetwentyone.common.block.ModStairs;
import fr.frostbreker.onetwentyone.common.block.ModTrapDoor;
import fr.frostbreker.onetwentyone.common.block.ModWall;
import fr.frostbreker.onetwentyone.common.block.PottedPlantBlock;
import fr.frostbreker.onetwentyone.common.compat.DeferredRegister;
import fr.frostbreker.onetwentyone.common.compat.EntityType;
import fr.frostbreker.onetwentyone.common.compat.ItemProps;
import fr.frostbreker.onetwentyone.common.compat.J8;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.common.compat.RegistryObject;
import fr.frostbreker.onetwentyone.common.item.ModItem;
import fr.frostbreker.onetwentyone.common.item.ModSpawnEgg;
import fr.frostbreker.onetwentyone.compat.Cliffs;
import fr.frostbreker.onetwentyone.garden.sign.CeilingHangingSignBlock;
import fr.frostbreker.onetwentyone.garden.sign.HangingSignBlockEntity;
import fr.frostbreker.onetwentyone.garden.sign.HangingSignItem;
import fr.frostbreker.onetwentyone.garden.sign.PaleOakSignBlock;
import fr.frostbreker.onetwentyone.garden.sign.PaleOakSignItem;
import fr.frostbreker.onetwentyone.garden.sign.WallHangingSignBlock;
import fr.frostbreker.onetwentyone.garden.worldgen.PaleGardenBiome;
import fr.frostbreker.onetwentyone.init.ModBlockEntities;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.EnumPushReaction;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemDoor;
import net.minecraft.world.biome.Biome;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/** Everything of the pale garden of 1.21.4: wood, moss, resin, flowers, the creaking and its heart, the biome. */
public final class PaleGarden {
    public static final String FEATURE = "onetwentyone:pale_garden";
    private static final DeferredRegister<Biome> BIOMES = DeferredRegister.create(Biome.class);
    public static final RegistryObject<Biome> BIOME = BIOMES.register("pale_garden", PaleGardenBiome::new);
    /** The game needs to know the name before it reads data packs. The biome itself is in the data of the mod. */


    // --- wood ---------------------------------------------------------------------------------------------------

    public static final RegistryObject<Block> PALE_OAK_PLANKS = block("pale_oak_planks", () -> new LaterBlock(planks()));
    public static final RegistryObject<Block> STRIPPED_PALE_OAK_LOG = block("stripped_pale_oak_log", () -> new PaleOakLogBlock(null, MapColor.QUARTZ, log(MapColor.QUARTZ)));
    public static final RegistryObject<Block> PALE_OAK_LOG = block("pale_oak_log", () -> new PaleOakLogBlock(STRIPPED_PALE_OAK_LOG, MapColor.QUARTZ, log(MapColor.STONE)));
    public static final RegistryObject<Block> STRIPPED_PALE_OAK_WOOD = block("stripped_pale_oak_wood", () -> new PaleOakLogBlock(null, MapColor.QUARTZ, log(MapColor.QUARTZ)));
    public static final RegistryObject<Block> PALE_OAK_WOOD = block("pale_oak_wood", () -> new PaleOakLogBlock(STRIPPED_PALE_OAK_WOOD, MapColor.STONE, log(MapColor.STONE)));
    public static final RegistryObject<Block> PALE_OAK_STAIRS = block("pale_oak_stairs", () -> new ModStairs(planks()));
    public static final RegistryObject<Block> PALE_OAK_SLAB = block("pale_oak_slab", () -> new ModSlab(planks()), ItemModSlab::new);
    public static final RegistryObject<Block> PALE_OAK_FENCE = block("pale_oak_fence", () -> new ModFence(planks()));
    public static final RegistryObject<Block> PALE_OAK_FENCE_GATE = block("pale_oak_fence_gate", () -> new ModFenceGate(planks()));
    public static final RegistryObject<Block> PALE_OAK_DOOR = block("pale_oak_door", () -> new ModDoor(Props.of(Material.WOOD, MapColor.QUARTZ).strength(3.0F).noOcclusion()), ItemDoor::new);
    public static final RegistryObject<Block> PALE_OAK_TRAPDOOR = block("pale_oak_trapdoor", () -> new ModTrapDoor(Props.of(Material.WOOD, MapColor.QUARTZ).strength(3.0F).noOcclusion()));
    public static final RegistryObject<Block> PALE_OAK_PRESSURE_PLATE = block("pale_oak_pressure_plate", () -> new ModPressurePlate());
    public static final RegistryObject<Block> PALE_OAK_BUTTON = block("pale_oak_button", () -> new ModButton());
    public static final RegistryObject<Block> PALE_OAK_SIGN = blockOnly("pale_oak_sign", () -> new PaleOakSignBlock.Standing(sign()));
    public static final RegistryObject<Block> PALE_OAK_WALL_SIGN = blockOnly("pale_oak_wall_sign", () -> new PaleOakSignBlock.Wall(sign()));
    public static final RegistryObject<Block> PALE_OAK_HANGING_SIGN = blockOnly("pale_oak_hanging_sign", () -> new CeilingHangingSignBlock(sign()));
    public static final RegistryObject<Block> PALE_OAK_WALL_HANGING_SIGN = blockOnly("pale_oak_wall_hanging_sign",
            () -> new WallHangingSignBlock(sign()));
    public static final RegistryObject<Block> PALE_OAK_LEAVES = block("pale_oak_leaves", () -> new PaleOakLeavesBlock(Later.colored(Props.copy(Blocks.LEAVES), MapColor.IRON)));
    public static final RegistryObject<Block> PALE_OAK_SAPLING = block("pale_oak_sapling", () -> new PaleOakSaplingBlock(flower(MapColor.IRON)));

    public static final RegistryObject<Item> PALE_OAK_SIGN_ITEM = ModItems.ITEMS.register("pale_oak_sign",
            () -> new PaleOakSignItem(PALE_OAK_SIGN, PALE_OAK_WALL_SIGN, new ItemProps().stacksTo(16)));
    public static final RegistryObject<Item> PALE_OAK_HANGING_SIGN_ITEM = ModItems.ITEMS.register("pale_oak_hanging_sign",
            () -> new HangingSignItem(PALE_OAK_HANGING_SIGN, PALE_OAK_WALL_HANGING_SIGN, new ItemProps().stacksTo(16)));
    public static final RegistryObject<EntityType<PaleOakBoat>> PALE_OAK_BOAT_ENTITY = ModEntities.ENTITIES.register("pale_oak_boat",
            () -> EntityType.Builder.<PaleOakBoat>of(PaleOakBoat.class, PaleOakBoat::new, null).sized(1.375F, 0.5625F).clientTrackingRange(10).build("pale_oak_boat"));
    public static final RegistryObject<EntityType<PaleOakChestBoat>> PALE_OAK_CHEST_BOAT_ENTITY = ModEntities.ENTITIES.register("pale_oak_chest_boat",
            () -> EntityType.Builder.<PaleOakChestBoat>of(PaleOakChestBoat.class, PaleOakChestBoat::new, null).sized(1.375F, 0.5625F).clientTrackingRange(10).build("pale_oak_chest_boat"));
    public static final RegistryObject<Item> PALE_OAK_BOAT = boat("pale_oak_boat", PALE_OAK_BOAT_ENTITY);
    public static final RegistryObject<Item> PALE_OAK_CHEST_BOAT = boat("pale_oak_chest_boat", PALE_OAK_CHEST_BOAT_ENTITY);

    // --- plants -------------------------------------------------------------------------------------------------

    public static final RegistryObject<Block> PALE_MOSS_BLOCK = block("pale_moss_block", () -> new PaleMossBlock(Props.of(Material.GRASS, MapColor.SILVER).pushReaction(EnumPushReaction.DESTROY).strength(0.1F).sound(Cliffs.MOSS)));
    public static final RegistryObject<Block> PALE_MOSS_CARPET = block("pale_moss_carpet", () -> new MossyCarpetBlock(moss().strength(0.1F).sound(Cliffs.MOSS_CARPET).noOcclusion()));
    public static final RegistryObject<Block> PALE_HANGING_MOSS = block("pale_hanging_moss", () -> new HangingMossBlock(moss().noCollission().sound(Cliffs.MOSS_CARPET)));
    public static final RegistryObject<Block> OPEN_EYEBLOSSOM = block("open_eyeblossom", () -> new EyeblossomBlock(true, flower(MapColor.ADOBE).randomTicks().offset()));
    public static final RegistryObject<Block> CLOSED_EYEBLOSSOM = block("closed_eyeblossom", () -> new EyeblossomBlock(false, flower(MapColor.IRON).randomTicks().offset()));
    public static final RegistryObject<Block> POTTED_PALE_OAK_SAPLING = blockOnly("potted_pale_oak_sapling",
            () -> new PottedPlantBlock(PALE_OAK_SAPLING));
    public static final RegistryObject<Block> POTTED_OPEN_EYEBLOSSOM = blockOnly("potted_open_eyeblossom", () -> new PottedEyeblossomBlock(true, OPEN_EYEBLOSSOM));
    public static final RegistryObject<Block> POTTED_CLOSED_EYEBLOSSOM = blockOnly("potted_closed_eyeblossom", () -> new PottedEyeblossomBlock(false, CLOSED_EYEBLOSSOM));

    // --- resin --------------------------------------------------------------------------------------------------

    public static final RegistryObject<Block> CREAKING_HEART = block("creaking_heart", () -> new CreakingHeartBlock(Props.of(Material.ROCK, MapColor.ADOBE).strength(10.0F).sound(ModSounds.CREAKING_HEART_TYPE)));
    /** The faces on the floor and on the ceiling make four blocks of it. */
    public static final RegistryObject<Block> RESIN_CLUMP = blockOnly("resin_clump", () -> new ResinClumpBlock(false, false, resin()));
    public static final RegistryObject<Block> RESIN_CLUMP_FLOOR = blockOnly("resin_clump_floor", () -> new ResinClumpBlock(true, false, resin()));
    public static final RegistryObject<Block> RESIN_CLUMP_CEILING = blockOnly("resin_clump_ceiling", () -> new ResinClumpBlock(false, true, resin()));
    public static final RegistryObject<Block> RESIN_CLUMP_BOTH = blockOnly("resin_clump_both", () -> new ResinClumpBlock(true, true, resin()));
    public static final RegistryObject<Item> RESIN_CLUMP_ITEM = ModItems.ITEMS.register("resin_clump", () -> new LaterItemBlock(RESIN_CLUMP.get()));
    public static final RegistryObject<Block> RESIN_BLOCK = block("resin_block", () -> new LaterBlock(Props.of(Material.ROCK, MapColor.ORANGE_STAINED_HARDENED_CLAY).sound(ModSounds.RESIN_TYPE)));
    public static final RegistryObject<Block> RESIN_BRICKS = block("resin_bricks", () -> new LaterBlock(bricks()));
    public static final RegistryObject<Block> RESIN_BRICK_STAIRS = block("resin_brick_stairs", () -> new ModStairs(bricks()));
    public static final RegistryObject<Block> RESIN_BRICK_SLAB = block("resin_brick_slab", () -> new ModSlab(bricks()), ItemModSlab::new);
    public static final RegistryObject<Block> RESIN_BRICK_WALL = block("resin_brick_wall", () -> new ModWall(bricks()));
    public static final RegistryObject<Block> CHISELED_RESIN_BRICKS = block("chiseled_resin_bricks", () -> new LaterBlock(bricks()));
    public static final RegistryObject<Item> RESIN_BRICK = ModItems.ITEMS.register("resin_brick", () -> new ModItem(new ItemProps()));

    // --- creaking -----------------------------------------------------------------------------------------------

    public static final RegistryObject<EntityType<Creaking>> CREAKING = ModEntities.ENTITIES.register("creaking",
            () -> EntityType.Builder.of(Creaking.class, Creaking::new, EnumCreatureType.MONSTER).sized(0.9F, 2.7F).clientTrackingRange(8).build("creaking"));
    public static final RegistryObject<Item> CREAKING_SPAWN_EGG = ModItems.ITEMS.register("creaking_spawn_egg",
            () -> new ModSpawnEgg(OneTwentyOneMod.id("creaking")));
    private PaleGarden() {
    }

    public static boolean isEnabled() {
        return BackportCapabilities.isFeatureEnabled(FEATURE);
    }

    // --- properties ---------------------------------------------------------------------------------------------

    private static Props planks() {
        return Props.of(Material.WOOD, MapColor.QUARTZ).strength(2.0F, 3.0F).sound(SoundType.WOOD);
    }

    private static Props log(MapColor side) {
        return Props.of(Material.WOOD, side).strength(2.0F).sound(SoundType.WOOD);
    }

    private static Props sign() {
        return Props.of(Material.WOOD, MapColor.QUARTZ).noCollission().strength(1.0F).sound(SoundType.WOOD);
    }

    private static Props moss() {
        return Props.of(Material.CARPET, MapColor.SILVER).pushReaction(EnumPushReaction.DESTROY);
    }

    private static Props flower(MapColor color) {
        return Props.of(Material.PLANTS, color).noCollission().instabreak().sound(SoundType.PLANT);
    }

    private static Props resin() {
        return Props.of(Material.VINE, MapColor.ORANGE_STAINED_HARDENED_CLAY).noCollission().sound(ModSounds.RESIN_TYPE);
    }

    public static Block resinClump(boolean floor, boolean ceiling) {
        return (floor ? ceiling ? RESIN_CLUMP_BOTH : RESIN_CLUMP_FLOOR : ceiling ? RESIN_CLUMP_CEILING : RESIN_CLUMP).get();
    }

    private static Props bricks() {
        return Props.of(Material.ROCK, MapColor.ORANGE_STAINED_HARDENED_CLAY).requiresCorrectToolForDrops()
                .sound(ModSounds.RESIN_BRICKS_TYPE).strength(1.5F, 6.0F);
    }

    private static RegistryObject<Block> blockOnly(String name, Supplier<Block> block) {
        return ModBlocks.BLOCKS.register(name, block);
    }

    private static RegistryObject<Block> block(String name, Supplier<Block> supplier) {
        return block(name, supplier, LaterItemBlock::new);
    }

    private static RegistryObject<Block> block(String name, Supplier<Block> supplier, Function<Block, Item> item) {
        RegistryObject<Block> block = blockOnly(name, supplier);
        ModItems.ITEMS.register(name, () -> item.apply(block.get()));
        return block;
    }

    private static RegistryObject<Item> boat(String name, Supplier<? extends EntityType<? extends EntityBoat>> type) {
        return ModItems.ITEMS.register(name, () -> new PaleOakBoatItem(type, new ItemProps().stacksTo(1)));
    }

    // --- setup --------------------------------------------------------------------------------------------------

    public static void setup() {
        ModBlockEntities.add("pale_oak_sign", PaleOakSignBlock.SignTile.class);
        ModBlockEntities.add("hanging_sign", HangingSignBlockEntity.class);
        ModBlockEntities.add("creaking_heart", CreakingHeartBlockEntity.class);
        ((PaleOakBoatItem) PALE_OAK_BOAT.get()).registerDispenser();
        ((PaleOakBoatItem) PALE_OAK_CHEST_BOAT.get()).registerDispenser();
        flammable(5, 20, PALE_OAK_PLANKS, PALE_OAK_SLAB, PALE_OAK_FENCE_GATE, PALE_OAK_FENCE, PALE_OAK_STAIRS);
        flammable(5, 5, PALE_OAK_LOG, STRIPPED_PALE_OAK_LOG, PALE_OAK_WOOD, STRIPPED_PALE_OAK_WOOD);
        flammable(30, 60, PALE_OAK_LEAVES);
        flammable(5, 100, PALE_MOSS_BLOCK, PALE_MOSS_CARPET, PALE_HANGING_MOSS);
        flammable(60, 100, OPEN_EYEBLOSSOM, CLOSED_EYEBLOSSOM);
    }

    @SafeVarargs
    public static void flammable(int catches, int burns, RegistryObject<Block>... blocks) {
        for (RegistryObject<Block> block : blocks) {
            Blocks.FIRE.setFireInfo(block.get(), catches, burns);
        }
    }

    public static List<Object> creativeItems() {
        return J8.listOf(PALE_OAK_LOG.get(), PALE_OAK_WOOD.get(), STRIPPED_PALE_OAK_LOG.get(), STRIPPED_PALE_OAK_WOOD.get(), PALE_OAK_PLANKS.get(), PALE_OAK_STAIRS.get(),
                PALE_OAK_SLAB.get(), PALE_OAK_FENCE.get(), PALE_OAK_FENCE_GATE.get(), PALE_OAK_DOOR.get(), PALE_OAK_TRAPDOOR.get(), PALE_OAK_PRESSURE_PLATE.get(),
                PALE_OAK_BUTTON.get(), PALE_OAK_SIGN_ITEM.get(), PALE_OAK_HANGING_SIGN_ITEM.get(), PALE_OAK_BOAT.get(), PALE_OAK_CHEST_BOAT.get(), PALE_OAK_LEAVES.get(),
                PALE_OAK_SAPLING.get(), PALE_MOSS_BLOCK.get(), PALE_MOSS_CARPET.get(), PALE_HANGING_MOSS.get(), OPEN_EYEBLOSSOM.get(), CLOSED_EYEBLOSSOM.get(),
                CREAKING_HEART.get(), RESIN_CLUMP_ITEM.get(), RESIN_BLOCK.get(), RESIN_BRICK.get(), RESIN_BRICKS.get(), RESIN_BRICK_STAIRS.get(), RESIN_BRICK_SLAB.get(),
                RESIN_BRICK_WALL.get(), CHISELED_RESIN_BRICKS.get(), CREAKING_SPAWN_EGG.get());
    }
}
