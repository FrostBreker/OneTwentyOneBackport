package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.block.CopperWeatheringHelper;
import com.google.common.collect.ImmutableList;
import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.common.block.LaterItemBlock;
import fr.frostbreker.onetwentyone.common.block.ModPane;
import fr.frostbreker.onetwentyone.common.compat.EntityType;
import fr.frostbreker.onetwentyone.common.compat.ItemProps;
import fr.frostbreker.onetwentyone.common.compat.J8;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.common.compat.RegistryObject;
import fr.frostbreker.onetwentyone.common.compat.Tag;
import fr.frostbreker.onetwentyone.common.item.ModHorseArmor;
import fr.frostbreker.onetwentyone.common.item.ModItem;
import fr.frostbreker.onetwentyone.common.item.ModSpawnEgg;
import fr.frostbreker.onetwentyone.compat.Cliffs;
import fr.frostbreker.onetwentyone.compat.CliffsCopper;
import fr.frostbreker.onetwentyone.compat.Nether;
import fr.frostbreker.onetwentyone.compat.WeatheringCopper.WeatherState;
import fr.frostbreker.onetwentyone.init.ModBlockEntities;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.BlockPumpkin;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemSword;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Loader;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** Everything of 1.21.9: the copper golem and its chests, the copper blocks, tools and armor, and the shelves. */
public final class CopperAge {
    public static final String FEATURE = "onetwentyone:copper_age";
    public static final Tag<Block> COPPER_CHESTS = Tag.block("copper_chests");
    public static final Tag<Item> SHEARABLE_FROM_GOLEM = Tag.item("shearable_from_copper_golem");
    public static final Tag<Entity> GIFT_CANDIDATES = Tag.entity("candidate_for_iron_golem_gift");
    // ---- blocks ----
    public static final CopperFamily BARS = new CopperFamily("copper_bars", age -> Props.of(Material.IRON).requiresCorrectToolForDrops().strength(5.0F, 6.0F)
            .sound(Cliffs.COPPER).noOcclusion(), AgingBarsBlock::new, ModPane::new);
    public static final CopperFamily CHAINS = new CopperFamily("copper_chain", age -> Props.of(Material.IRON).requiresCorrectToolForDrops()
            .strength(5.0F, 6.0F).sound(Nether.CHAIN).noOcclusion(), AgingChainBlock::new, ChainBlock::new);
    public static final CopperFamily LANTERNS = new CopperFamily("copper_lantern", age -> Props.of(Material.IRON, MapColor.IRON).strength(3.5F)
            .sound(Nether.LANTERN).lightLevel(15).noOcclusion(), AgingLanternBlock::new, LanternBlock::new);
    public static final CopperFamily RODS = new CopperFamily("lightning_rod", () -> Cliffs.block("lightning_rod"),
            age -> Props.of(Material.IRON, CopperFamily.colorOf(age)).requiresCorrectToolForDrops().strength(3.0F, 6.0F).sound(Cliffs.COPPER).noOcclusion(),
            AgingRodBlock::new, (age, properties) -> new LightningRodBlock(properties), LaterItemBlock::new);
    public static final CopperFamily CHESTS = new CopperFamily("copper_chest", null, age -> Props.of(Material.IRON, CopperFamily.colorOf(age)).strength(3.0F, 6.0F)
            .sound(Cliffs.COPPER).requiresCorrectToolForDrops(), AgingCopperChestBlock::new, CopperChestBlock::new, ItemBlock::new);
    public static final CopperFamily STATUES = new CopperFamily("copper_golem_statue", null, age -> Props.of(Material.IRON, CopperFamily.colorOf(age))
            .strength(3.0F, 6.0F).sound(ModSounds.COPPER_GOLEM_STATUE_TYPE).noOcclusion(), AgingStatueBlock::new, CopperStatueBlock::new, StatueItem::new);
    public static final RegistryObject<Block> TORCH = ModBlocks.BLOCKS.register("copper_torch", CopperTorchBlock::new);
    public static final RegistryObject<Item> TORCH_ITEM = item("copper_torch", () -> new ItemBlock(TORCH.get()));
    public static final Map<String, RegistryObject<Block>> SHELVES = new LinkedHashMap<>();

