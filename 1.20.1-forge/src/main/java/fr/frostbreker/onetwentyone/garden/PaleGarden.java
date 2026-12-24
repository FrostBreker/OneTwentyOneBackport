package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.garden.worldgen.CreakingHeartDecorator;
import fr.frostbreker.onetwentyone.garden.worldgen.PaleMossDecorator;
import fr.frostbreker.onetwentyone.garden.worldgen.PlantFeature;
import fr.frostbreker.onetwentyone.init.ModBlockEntities;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mixin.BlockEntityTypeAccessor;
import fr.frostbreker.onetwentyone.mixin.FireBlockInvoker;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SignItem;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

/** Everything of the pale garden of 1.21.4: wood, moss, resin, flowers, the creaking and its heart, the biome. */
public final class PaleGarden {
    public static final String FEATURE = "onetwentyone:pale_garden";
    public static final ResourceKey<Biome> BIOME = ResourceKey.create(Registries.BIOME, OneTwentyOneMod.id("pale_garden"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> PALE_OAK_BONEMEAL = tree("pale_oak_bonemeal");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PALE_MOSS_PATCH = tree("pale_moss_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PALE_MOSS_PATCH_BONEMEAL = tree("pale_moss_patch_bonemeal");

    // --- wood ---------------------------------------------------------------------------------------------------

    public static final WoodType WOOD_TYPE = WoodType.register(new WoodType("onetwentyone:pale_oak", BlockSetType.DARK_OAK));
    public static final RegistryObject<Block> PALE_OAK_PLANKS = block("pale_oak_planks", () -> new Block(planks()));
    public static final RegistryObject<Block> STRIPPED_PALE_OAK_LOG = block("stripped_pale_oak_log", () -> new PaleOakLogBlock(null, log(MapColor.QUARTZ, MapColor.QUARTZ)));
    public static final RegistryObject<Block> PALE_OAK_LOG = block("pale_oak_log", () -> new PaleOakLogBlock(STRIPPED_PALE_OAK_LOG, log(MapColor.QUARTZ, MapColor.STONE)));
    public static final RegistryObject<Block> STRIPPED_PALE_OAK_WOOD = block("stripped_pale_oak_wood", () -> new PaleOakLogBlock(null, log(MapColor.QUARTZ, MapColor.QUARTZ)));
    public static final RegistryObject<Block> PALE_OAK_WOOD = block("pale_oak_wood", () -> new PaleOakLogBlock(STRIPPED_PALE_OAK_WOOD, log(MapColor.STONE, MapColor.STONE)));
    public static final RegistryObject<Block> PALE_OAK_STAIRS = block("pale_oak_stairs", () -> new StairBlock(() -> PALE_OAK_PLANKS.get().defaultBlockState(), planks()));
    public static final RegistryObject<Block> PALE_OAK_SLAB = block("pale_oak_slab", () -> new SlabBlock(planks()));
    public static final RegistryObject<Block> PALE_OAK_FENCE = block("pale_oak_fence", () -> new FenceBlock(planks()));
    public static final RegistryObject<Block> PALE_OAK_FENCE_GATE = block("pale_oak_fence_gate", () -> new FenceGateBlock(planks().forceSolidOn(), WOOD_TYPE));
    public static final RegistryObject<Block> PALE_OAK_DOOR = block("pale_oak_door", () -> new DoorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ)
            .instrument(NoteBlockInstrument.BASS).strength(3.0F).noOcclusion().ignitedByLava().pushReaction(PushReaction.DESTROY), BlockSetType.DARK_OAK));
    public static final RegistryObject<Block> PALE_OAK_TRAPDOOR = block("pale_oak_trapdoor", () -> new TrapDoorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ)
            .instrument(NoteBlockInstrument.BASS).strength(3.0F).noOcclusion().isValidSpawn((state, level, pos, type) -> false).ignitedByLava(), BlockSetType.DARK_OAK));
    public static final RegistryObject<Block> PALE_OAK_PRESSURE_PLATE = block("pale_oak_pressure_plate", () -> new PressurePlateBlock(PressurePlateBlock.Sensitivity.EVERYTHING,
            BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollission().strength(0.5F).ignitedByLava()
                    .pushReaction(PushReaction.DESTROY), BlockSetType.DARK_OAK));
    public static final RegistryObject<Block> PALE_OAK_BUTTON = block("pale_oak_button", () -> new ButtonBlock(BlockBehaviour.Properties.of().noCollission().strength(0.5F)
            .pushReaction(PushReaction.DESTROY), BlockSetType.DARK_OAK, 30, true));
    public static final RegistryObject<Block> PALE_OAK_SIGN = blockOnly("pale_oak_sign", () -> new StandingSignBlock(sign(), WOOD_TYPE));
    public static final RegistryObject<Block> PALE_OAK_WALL_SIGN = blockOnly("pale_oak_wall_sign", () -> new WallSignBlock(sign().lootFrom(PALE_OAK_SIGN), WOOD_TYPE));
    public static final RegistryObject<Block> PALE_OAK_HANGING_SIGN = blockOnly("pale_oak_hanging_sign", () -> new CeilingHangingSignBlock(sign(), WOOD_TYPE));
    public static final RegistryObject<Block> PALE_OAK_WALL_HANGING_SIGN = blockOnly("pale_oak_wall_hanging_sign",
            () -> new WallHangingSignBlock(sign().lootFrom(PALE_OAK_HANGING_SIGN), WOOD_TYPE));
    public static final RegistryObject<Block> PALE_OAK_LEAVES = block("pale_oak_leaves", () -> new PaleOakLeavesBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LEAVES).mapColor(MapColor.METAL)));
    public static final RegistryObject<Block> PALE_OAK_SAPLING = block("pale_oak_sapling", () -> new SaplingBlock(new PaleOakTreeGrower(),
            BlockBehaviour.Properties.copy(Blocks.OAK_SAPLING).mapColor(MapColor.METAL)));

    public static final RegistryObject<Item> PALE_OAK_SIGN_ITEM = ModItems.ITEMS.register("pale_oak_sign",
            () -> new SignItem(new Item.Properties().stacksTo(16), PALE_OAK_SIGN.get(), PALE_OAK_WALL_SIGN.get()));
    public static final RegistryObject<Item> PALE_OAK_HANGING_SIGN_ITEM = ModItems.ITEMS.register("pale_oak_hanging_sign",
            () -> new HangingSignItem(PALE_OAK_HANGING_SIGN.get(), PALE_OAK_WALL_HANGING_SIGN.get(), new Item.Properties().stacksTo(16)));
    public static final RegistryObject<EntityType<PaleOakBoat>> PALE_OAK_BOAT_ENTITY = ModEntities.ENTITIES.register("pale_oak_boat",
            () -> EntityType.Builder.<PaleOakBoat>of(PaleOakBoat::new, MobCategory.MISC).sized(1.375F, 0.5625F).clientTrackingRange(10).build("pale_oak_boat"));
    public static final RegistryObject<EntityType<PaleOakChestBoat>> PALE_OAK_CHEST_BOAT_ENTITY = ModEntities.ENTITIES.register("pale_oak_chest_boat",
            () -> EntityType.Builder.<PaleOakChestBoat>of(PaleOakChestBoat::new, MobCategory.MISC).sized(1.375F, 0.5625F).clientTrackingRange(10).build("pale_oak_chest_boat"));
    public static final RegistryObject<Item> PALE_OAK_BOAT = boat("pale_oak_boat", PALE_OAK_BOAT_ENTITY);
    public static final RegistryObject<Item> PALE_OAK_CHEST_BOAT = boat("pale_oak_chest_boat", PALE_OAK_CHEST_BOAT_ENTITY);

    // --- plants -------------------------------------------------------------------------------------------------

    public static final RegistryObject<Block> PALE_MOSS_BLOCK = block("pale_moss_block", () -> new PaleMossBlock(moss().strength(0.1F).sound(SoundType.MOSS)));
    public static final RegistryObject<Block> PALE_MOSS_CARPET = block("pale_moss_carpet", () -> new MossyCarpetBlock(moss().strength(0.1F).sound(SoundType.MOSS_CARPET).noOcclusion()));
    public static final RegistryObject<Block> PALE_HANGING_MOSS = block("pale_hanging_moss", () -> new HangingMossBlock(moss().noCollission().sound(SoundType.MOSS_CARPET)));
    public static final RegistryObject<Block> OPEN_EYEBLOSSOM = block("open_eyeblossom", () -> new EyeblossomBlock(true, flower(MapColor.COLOR_ORANGE)));
    public static final RegistryObject<Block> CLOSED_EYEBLOSSOM = block("closed_eyeblossom", () -> new EyeblossomBlock(false, flower(MapColor.METAL)));
    public static final RegistryObject<Block> POTTED_PALE_OAK_SAPLING = blockOnly("potted_pale_oak_sapling",
            () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, PALE_OAK_SAPLING, pot()));
    public static final RegistryObject<Block> POTTED_OPEN_EYEBLOSSOM = blockOnly("potted_open_eyeblossom", () -> new PottedEyeblossomBlock(true, OPEN_EYEBLOSSOM, pot().randomTicks()));
    public static final RegistryObject<Block> POTTED_CLOSED_EYEBLOSSOM = blockOnly("potted_closed_eyeblossom", () -> new PottedEyeblossomBlock(false, CLOSED_EYEBLOSSOM, pot().randomTicks()));

    // --- resin --------------------------------------------------------------------------------------------------

    public static final RegistryObject<Block> CREAKING_HEART = block("creaking_heart", () -> new CreakingHeartBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE)
            .instrument(NoteBlockInstrument.BASEDRUM).strength(10.0F).sound(ModSounds.CREAKING_HEART_TYPE)));
    public static final RegistryObject<Block> RESIN_CLUMP = block("resin_clump", () -> new ResinClumpBlock(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE)
            .replaceable().noCollission().sound(ModSounds.RESIN_TYPE).ignitedByLava().pushReaction(PushReaction.DESTROY)));
    public static final RegistryObject<Block> RESIN_BLOCK = block("resin_block", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE)
            .instrument(NoteBlockInstrument.BASEDRUM).sound(ModSounds.RESIN_TYPE)));
    public static final RegistryObject<Block> RESIN_BRICKS = block("resin_bricks", () -> new Block(bricks()));
    public static final RegistryObject<Block> RESIN_BRICK_STAIRS = block("resin_brick_stairs", () -> new StairBlock(() -> RESIN_BRICKS.get().defaultBlockState(), bricks()));
    public static final RegistryObject<Block> RESIN_BRICK_SLAB = block("resin_brick_slab", () -> new SlabBlock(bricks()));
    public static final RegistryObject<Block> RESIN_BRICK_WALL = block("resin_brick_wall", () -> new WallBlock(bricks().forceSolidOn()));
    public static final RegistryObject<Block> CHISELED_RESIN_BRICKS = block("chiseled_resin_bricks", () -> new Block(bricks()));
    public static final RegistryObject<Item> RESIN_BRICK = ModItems.ITEMS.register("resin_brick", () -> new Item(new Item.Properties()));
    public static final RegistryObject<BlockEntityType<CreakingHeartBlockEntity>> CREAKING_HEART_ENTITY = ModBlockEntities.BLOCK_ENTITIES.register("creaking_heart",
            () -> BlockEntityType.Builder.of(CreakingHeartBlockEntity::new, CREAKING_HEART.get()).build(null));

    // --- creaking -----------------------------------------------------------------------------------------------

    public static final RegistryObject<EntityType<Creaking>> CREAKING = ModEntities.ENTITIES.register("creaking",
            () -> EntityType.Builder.of(Creaking::new, MobCategory.MONSTER).sized(0.9F, 2.7F).clientTrackingRange(8).build("creaking"));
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
    private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, OneTwentyOneMod.MOD_ID);
    public static final RegistryObject<Feature<SimpleBlockConfiguration>> PLANT = FEATURES.register("plant", () -> new PlantFeature(SimpleBlockConfiguration.CODEC));

    private PaleGarden() {
    }

    public static boolean isEnabled() {
        return BackportCapabilities.isFeatureEnabled(FEATURE);
    }

    // --- properties ---------------------------------------------------------------------------------------------

    private static ResourceKey<ConfiguredFeature<?, ?>> tree(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, OneTwentyOneMod.id(name));
    }

    private static BlockBehaviour.Properties planks() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(SoundType.WOOD).ignitedByLava();
    }

    private static BlockBehaviour.Properties log(MapColor top, MapColor side) {
        return BlockBehaviour.Properties.of().mapColor(state -> state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? top : side)
                .instrument(NoteBlockInstrument.BASS).strength(2.0F).sound(SoundType.WOOD).ignitedByLava();
    }

    private static BlockBehaviour.Properties sign() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).forceSolidOn().instrument(NoteBlockInstrument.BASS).noCollission().strength(1.0F).ignitedByLava();
    }

    private static BlockBehaviour.Properties moss() {
        return BlockBehaviour.Properties.of().ignitedByLava().mapColor(MapColor.COLOR_LIGHT_GRAY).pushReaction(PushReaction.DESTROY);
    }

    private static BlockBehaviour.Properties flower(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).noCollission().instabreak().sound(SoundType.GRASS).offsetType(BlockBehaviour.OffsetType.XZ)
                .pushReaction(PushReaction.DESTROY).randomTicks();
    }

    private static BlockBehaviour.Properties pot() {
        return BlockBehaviour.Properties.of().instabreak().noOcclusion().pushReaction(PushReaction.DESTROY);
    }

    private static BlockBehaviour.Properties bricks() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()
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

    private static RegistryObject<Item> boat(String name, Supplier<? extends EntityType<? extends Boat>> type) {
        return ModItems.ITEMS.register(name, () -> new PaleOakBoatItem(type, new Item.Properties().stacksTo(1)));
    }

    // --- setup --------------------------------------------------------------------------------------------------

    public static void register(IEventBus modEventBus) {
        SENSORS.register(modEventBus);
        DECORATORS.register(modEventBus);
        FEATURES.register(modEventBus);
    }

    public static void setup() {
        addBlocks(BlockEntityType.SIGN, PALE_OAK_SIGN.get(), PALE_OAK_WALL_SIGN.get());
        addBlocks(BlockEntityType.HANGING_SIGN, PALE_OAK_HANGING_SIGN.get(), PALE_OAK_WALL_HANGING_SIGN.get());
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

    public static void addBlocks(BlockEntityType<?> type, Block... blocks) {
        Set<Block> valid = new HashSet<>(((BlockEntityTypeAccessor) type).getValidBlocks());
        valid.addAll(List.of(blocks));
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

    public static List<ItemLike> creativeItems() {
        return List.of(PALE_OAK_LOG.get(), PALE_OAK_WOOD.get(), STRIPPED_PALE_OAK_LOG.get(), STRIPPED_PALE_OAK_WOOD.get(), PALE_OAK_PLANKS.get(), PALE_OAK_STAIRS.get(),
                PALE_OAK_SLAB.get(), PALE_OAK_FENCE.get(), PALE_OAK_FENCE_GATE.get(), PALE_OAK_DOOR.get(), PALE_OAK_TRAPDOOR.get(), PALE_OAK_PRESSURE_PLATE.get(),
                PALE_OAK_BUTTON.get(), PALE_OAK_SIGN_ITEM.get(), PALE_OAK_HANGING_SIGN_ITEM.get(), PALE_OAK_BOAT.get(), PALE_OAK_CHEST_BOAT.get(), PALE_OAK_LEAVES.get(),
                PALE_OAK_SAPLING.get(), PALE_MOSS_BLOCK.get(), PALE_MOSS_CARPET.get(), PALE_HANGING_MOSS.get(), OPEN_EYEBLOSSOM.get(), CLOSED_EYEBLOSSOM.get(),
                CREAKING_HEART.get(), RESIN_CLUMP.get(), RESIN_BLOCK.get(), RESIN_BRICK.get(), RESIN_BRICKS.get(), RESIN_BRICK_STAIRS.get(), RESIN_BRICK_SLAB.get(),
                RESIN_BRICK_WALL.get(), CHISELED_RESIN_BRICKS.get(), CREAKING_SPAWN_EGG.get());
    }
}
