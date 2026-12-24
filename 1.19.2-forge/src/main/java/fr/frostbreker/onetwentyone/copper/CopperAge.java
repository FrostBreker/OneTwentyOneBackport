package fr.frostbreker.onetwentyone.copper;

import com.google.common.collect.ImmutableList;
import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.init.ModBlockEntities;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mixin.BlockEntityTypeAccessor;
import fr.frostbreker.onetwentyone.mixin.FireBlockInvoker;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.HorseArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.common.TierSortingRegistry;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.GameData;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/** Everything of 1.21.9: the copper golem and its chests, the copper blocks, tools and armor, and the shelves. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class CopperAge {
    public static final String FEATURE = "onetwentyone:copper_age";

    public static final TagKey<Block> COPPER_CHESTS = BlockTags.create(OneTwentyOneMod.id("copper_chests"));
    public static final TagKey<Item> SHEARABLE_FROM_GOLEM = ItemTags.create(OneTwentyOneMod.id("shearable_from_copper_golem"));
    public static final TagKey<EntityType<?>> GIFT_CANDIDATES = TagKey.create(Registry.ENTITY_TYPE_REGISTRY, OneTwentyOneMod.id("candidate_for_iron_golem_gift"));

    // ---- blocks ----

    public static final CopperFamily BARS = new CopperFamily("copper_bars", age -> BlockBehaviour.Properties.of(Material.METAL).requiresCorrectToolForDrops().strength(5.0F, 6.0F)
            .sound(SoundType.COPPER).noOcclusion(), AgingBarsBlock::new, WaxedBars::new);
    public static final CopperFamily CHAINS = new CopperFamily("copper_chain", age -> BlockBehaviour.Properties.of(Material.METAL).requiresCorrectToolForDrops()
            .strength(5.0F, 6.0F).sound(SoundType.CHAIN).noOcclusion(), AgingChainBlock::new, ChainBlock::new);
    public static final CopperFamily LANTERNS = new CopperFamily("copper_lantern", age -> BlockBehaviour.Properties.of(Material.METAL, MaterialColor.METAL).strength(3.5F)
            .sound(SoundType.LANTERN).lightLevel(state -> 15).noOcclusion(), AgingLanternBlock::new, LanternBlock::new);
    public static final CopperFamily RODS = new CopperFamily("lightning_rod", () -> Blocks.LIGHTNING_ROD,
            age -> BlockBehaviour.Properties.copy(Blocks.LIGHTNING_ROD).color(age == WeatherState.UNAFFECTED ? MaterialColor.COLOR_ORANGE : CopperFamily.colorOf(age)),
            AgingRodBlock::new, (age, properties) -> new LightningRodBlock(properties), BlockItem::new);
    public static final CopperFamily CHESTS = new CopperFamily("copper_chest", null, age -> BlockBehaviour.Properties.of(Material.METAL, CopperFamily.colorOf(age)).strength(3.0F, 6.0F)
            .sound(SoundType.COPPER).requiresCorrectToolForDrops(), AgingCopperChestBlock::new, CopperChestBlock::new, ModelBlockItem::new);
    public static final CopperFamily STATUES = new CopperFamily("copper_golem_statue", null, age -> BlockBehaviour.Properties.of(Material.METAL, CopperFamily.colorOf(age))
            .strength(3.0F, 6.0F).sound(ModSounds.COPPER_GOLEM_STATUE_TYPE).noOcclusion(),
            AgingStatueBlock::new, CopperStatueBlock::new, ModelBlockItem::new);
    public static final RegistryObject<Block> TORCH = ModBlocks.BLOCKS.register("copper_torch", () -> new CopperTorchBlock(torch()));
    public static final RegistryObject<Block> WALL_TORCH = ModBlocks.BLOCKS.register("copper_wall_torch", () -> new CopperWallTorchBlock(torch().lootFrom(TORCH)));
    public static final RegistryObject<Item> TORCH_ITEM = ModItems.ITEMS.register("copper_torch",
            () -> new StandingAndWallBlockItem(TORCH.get(), WALL_TORCH.get(), new Item.Properties()));
    public static final Map<String, RegistryObject<Block>> SHELVES = new LinkedHashMap<>();

    static {
        shelf("oak", Blocks.OAK_PLANKS::defaultMaterialColor);
        shelf("spruce", Blocks.SPRUCE_LOG::defaultMaterialColor);
        shelf("birch", Blocks.BIRCH_PLANKS::defaultMaterialColor);
        shelf("jungle", Blocks.JUNGLE_PLANKS::defaultMaterialColor);
        shelf("acacia", Blocks.ACACIA_PLANKS::defaultMaterialColor);
        shelf("dark_oak", Blocks.DARK_OAK_PLANKS::defaultMaterialColor);
        shelf("mangrove", Blocks.MANGROVE_PLANKS::defaultMaterialColor);
        shelf("cherry", () -> MaterialColor.TERRACOTTA_WHITE);
        shelf("pale_oak", () -> MaterialColor.QUARTZ);
        shelf("bamboo", () -> MaterialColor.COLOR_YELLOW);
        shelf("crimson", Blocks.CRIMSON_PLANKS::defaultMaterialColor);
        shelf("warped", Blocks.WARPED_PLANKS::defaultMaterialColor);
    }

    public static final RegistryObject<BlockEntityType<CopperStatueBlockEntity>> STATUE_ENTITY = ModBlockEntities.BLOCK_ENTITIES.register("copper_golem_statue",
            () -> BlockEntityType.Builder.of(CopperStatueBlockEntity::new, STATUES.all().toArray(new Block[0])).build(null));
    public static final RegistryObject<BlockEntityType<ShelfBlockEntity>> SHELF_ENTITY = ModBlockEntities.BLOCK_ENTITIES.register("shelf",
            () -> BlockEntityType.Builder.of(ShelfBlockEntity::new, SHELVES.values().stream().map(RegistryObject::get).toArray(Block[]::new)).build(null));

    // ---- items ----

    public static final Tier TIER = new ForgeTier(1, 190, 5.0F, 1.0F, 13, BlockTags.create(OneTwentyOneMod.id("needs_copper_tool")), () -> Ingredient.of(Items.COPPER_INGOT));
    public static final RegistryObject<Item> SWORD = item("copper_sword", () -> new SwordItem(TIER, 3, -2.4F, new Item.Properties()));
    public static final RegistryObject<Item> SHOVEL = item("copper_shovel", () -> new ShovelItem(TIER, 1.5F, -3.0F, new Item.Properties()));
    public static final RegistryObject<Item> PICKAXE = item("copper_pickaxe", () -> new PickaxeItem(TIER, 1, -2.8F, new Item.Properties()));
    public static final RegistryObject<Item> AXE = item("copper_axe", () -> new AxeItem(TIER, 7.0F, -3.2F, new Item.Properties()));
    public static final RegistryObject<Item> HOE = item("copper_hoe", () -> new HoeItem(TIER, -1, -2.0F, new Item.Properties()));
    public static final RegistryObject<Item> HELMET = armor("copper_helmet", EquipmentSlot.HEAD);
    public static final RegistryObject<Item> CHESTPLATE = armor("copper_chestplate", EquipmentSlot.CHEST);
    public static final RegistryObject<Item> LEGGINGS = armor("copper_leggings", EquipmentSlot.LEGS);
    public static final RegistryObject<Item> BOOTS = armor("copper_boots", EquipmentSlot.FEET);
    public static final RegistryObject<Item> HORSE_ARMOR = item("copper_horse_armor",
            () -> new HorseArmorItem(4, OneTwentyOneMod.id("textures/entity/horse/armor/horse_armor_copper.png"), new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> NUGGET = item("copper_nugget", () -> new Item(new Item.Properties()));

    public static final RegistryObject<EntityType<CopperGolem>> COPPER_GOLEM = ModEntities.ENTITIES.register("copper_golem",
            () -> EntityType.Builder.of(CopperGolem::new, MobCategory.MISC).sized(0.49F, 0.98F).clientTrackingRange(10).build("copper_golem"));
    public static final RegistryObject<Item> COPPER_GOLEM_SPAWN_EGG = item("copper_golem_spawn_egg",
            () -> new ForgeSpawnEggItem(COPPER_GOLEM, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));

    private CopperAge() {
    }

    public static boolean isEnabled() {
        return BackportCapabilities.isFeatureEnabled(FEATURE);
    }

    private static BlockBehaviour.Properties torch() {
        return BlockBehaviour.Properties.of(Material.DECORATION).noCollission().instabreak().lightLevel(state -> 14).sound(SoundType.WOOD);
    }

    private static void shelf(String wood, Supplier<MaterialColor> color) {
        String name = wood + "_shelf";
        boolean burns = !wood.equals("crimson") && !wood.equals("warped");
        RegistryObject<Block> block = ModBlocks.BLOCKS.register(name, () -> new ShelfBlock(BlockBehaviour.Properties.of(burns ? Material.WOOD : Material.NETHER_WOOD, color.get()).sound(ModSounds.SHELF_TYPE).strength(2.0F, 3.0F)));
        ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()) {
            @Override
            public int getBurnTime(ItemStack stack, @Nullable RecipeType<?> type) {
                return burns ? 300 : 0;
            }
        });
        SHELVES.put(wood, block);
    }

    private static RegistryObject<Item> item(String name, Supplier<Item> made) {
        return ModItems.ITEMS.register(name, made);
    }

    private static RegistryObject<Item> armor(String name, EquipmentSlot type) {
        return item(name, () -> new ArmorItem(CopperArmor.COPPER, type, new Item.Properties()));
    }

    /** Loads this class, and its objects with it, before the registries are filled. */
    public static void register() {
        TierSortingRegistry.registerTier(TIER, OneTwentyOneMod.id("copper"), List.of(Tiers.STONE), List.of(Tiers.IRON));
    }

    public static void setup() {
        for (CopperFamily family : List.of(BARS, CHAINS, LANTERNS, RODS, CHESTS, STATUES)) {
            family.link();
        }
        Set<Block> chests = new HashSet<>(((BlockEntityTypeAccessor) BlockEntityType.CHEST).getValidBlocks());
        chests.addAll(CHESTS.all());
        ((BlockEntityTypeAccessor) BlockEntityType.CHEST).setValidBlocks(chests);
        SHELVES.forEach((wood, block) -> {
            if (!wood.equals("crimson") && !wood.equals("warped")) {
                ((FireBlockInvoker) (FireBlock) Blocks.FIRE).callSetFlammable(block.get(), 30, 20);
            }
        });
        Registry.POINT_OF_INTEREST_TYPE.getHolder(PoiTypes.LIGHTNING_ROD).ifPresent(rod -> RODS.all().forEach(block -> {
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                GameData.getBlockStatePointOfInterestTypeMap().put(state, rod.get());
            }
        }));
    }

    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(COPPER_GOLEM.get(), CopperGolem.createAttributes().build());
    }

    public static List<ItemLike> creativeItems() {
        List<ItemLike> items = new ArrayList<>(BARS.all());
        items.addAll(CHAINS.all());
        items.addAll(LANTERNS.all());
        items.add(TORCH_ITEM.get());
        items.addAll(RODS.all().subList(1, 8));
        items.addAll(CHESTS.all());
        items.addAll(STATUES.all());
        SHELVES.forEach((wood, shelf) -> {
            // Those two woods are in OneTwenty Backport.
            if (ModList.get().isLoaded("onetwenty") || !wood.equals("cherry") && !wood.equals("bamboo")) {
                items.add(shelf.get());
            }
        });
        items.addAll(ImmutableList.of(NUGGET.get(), SWORD.get(), SHOVEL.get(), PICKAXE.get(), AXE.get(), HOE.get(), HELMET.get(), CHESTPLATE.get(), LEGGINGS.get(), BOOTS.get(),
                HORSE_ARMOR.get(), COPPER_GOLEM_SPAWN_EGG.get()));
        return items;
    }

    // ---- golem made by hand ----

    /** The age of a full copper block, waxed or not, or null for any other block. */
    @Nullable
    private static WeatherState ageOf(Block block) {
        if (block == Blocks.COPPER_BLOCK || block == Blocks.WAXED_COPPER_BLOCK) {
            return WeatherState.UNAFFECTED;
        }
        if (block == Blocks.EXPOSED_COPPER || block == Blocks.WAXED_EXPOSED_COPPER) {
            return WeatherState.EXPOSED;
        }
        if (block == Blocks.WEATHERED_COPPER || block == Blocks.WAXED_WEATHERED_COPPER) {
            return WeatherState.WEATHERED;
        }
        return block == Blocks.OXIDIZED_COPPER || block == Blocks.WAXED_OXIDIZED_COPPER ? WeatherState.OXIDIZED : null;
    }

    public static boolean canBuildGolem(LevelReader level, BlockPos pumpkin) {
        return BackportCapabilities.isFeatureEnabled(FEATURE) && ageOf(level.getBlockState(pumpkin.below()).getBlock()) != null;
    }

    /** A pumpkin on a copper block: the golem takes the place of the pumpkin and a copper chest the place of the block. */
    public static void buildGolem(Level level, BlockPos pumpkin) {
        BlockState head = level.getBlockState(pumpkin);
        BlockPos body = pumpkin.below();
        BlockState copper = level.getBlockState(body);
        WeatherState age = ageOf(copper.getBlock());
        if (age == null || !(head.getBlock() instanceof CarvedPumpkinBlock) || !BackportCapabilities.isFeatureEnabled(FEATURE)) {
            return;
        }
        CopperGolem golem = COPPER_GOLEM.get().create(level);
        if (golem == null) {
            return;
        }
        level.setBlock(pumpkin, Blocks.AIR.defaultBlockState(), 2);
        level.levelEvent(2001, pumpkin, Block.getId(head));
        level.setBlock(body, Blocks.AIR.defaultBlockState(), 2);
        level.levelEvent(2001, body, Block.getId(copper));
        golem.moveTo(pumpkin.getX() + 0.5D, pumpkin.getY() + 0.05D, pumpkin.getZ() + 0.5D, 0.0F, 0.0F);
        level.addFreshEntity(golem);
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, golem.getBoundingBox().inflate(5.0D))) {
            CriteriaTriggers.SUMMONED_ENTITY.trigger(player, golem);
        }
        level.blockUpdated(pumpkin, Blocks.AIR);
        level.blockUpdated(body, Blocks.AIR);
        level.setBlock(body, ((CopperChestBlock) CHESTS.aging(age)).stateInPlace(level, body, head.getValue(CarvedPumpkinBlock.FACING)), 2);
        golem.setAge(age);
        golem.playSpawnSound();
    }

    // ---- equipment of the monsters ----

    /** Later versions put copper between leather and gold in the armor that monsters wear. */
    @Nullable
    public static Item armorFor(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> HELMET.get();
            case CHEST -> CHESTPLATE.get();
            case LEGS -> LEGGINGS.get();
            case FEET -> BOOTS.get();
            default -> null;
        };
    }

    /** The constructor of the vanilla block is not public. */
    private static final class WaxedBars extends IronBarsBlock {
        private WaxedBars(Properties properties) {
            super(properties);
        }
    }
}