    static {
        shelf("oak", MapColor.WOOD);
        shelf("spruce", MapColor.OBSIDIAN);
        shelf("birch", MapColor.SAND);
        shelf("jungle", MapColor.DIRT);
        shelf("acacia", MapColor.ADOBE);
        shelf("dark_oak", MapColor.BROWN);
        shelf("mangrove", MapColor.RED);
        shelf("cherry", MapColor.WHITE_STAINED_HARDENED_CLAY);
        shelf("pale_oak", MapColor.QUARTZ);
        shelf("bamboo", MapColor.YELLOW);
        shelf("crimson", MapColor.NETHERRACK);
        shelf("warped", MapColor.CYAN);
    }

    // ---- items ----
    public static final RegistryObject<Item> SWORD = item("copper_sword", () -> new ItemSword(CopperItems.TOOLS));
    public static final RegistryObject<Item> SHOVEL = item("copper_shovel", () -> new ItemSpade(CopperItems.TOOLS));
    public static final RegistryObject<Item> PICKAXE = item("copper_pickaxe", CopperItems.Pickaxe::new);
    public static final RegistryObject<Item> AXE = item("copper_axe", CopperItems.Axe::new);
    public static final RegistryObject<Item> HOE = item("copper_hoe", () -> new ItemHoe(CopperItems.TOOLS));
    public static final RegistryObject<Item> HELMET = armor("copper_helmet", EntityEquipmentSlot.HEAD);
    public static final RegistryObject<Item> CHESTPLATE = armor("copper_chestplate", EntityEquipmentSlot.CHEST);
    public static final RegistryObject<Item> LEGGINGS = armor("copper_leggings", EntityEquipmentSlot.LEGS);
    public static final RegistryObject<Item> BOOTS = armor("copper_boots", EntityEquipmentSlot.FEET);
    public static final RegistryObject<Item> HORSE_ARMOR = item("copper_horse_armor",
            () -> new ModHorseArmor("copper", "onetwentyone:textures/entity/horse/armor/horse_armor_copper.png", 4, new ItemProps()));
    public static final RegistryObject<Item> NUGGET = item("copper_nugget", () -> new ModItem(new ItemProps()));
    public static final RegistryObject<EntityType<CopperGolem>> COPPER_GOLEM = ModEntities.ENTITIES.register("copper_golem",
            () -> EntityType.Builder.of(CopperGolem.class, CopperGolem::new, null).sized(0.49F, 0.98F).clientTrackingRange(10).build("copper_golem"));
    public static final RegistryObject<Item> COPPER_GOLEM_SPAWN_EGG = item("copper_golem_spawn_egg", () -> new ModSpawnEgg(COPPER_GOLEM.getId()));
    private static final float SHELF_HARDNESS = 2.0F;

    private CopperAge() {
    }

    public static boolean isEnabled() {
        return BackportCapabilities.isFeatureEnabled(FEATURE);
    }

    private static void shelf(String wood, MapColor color) {
        String name = wood + "_shelf";
        boolean burns = burns(wood);
        RegistryObject<Block> block = ModBlocks.BLOCKS.register(name,
                () -> new ShelfBlock(Props.of(Material.WOOD, color).sound(ModSounds.SHELF_TYPE).strength(SHELF_HARDNESS, 3.0F).noOcclusion()));
        ModItems.ITEMS.register(name, () -> new LaterItemBlock(block.get()).burnTime(burns ? 300 : 0));
        SHELVES.put(wood, block);
    }

    private static boolean burns(String wood) {
        return !wood.equals("crimson") && !wood.equals("warped");
    }

    private static <T extends Item> RegistryObject<Item> item(String name, Supplier<T> made) {
        return ModItems.ITEMS.register(name, made);
    }

    private static RegistryObject<Item> armor(String name, EntityEquipmentSlot type) {
        return item(name, () -> new ItemArmor(CopperItems.ARMOR, 0, type));
    }

    /** Loads this class, and its objects with it, before the registries are filled. */
    public static void register() {
        ModBlockEntities.add("copper_golem_statue", CopperStatueBlockEntity.class);
        ModBlockEntities.add("shelf", ShelfBlockEntity.class);
        ModBlockEntities.add("copper_chest", CopperChestBlockEntity.class);
    }

