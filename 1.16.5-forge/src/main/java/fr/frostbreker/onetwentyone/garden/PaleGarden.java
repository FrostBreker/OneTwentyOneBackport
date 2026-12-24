package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.compat.Cliffs;
import fr.frostbreker.onetwentyone.garden.sign.CeilingHangingSignBlock;
import fr.frostbreker.onetwentyone.garden.sign.HangingSignBlockEntity;
import fr.frostbreker.onetwentyone.garden.sign.HangingSignItem;
import fr.frostbreker.onetwentyone.garden.sign.WallHangingSignBlock;
import fr.frostbreker.onetwentyone.garden.worldgen.CreakingHeartDecorator;
import fr.frostbreker.onetwentyone.garden.worldgen.PaleGardenBiome;
import fr.frostbreker.onetwentyone.garden.worldgen.PaleMossDecorator;
import fr.frostbreker.onetwentyone.init.ModBlockEntities;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mixin.BlockEntityTypeAccessor;
import fr.frostbreker.onetwentyone.mixin.FireBlockInvoker;
import fr.frostbreker.onetwentyone.util.J8;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ComposterBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.FireBlock;
import net.minecraft.block.FlowerPotBlock;
import net.minecraft.block.PressurePlateBlock;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.block.SaplingBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.StandingSignBlock;
import net.minecraft.block.TrapDoorBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.WoodButtonBlock;
import net.minecraft.block.WoodType;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.block.material.PushReaction;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.brain.sensor.SensorType;
import net.minecraft.entity.item.BoatEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.SignItem;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.Direction;
import net.minecraft.util.IItemProvider;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.treedecorator.TreeDecoratorType;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

/** Everything of the pale garden of 1.21.4: wood, moss, resin, flowers, the creaking and its heart, the biome. */
public final class PaleGarden {
    public static final String FEATURE = "onetwentyone:pale_garden";
    public static final RegistryKey<Biome> BIOME = RegistryKey.create(Registry.BIOME_REGISTRY, OneTwentyOneMod.id("pale_garden"));
    /** The placed features that only this biome has, in their order. */
    public static final List<String> FEATURES_OF_BIOME = J8.listOf("pale_garden_vegetation", "pale_moss_patch", "pale_garden_flowers", "flower_pale_garden");
    private static final DeferredRegister<Biome> BIOMES = DeferredRegister.create(ForgeRegistries.BIOMES, OneTwentyOneMod.MOD_ID);
    /** The game needs to know the name before it reads data packs. The biome itself is in the data of the mod. */

    private static final Material MOSS = new Material(MaterialColor.COLOR_LIGHT_GRAY, false, true, true, true, true, false, PushReaction.DESTROY);

    // --- wood ---------------------------------------------------------------------------------------------------