    public static void setup() {
        for (CopperFamily family : J8.listOf(BARS, CHAINS, LANTERNS, RODS, CHESTS, STATUES)) {
            family.link();
        }
        Block rod = Cliffs.block("lightning_rod");
        if (rod != Blocks.AIR) {
            rod.setTickRandomly(true);
            Cliffs.copper("wax", rod, RODS.waxed(WeatherState.UNAFFECTED));
        }
        CopperWeatheringHelper.shareWithCliffs();
        CopperItems.setRepairItem();
        GolemBuilding.setup();
        SHELVES.forEach((wood, block) -> {
            if (burns(wood)) {
                Blocks.FIRE.setFireInfo(block.get(), 30, 20);
            }
        });
    }

    public static List<Object> creativeItems() {
        List<Object> items = new ArrayList<>(BARS.all());
        items.addAll(CHAINS.all());
        items.addAll(LANTERNS.all());
        items.add(TORCH_ITEM.get());
        items.addAll(RODS.all().subList(1, 8));
        items.addAll(CHESTS.all());
        items.addAll(STATUES.all());
        SHELVES.forEach((wood, shelf) -> {
            // Those two woods are in OneTwenty Backport, one is in WildUpdate Backport, and two are in NetherUpdate Backport.
            String owner = switch (wood) {
                case "cherry", "bamboo" -> "onetwenty";
                case "mangrove" -> "wildupdate";
                case "crimson", "warped" -> "netherite";
                default -> "minecraft";
            };
            if (Loader.isModLoaded(owner)) {
                items.add(shelf.get());
            }
        });
        items.addAll(ImmutableList.of(NUGGET.get(), SWORD.get(), SHOVEL.get(), PICKAXE.get(), AXE.get(), HOE.get(), HELMET.get(), CHESTPLATE.get(), LEGGINGS.get(), BOOTS.get(),
                HORSE_ARMOR.get(), COPPER_GOLEM_SPAWN_EGG.get()));
        return items;
    }

    // ---- golem made by hand ----

    /** The age of a full copper block, waxed or not, or null for any other block. */
    private static @Nullable WeatherState ageOf(Block block) {
        int age = CliffsCopper.ageOfFullBlock(block);
        return age < 0 ? null : WeatherState.values()[age];
    }

    /** Whether a pumpkin at this place becomes a copper golem. */
    static boolean canBuildGolem(World level, BlockPos pumpkin) {
        return isEnabled() && ageOf(level.getBlockState(pumpkin.down()).getBlock()) != null;
    }

    /** A pumpkin on a copper block: the golem takes the place of the pumpkin and a copper chest the place of the block. */
    public static boolean buildGolem(World level, BlockPos pumpkin) {
        IBlockState head = level.getBlockState(pumpkin);
        BlockPos body = pumpkin.down();
        IBlockState copper = level.getBlockState(body);
        WeatherState age = ageOf(copper.getBlock());
        if (age == null || !(head.getBlock() instanceof BlockPumpkin) || !isEnabled()) {
            return false;
        }
        CopperGolem golem = new CopperGolem(level);
        level.setBlockState(pumpkin, Blocks.AIR.getDefaultState(), 2);
        level.playEvent(2001, pumpkin, Block.getStateId(head));
        level.setBlockState(body, Blocks.AIR.getDefaultState(), 2);
        level.playEvent(2001, body, Block.getStateId(copper));
        golem.setLocationAndAngles(pumpkin.getX() + 0.5D, pumpkin.getY() + 0.05D, pumpkin.getZ() + 0.5D, 0.0F, 0.0F);
        level.spawnEntity(golem);
        for (EntityPlayerMP player : level.getEntitiesWithinAABB(EntityPlayerMP.class, golem.getEntityBoundingBox().grow(5.0D))) {
            CriteriaTriggers.SUMMONED_ENTITY.trigger(player, golem);
        }
        level.notifyNeighborsOfStateChange(pumpkin, Blocks.AIR, false);
        level.notifyNeighborsOfStateChange(body, Blocks.AIR, false);
        CopperChestBlock chest = (CopperChestBlock) CHESTS.aging(age);
        level.setBlockState(body, chest.getDefaultState().withProperty(BlockChest.FACING, head.getValue(BlockHorizontal.FACING)), 3);
        chest.join(level, body);
        golem.setAge(age);
        golem.playSpawnSound();
        return true;
    }

    // ---- equipment of the monsters ----

    /** Later versions put copper between leather and gold in the armor that monsters wear. */
    public static @Nullable Item armorFor(EntityEquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> HELMET.get();
            case CHEST -> CHESTPLATE.get();
            case LEGS -> LEGGINGS.get();
            case FEET -> BOOTS.get();
            default -> null;
        };
    }
}