    public static final WoodType WOOD_TYPE = WoodType.register(WoodType.create("onetwentyone:pale_oak"));
    public static final RegistryObject<Block> PALE_OAK_PLANKS = block("pale_oak_planks", () -> new Block(planks()));
    public static final RegistryObject<Block> STRIPPED_PALE_OAK_LOG = block("stripped_pale_oak_log", () -> new PaleOakLogBlock(null, log(MaterialColor.QUARTZ, MaterialColor.QUARTZ)));
    public static final RegistryObject<Block> PALE_OAK_LOG = block("pale_oak_log", () -> new PaleOakLogBlock(STRIPPED_PALE_OAK_LOG, log(MaterialColor.QUARTZ, MaterialColor.STONE)));
    public static final RegistryObject<Block> STRIPPED_PALE_OAK_WOOD = block("stripped_pale_oak_wood", () -> new PaleOakLogBlock(null, log(MaterialColor.QUARTZ, MaterialColor.QUARTZ)));
    public static final RegistryObject<Block> PALE_OAK_WOOD = block("pale_oak_wood", () -> new PaleOakLogBlock(STRIPPED_PALE_OAK_WOOD, log(MaterialColor.STONE, MaterialColor.STONE)));
    public static final RegistryObject<Block> PALE_OAK_STAIRS = block("pale_oak_stairs", () -> new StairsBlock(() -> PALE_OAK_PLANKS.get().defaultBlockState(), planks()));
    public static final RegistryObject<Block> PALE_OAK_SLAB = block("pale_oak_slab", () -> new SlabBlock(planks()));
    public static final RegistryObject<Block> PALE_OAK_FENCE = block("pale_oak_fence", () -> new FenceBlock(planks()));
    public static final RegistryObject<Block> PALE_OAK_FENCE_GATE = block("pale_oak_fence_gate", () -> new FenceGateBlock(planks()));
    public static final RegistryObject<Block> PALE_OAK_DOOR = block("pale_oak_door", () -> new DoorBlock(AbstractBlock.Properties.of(Material.WOOD, MaterialColor.QUARTZ).strength(3.0F).noOcclusion()));
    public static final RegistryObject<Block> PALE_OAK_TRAPDOOR = block("pale_oak_trapdoor", () -> new TrapDoorBlock(AbstractBlock.Properties.of(Material.WOOD, MaterialColor.QUARTZ).strength(3.0F).noOcclusion().isValidSpawn((state, level, pos, type) -> false)));
    public static final RegistryObject<Block> PALE_OAK_PRESSURE_PLATE = block("pale_oak_pressure_plate", () -> new PressurePlateBlock(PressurePlateBlock.Sensitivity.EVERYTHING,
            AbstractBlock.Properties.of(Material.WOOD, MaterialColor.QUARTZ).noCollission().strength(0.5F)));
    public static final RegistryObject<Block> PALE_OAK_BUTTON = block("pale_oak_button", () -> new WoodButtonBlock(AbstractBlock.Properties.of(Material.DECORATION).noCollission().strength(0.5F)));
    public static final RegistryObject<Block> PALE_OAK_SIGN = blockOnly("pale_oak_sign", () -> new StandingSignBlock(sign(), WOOD_TYPE));
    public static final RegistryObject<Block> PALE_OAK_WALL_SIGN = blockOnly("pale_oak_wall_sign", () -> new WallSignBlock(sign().lootFrom(PALE_OAK_SIGN), WOOD_TYPE));
    public static final RegistryObject<Block> PALE_OAK_HANGING_SIGN = blockOnly("pale_oak_hanging_sign", () -> new CeilingHangingSignBlock(sign(), WOOD_TYPE));
    public static final RegistryObject<Block> PALE_OAK_WALL_HANGING_SIGN = blockOnly("pale_oak_wall_hanging_sign",
            () -> new WallHangingSignBlock(sign().lootFrom(PALE_OAK_HANGING_SIGN), WOOD_TYPE));
    public static final RegistryObject<Block> PALE_OAK_LEAVES = block("pale_oak_leaves", () -> new PaleOakLeavesBlock(Later.colored(AbstractBlock.Properties.copy(Blocks.OAK_LEAVES), MaterialColor.METAL)));
    public static final RegistryObject<Block> PALE_OAK_SAPLING = block("pale_oak_sapling", () -> new SaplingBlock(new PaleOakTreeGrower(),
            Later.colored(AbstractBlock.Properties.copy(Blocks.OAK_SAPLING), MaterialColor.METAL)));

    public static final RegistryObject<Item> PALE_OAK_SIGN_ITEM = ModItems.ITEMS.register("pale_oak_sign",
            () -> new SignItem(new Item.Properties().stacksTo(16), PALE_OAK_SIGN.get(), PALE_OAK_WALL_SIGN.get()));
    public static final RegistryObject<Item> PALE_OAK_HANGING_SIGN_ITEM = ModItems.ITEMS.register("pale_oak_hanging_sign",
            () -> new HangingSignItem(PALE_OAK_HANGING_SIGN.get(), PALE_OAK_WALL_HANGING_SIGN.get(), new Item.Properties().stacksTo(16)));
    public static final RegistryObject<TileEntityType<HangingSignBlockEntity>> HANGING_SIGN_ENTITY = ModBlockEntities.BLOCK_ENTITIES.register("hanging_sign",
            () -> TileEntityType.Builder.of(HangingSignBlockEntity::new, PALE_OAK_HANGING_SIGN.get(), PALE_OAK_WALL_HANGING_SIGN.get()).build(null));
    public static final RegistryObject<EntityType<PaleOakBoat>> PALE_OAK_BOAT_ENTITY = ModEntities.ENTITIES.register("pale_oak_boat",
            () -> EntityType.Builder.<PaleOakBoat>of(PaleOakBoat::new, EntityClassification.MISC).sized(1.375F, 0.5625F).clientTrackingRange(10).build("pale_oak_boat"));
    public static final RegistryObject<EntityType<PaleOakChestBoat>> PALE_OAK_CHEST_BOAT_ENTITY = ModEntities.ENTITIES.register("pale_oak_chest_boat",
            () -> EntityType.Builder.<PaleOakChestBoat>of(PaleOakChestBoat::new, EntityClassification.MISC).sized(1.375F, 0.5625F).clientTrackingRange(10).build("pale_oak_chest_boat"));
    public static final RegistryObject<Item> PALE_OAK_BOAT = boat("pale_oak_boat", PALE_OAK_BOAT_ENTITY);
    public static final RegistryObject<Item> PALE_OAK_CHEST_BOAT = boat("pale_oak_chest_boat", PALE_OAK_CHEST_BOAT_ENTITY);

    // --- plants -------------------------------------------------------------------------------------------------

    public static final RegistryObject<Block> PALE_MOSS_BLOCK = block("pale_moss_block", () -> new PaleMossBlock(moss().strength(0.1F).sound(Cliffs.MOSS)));
    public static final RegistryObject<Block> PALE_MOSS_CARPET = block("pale_moss_carpet", () -> new MossyCarpetBlock(moss().strength(0.1F).sound(Cliffs.MOSS_CARPET).noOcclusion()));
    public static final RegistryObject<Block> PALE_HANGING_MOSS = block("pale_hanging_moss", () -> new HangingMossBlock(moss().noCollission().sound(Cliffs.MOSS_CARPET)));
    public static final RegistryObject<Block> OPEN_EYEBLOSSOM = block("open_eyeblossom", () -> new EyeblossomBlock(true, flower(MaterialColor.COLOR_ORANGE)));
    public static final RegistryObject<Block> CLOSED_EYEBLOSSOM = block("closed_eyeblossom", () -> new EyeblossomBlock(false, flower(MaterialColor.METAL)));
    public static final RegistryObject<Block> POTTED_PALE_OAK_SAPLING = blockOnly("potted_pale_oak_sapling",
            () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, PALE_OAK_SAPLING, pot()));
    public static final RegistryObject<Block> POTTED_OPEN_EYEBLOSSOM = blockOnly("potted_open_eyeblossom", () -> new PottedEyeblossomBlock(true, OPEN_EYEBLOSSOM, pot().randomTicks()));
    public static final RegistryObject<Block> POTTED_CLOSED_EYEBLOSSOM = blockOnly("potted_closed_eyeblossom", () -> new PottedEyeblossomBlock(false, CLOSED_EYEBLOSSOM, pot().randomTicks()));

    // --- resin --------------------------------------------------------------------------------------------------

    public static final RegistryObject<Block> CREAKING_HEART = block("creaking_heart", () -> new CreakingHeartBlock(AbstractBlock.Properties.of(Material.STONE, MaterialColor.COLOR_ORANGE).strength(10.0F).sound(ModSounds.CREAKING_HEART_TYPE)));
    public static final RegistryObject<Block> RESIN_CLUMP = block("resin_clump", () -> new ResinClumpBlock(AbstractBlock.Properties.of(Material.REPLACEABLE_PLANT, MaterialColor.TERRACOTTA_ORANGE).noCollission().sound(ModSounds.RESIN_TYPE)));
    public static final RegistryObject<Block> RESIN_BLOCK = block("resin_block", () -> new Block(AbstractBlock.Properties.of(Material.STONE, MaterialColor.TERRACOTTA_ORANGE).sound(ModSounds.RESIN_TYPE)));
    public static final RegistryObject<Block> RESIN_BRICKS = block("resin_bricks", () -> new Block(bricks()));
    public static final RegistryObject<Block> RESIN_BRICK_STAIRS = block("resin_brick_stairs", () -> new StairsBlock(() -> RESIN_BRICKS.get().defaultBlockState(), bricks()));
    public static final RegistryObject<Block> RESIN_BRICK_SLAB = block("resin_brick_slab", () -> new SlabBlock(bricks()));
    public static final RegistryObject<Block> RESIN_BRICK_WALL = block("resin_brick_wall", () -> new WallBlock(bricks()));
    public static final RegistryObject<Block> CHISELED_RESIN_BRICKS = block("chiseled_resin_bricks", () -> new Block(bricks()));
    public static final RegistryObject<Item> RESIN_BRICK = ModItems.ITEMS.register("resin_brick", () -> new Item(new Item.Properties()));
    public static final RegistryObject<TileEntityType<CreakingHeartBlockEntity>> CREAKING_HEART_ENTITY = ModBlockEntities.BLOCK_ENTITIES.register("creaking_heart",
            () -> TileEntityType.Builder.of(CreakingHeartBlockEntity::new, CREAKING_HEART.get()).build(null));

    // --- creaking -----------------------------------------------------------------------------------------------

    public static final RegistryObject<EntityType<Creaking>> CREAKING = ModEntities.ENTITIES.register("creaking",
            () -> EntityType.Builder.of(Creaking::new, EntityClassification.MONSTER).sized(0.9F, 2.7F).clientTrackingRange(8).build("creaking"));
    public static final RegistryObject<Item> CREAKING_SPAWN_EGG = ModItems.ITEMS.register("creaking_spawn_egg",
            () -> new ForgeSpawnEggItem(CREAKING, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    private static final DeferredRegister<SensorType<?>> SENSORS = DeferredRegister.create(ForgeRegistries.SENSOR_TYPES, OneTwentyOneMod.MOD_ID);
    public static final RegistryObject<SensorType<PlayersInFollowRangeSensor>> PLAYERS_IN_FOLLOW_RANGE = SENSORS.register("players_in_follow_range",
            () -> new SensorType<>(PlayersInFollowRangeSensor::new));

    // --- world --------------------------------------------------------------------------------------------------

    private static final DeferredRegister<TreeDecoratorType<?>> DECORATORS = DeferredRegister.create(ForgeRegistries.TREE_DECORATOR_TYPES, OneTwentyOneMod.MOD_ID);
    public static final RegistryObject<TreeDecoratorType<CreakingHeartDecorator>> CREAKING_HEART_DECORATOR = DECORATORS.register("creaking_heart",
            () -> new TreeDecoratorType<>(CreakingHeartDecorator.CODEC));
    public static final RegistryObject<TreeDecoratorType<PaleMossDecorator>> PALE_MOSS_DECORATOR = DECORATORS.register("pale_moss",
            () -> new TreeDecoratorType<>(PaleMossDecorator.CODEC));

    private PaleGarden() {
    }

    public static boolean isEnabled() {
        return BackportCapabilities.isFeatureEnabled(FEATURE);
    }

    // --- properties ---------------------------------------------------------------------------------------------

    private static AbstractBlock.Properties planks() {
        return AbstractBlock.Properties.of(Material.WOOD, MaterialColor.QUARTZ).strength(2.0F, 3.0F).sound(SoundType.WOOD);
    }

    private static AbstractBlock.Properties log(MaterialColor top, MaterialColor side) {
        return AbstractBlock.Properties.of(Material.WOOD, state -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? top : side).strength(2.0F).sound(SoundType.WOOD);
    }

    private static AbstractBlock.Properties sign() {
        return AbstractBlock.Properties.of(Material.WOOD, MaterialColor.QUARTZ).noCollission().strength(1.0F);
    }

    private static AbstractBlock.Properties moss() {
        return AbstractBlock.Properties.of(MOSS);
    }

    private static AbstractBlock.Properties flower(MaterialColor color) {
        return AbstractBlock.Properties.of(Material.PLANT, color).noCollission().instabreak().sound(SoundType.GRASS).randomTicks();
    }

    private static AbstractBlock.Properties pot() {
        return AbstractBlock.Properties.of(Material.DECORATION).instabreak().noOcclusion();
    }

    private static AbstractBlock.Properties bricks() {
        return AbstractBlock.Properties.of(Material.STONE, MaterialColor.TERRACOTTA_ORANGE).requiresCorrectToolForDrops()
                .sound(ModSounds.RESIN_BRICKS_TYPE).strength(1.5F, 6.0F);
    }

    private static RegistryObject<Block> blockOnly(String name, Supplier<Block> block) {
        return ModBlocks.BLOCKS.register(name, block);
    }

    private static RegistryObject<Block> block(String name, Supplier<Block> supplier) {
        RegistryObject<Block> block = blockOnly(name, supplier);
        ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }

    private static RegistryObject<Item> boat(String name, Supplier<? extends EntityType<? extends BoatEntity>> type) {
        return ModItems.ITEMS.register(name, () -> new PaleOakBoatItem(type, new Item.Properties().stacksTo(1)));
    }

    // --- setup --------------------------------------------------------------------------------------------------

    public static void register(IEventBus modEventBus) {
        SENSORS.register(modEventBus);
        DECORATORS.register(modEventBus);
        BIOMES.register("pale_garden", PaleGardenBiome::create);
        BIOMES.register(modEventBus);
    }

    public static void setup() {
        PaleGardenBiome.addToOverworld();
        addBlocks(TileEntityType.SIGN, PALE_OAK_SIGN.get(), PALE_OAK_WALL_SIGN.get());
        ((PaleOakBoatItem) PALE_OAK_BOAT.get()).registerDispenser();
        ((PaleOakBoatItem) PALE_OAK_CHEST_BOAT.get()).registerDispenser();
        FlowerPotBlock pot = (FlowerPotBlock) Blocks.FLOWER_POT;
        pot.addPlant(PALE_OAK_SAPLING.getId(), POTTED_PALE_OAK_SAPLING);
        pot.addPlant(OPEN_EYEBLOSSOM.getId(), POTTED_OPEN_EYEBLOSSOM);
        pot.addPlant(CLOSED_EYEBLOSSOM.getId(), POTTED_CLOSED_EYEBLOSSOM);
        flammable(5, 20, PALE_OAK_PLANKS, PALE_OAK_SLAB, PALE_OAK_FENCE_GATE, PALE_OAK_FENCE, PALE_OAK_STAIRS);
        flammable(5, 5, PALE_OAK_LOG, STRIPPED_PALE_OAK_LOG, PALE_OAK_WOOD, STRIPPED_PALE_OAK_WOOD);
        flammable(30, 60, PALE_OAK_LEAVES);
        flammable(5, 100, PALE_MOSS_BLOCK, PALE_MOSS_CARPET, PALE_HANGING_MOSS);
        flammable(60, 100, OPEN_EYEBLOSSOM, CLOSED_EYEBLOSSOM);
        compost(0.3F, PALE_OAK_LEAVES, PALE_OAK_SAPLING, PALE_MOSS_CARPET, PALE_HANGING_MOSS);
        compost(0.65F, OPEN_EYEBLOSSOM, CLOSED_EYEBLOSSOM, PALE_MOSS_BLOCK);
    }

    public static void addBlocks(TileEntityType<?> type, Block... blocks) {
        Set<Block> valid = new HashSet<>(((BlockEntityTypeAccessor) type).getValidBlocks());
        valid.addAll(J8.listOf(blocks));
        ((BlockEntityTypeAccessor) type).setValidBlocks(valid);
    }

    @SafeVarargs
    public static void flammable(int catches, int burns, RegistryObject<Block>... blocks) {
        for (RegistryObject<Block> block : blocks) {
            ((FireBlockInvoker) (FireBlock) Blocks.FIRE).callSetFlammable(block.get(), catches, burns);
        }
    }

    @SafeVarargs
    public static void compost(float chance, RegistryObject<Block>... blocks) {
        for (RegistryObject<Block> block : blocks) {
            ComposterBlock.COMPOSTABLES.put(block.get().asItem(), chance);
        }
    }

    public static List<IItemProvider> creativeItems() {
        return J8.listOf(PALE_OAK_LOG.get(), PALE_OAK_WOOD.get(), STRIPPED_PALE_OAK_LOG.get(), STRIPPED_PALE_OAK_WOOD.get(), PALE_OAK_PLANKS.get(), PALE_OAK_STAIRS.get(),
                PALE_OAK_SLAB.get(), PALE_OAK_FENCE.get(), PALE_OAK_FENCE_GATE.get(), PALE_OAK_DOOR.get(), PALE_OAK_TRAPDOOR.get(), PALE_OAK_PRESSURE_PLATE.get(),
                PALE_OAK_BUTTON.get(), PALE_OAK_SIGN_ITEM.get(), PALE_OAK_HANGING_SIGN_ITEM.get(), PALE_OAK_BOAT.get(), PALE_OAK_CHEST_BOAT.get(), PALE_OAK_LEAVES.get(),
                PALE_OAK_SAPLING.get(), PALE_MOSS_BLOCK.get(), PALE_MOSS_CARPET.get(), PALE_HANGING_MOSS.get(), OPEN_EYEBLOSSOM.get(), CLOSED_EYEBLOSSOM.get(),
                CREAKING_HEART.get(), RESIN_CLUMP.get(), RESIN_BLOCK.get(), RESIN_BRICK.get(), RESIN_BRICKS.get(), RESIN_BRICK_STAIRS.get(), RESIN_BRICK_SLAB.get(),
                RESIN_BRICK_WALL.get(), CHISELED_RESIN_BRICKS.get(), CREAKING_SPAWN_EGG.get());
    }
}
