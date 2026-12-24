package fr.frostbreker.onetwentyone.mounts;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.compat.SpawnRules;
import fr.frostbreker.onetwentyone.compat.ai.TemptingSensor;
import fr.frostbreker.onetwentyone.copper.CopperAge;
import fr.frostbreker.onetwentyone.init.ModEffects;
import fr.frostbreker.onetwentyone.init.ModEnchantments;
import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModMenuTypes;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mixin.EntityTypeAccessor;
import fr.frostbreker.onetwentyone.mixin.ParrotAccessor;
import fr.frostbreker.onetwentyone.mounts.nautilus.AbstractNautilus;
import fr.frostbreker.onetwentyone.mounts.nautilus.Nautilus;
import fr.frostbreker.onetwentyone.mounts.nautilus.NautilusArmorItem;
import fr.frostbreker.onetwentyone.mounts.nautilus.NautilusMenu;
import fr.frostbreker.onetwentyone.mounts.nautilus.ZombieNautilus;
import fr.frostbreker.onetwentyone.mounts.spear.LungeEnchantment;
import fr.frostbreker.onetwentyone.mounts.spear.SpearItem;
import fr.frostbreker.onetwentyone.util.J8;
import net.minecraft.block.DispenserBlock;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.brain.memory.MemoryModuleType;
import net.minecraft.entity.ai.brain.sensor.SensorType;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.item.IItemTier;
import net.minecraft.item.Item;
import net.minecraft.item.ItemTier;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectType;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ITag;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.IItemProvider;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.gen.Heightmap;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.extensions.IForgeContainerType;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.function.Supplier;

/** "Mounts of Mayhem", the drop of 1.21.11: spears, nautiluses, and new mounted monsters. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class MountsOfMayhem {
    public static final String FEATURE = "onetwentyone:mounts_of_mayhem";

    public static final ITag.INamedTag<Item> NAUTILUS_FOOD = ItemTags.createOptional(OneTwentyOneMod.id("nautilus_food"));
    public static final ITag.INamedTag<Item> NAUTILUS_BUCKET_FOOD = ItemTags.createOptional(OneTwentyOneMod.id("nautilus_bucket_food"));
    public static final ITag.INamedTag<Item> NAUTILUS_TAMING_ITEMS = ItemTags.createOptional(OneTwentyOneMod.id("nautilus_taming_items"));
    public static final ITag.INamedTag<Item> CAMEL_HUSK_FOOD = ItemTags.createOptional(OneTwentyOneMod.id("camel_husk_food"));
    public static final ITag.INamedTag<Item> ZOMBIE_HORSE_FOOD = ItemTags.createOptional(OneTwentyOneMod.id("zombie_horse_food"));
    public static final ITag.INamedTag<EntityType<?>> NAUTILUS_HOSTILES = EntityTypeTags.createOptional(OneTwentyOneMod.id("nautilus_hostiles"));
    public static final ITag.INamedTag<EntityType<?>> FLOATS_WHILE_RIDDEN = EntityTypeTags.createOptional(OneTwentyOneMod.id("can_float_while_ridden"));

    // ---- spears ----

    private static final List<RegistryObject<Item>> SPEARS = new ArrayList<>();
    public static final RegistryObject<Item> WOODEN_SPEAR = spear("wooden", () -> ItemTier.WOOD, 0.65F, 0.7F, 0.75F, 5.0F, 14.0F, 10.0F, 15.0F, 200, new Item.Properties());
    public static final RegistryObject<Item> STONE_SPEAR = spear("stone", () -> ItemTier.STONE, 0.75F, 0.82F, 0.7F, 4.5F, 10.0F, 9.0F, 13.75F, 0, new Item.Properties());
    public static final RegistryObject<Item> COPPER_SPEAR = spear("copper", () -> CopperAge.TIER, 0.85F, 0.82F, 0.65F, 4.0F, 9.0F, 8.25F, 12.5F, 0, new Item.Properties());
    public static final RegistryObject<Item> IRON_SPEAR = spear("iron", () -> ItemTier.IRON, 0.95F, 0.95F, 0.6F, 2.5F, 8.0F, 6.75F, 11.25F, 0, new Item.Properties());
    public static final RegistryObject<Item> GOLDEN_SPEAR = spear("golden", () -> ItemTier.GOLD, 0.95F, 0.7F, 0.7F, 3.5F, 10.0F, 8.5F, 13.75F, 0, new Item.Properties());
    public static final RegistryObject<Item> DIAMOND_SPEAR = spear("diamond", () -> ItemTier.DIAMOND, 1.05F, 1.075F, 0.5F, 3.0F, 7.5F, 6.5F, 10.0F, 0, new Item.Properties());
    public static final RegistryObject<Item> NETHERITE_SPEAR = spear("netherite", () -> ItemTier.NETHERITE, 1.15F, 1.2F, 0.4F, 2.5F, 7.0F, 5.5F, 8.75F, 0,
            new Item.Properties().fireResistant());
    public static final RegistryObject<Enchantment> LUNGE = ModEnchantments.ENCHANTMENTS.register("lunge", LungeEnchantment::new);

    // ---- mobs ----

    public static final RegistryObject<EntityType<CamelHusk>> CAMEL_HUSK = ModEntities.ENTITIES.register("camel_husk",
            () -> EntityType.Builder.of(CamelHusk::new, EntityClassification.MONSTER).sized(1.7F, 2.375F).clientTrackingRange(10).build("camel_husk"));
    public static final RegistryObject<EntityType<Parched>> PARCHED = ModEntities.ENTITIES.register("parched",
            () -> EntityType.Builder.of(Parched::new, EntityClassification.MONSTER).sized(0.6F, 1.99F).clientTrackingRange(8).build("parched"));
    public static final RegistryObject<EntityType<Nautilus>> NAUTILUS = ModEntities.ENTITIES.register("nautilus",
            () -> EntityType.Builder.of(Nautilus::new, EntityClassification.WATER_CREATURE).sized(0.875F, 0.95F).clientTrackingRange(10).build("nautilus"));
    public static final RegistryObject<EntityType<ZombieNautilus>> ZOMBIE_NAUTILUS = ModEntities.ENTITIES.register("zombie_nautilus",
            () -> EntityType.Builder.of(ZombieNautilus::new, EntityClassification.MONSTER).sized(0.875F, 0.95F).clientTrackingRange(10).build("zombie_nautilus"));
    public static final RegistryObject<Item> CAMEL_HUSK_SPAWN_EGG = egg("camel_husk", CAMEL_HUSK);
    public static final RegistryObject<Item> PARCHED_SPAWN_EGG = egg("parched", PARCHED);
    public static final RegistryObject<Item> NAUTILUS_SPAWN_EGG = egg("nautilus", NAUTILUS);
    public static final RegistryObject<Item> ZOMBIE_NAUTILUS_SPAWN_EGG = egg("zombie_nautilus", ZOMBIE_NAUTILUS);

    private static final DeferredRegister<MemoryModuleType<?>> MEMORIES = DeferredRegister.create(ForgeRegistries.MEMORY_MODULE_TYPES, OneTwentyOneMod.MOD_ID);
    public static final RegistryObject<MemoryModuleType<Integer>> CHARGE_PAUSE = MEMORIES.register("charge_cooldown_ticks", () -> new MemoryModuleType<>(Optional.empty()));
    public static final RegistryObject<MemoryModuleType<Integer>> HUNT_PAUSE = MEMORIES.register("attack_target_cooldown", () -> new MemoryModuleType<>(Optional.empty()));
    public static final RegistryObject<MemoryModuleType<Integer>> TEMPTATION_PAUSE = MEMORIES.register("temptation_cooldown_ticks", () -> new MemoryModuleType<>(Optional.empty()));
    public static final RegistryObject<MemoryModuleType<PlayerEntity>> TEMPTING_PLAYER = MEMORIES.register("tempting_player", () -> new MemoryModuleType<>(Optional.empty()));
    private static final DeferredRegister<SensorType<?>> SENSORS = DeferredRegister.create(ForgeRegistries.SENSOR_TYPES, OneTwentyOneMod.MOD_ID);
    public static final RegistryObject<SensorType<TemptingSensor>> NAUTILUS_TEMPTATIONS = SENSORS.register("nautilus_temptations",
            () -> new SensorType<>(() -> new TemptingSensor(Ingredient.of(NAUTILUS_FOOD))));

    // ---- equipment of the mounts ----

    public static final RegistryObject<Item> COPPER_NAUTILUS_ARMOR = nautilusArmor("copper", 4.0D, 0.0D, 0.0D, new Item.Properties());
    public static final RegistryObject<Item> IRON_NAUTILUS_ARMOR = nautilusArmor("iron", 5.0D, 0.0D, 0.0D, new Item.Properties());
    public static final RegistryObject<Item> GOLDEN_NAUTILUS_ARMOR = nautilusArmor("golden", 7.0D, 0.0D, 0.0D, new Item.Properties());
    public static final RegistryObject<Item> DIAMOND_NAUTILUS_ARMOR = nautilusArmor("diamond", 11.0D, 2.0D, 0.0D, new Item.Properties());
    public static final RegistryObject<Item> NETHERITE_NAUTILUS_ARMOR = nautilusArmor("netherite", 19.0D, 3.0D, 0.1D, new Item.Properties().fireResistant());
    public static final RegistryObject<Item> NETHERITE_HORSE_ARMOR = ModItems.ITEMS.register("netherite_horse_armor",
            () -> new NetheriteHorseArmorItem(new Item.Properties().stacksTo(1).fireResistant()));
    public static final RegistryObject<ContainerType<NautilusMenu>> NAUTILUS_MENU = ModMenuTypes.MENUS.register("nautilus", () -> IForgeContainerType.create(NautilusMenu::new));
    public static final RegistryObject<Effect> BREATH_OF_THE_NAUTILUS = ModEffects.EFFECTS.register("breath_of_the_nautilus",
            () -> new Effect(EffectType.BENEFICIAL, 0x00FFEE) {
            });

    private MountsOfMayhem() {
    }

    private static RegistryObject<Item> spear(String material, Supplier<IItemTier> tier, float attack, float multiplier, float delay, float dismountTime, float dismountSpeed,
                                              float knockbackTime, float damageTime, int burnTime, Item.Properties properties) {
        SpearItem.Charge charge = SpearItem.Charge.of(attack, multiplier, delay, dismountTime, dismountSpeed, knockbackTime, 5.1F, damageTime, 4.6F);
        RegistryObject<Item> spear = ModItems.ITEMS.register(material + "_spear", () -> new SpearItem(tier.get(), charge, attack, material.equals("wooden"), burnTime, properties));
        SPEARS.add(spear);
        return spear;
    }

    private static RegistryObject<Item> egg(String name, Supplier<? extends EntityType<? extends MobEntity>> type) {
        return ModItems.ITEMS.register(name + "_spawn_egg", () -> new ForgeSpawnEggItem(type, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    }

    private static RegistryObject<Item> nautilusArmor(String material, double armor, double toughness, double steadiness, Item.Properties properties) {
        String texture = material.equals("golden") ? "gold" : material;
        return ModItems.ITEMS.register(material + "_nautilus_armor", () -> new NautilusArmorItem(texture, armor, toughness, steadiness, properties));
    }

    public static void register(IEventBus bus) {
        MEMORIES.register(bus);
        SENSORS.register(bus);
    }

    public static void setup() {
        for (RegistryObject<Item> armor : J8.listOf(COPPER_NAUTILUS_ARMOR, IRON_NAUTILUS_ARMOR, GOLDEN_NAUTILUS_ARMOR, DIAMOND_NAUTILUS_ARMOR, NETHERITE_NAUTILUS_ARMOR)) {
            DispenserBlock.registerBehavior(armor.get(), NautilusArmorItem.DISPENSE);
        }
        // The zombie horse became a monster when it began to spawn.
        ((EntityTypeAccessor) EntityType.ZOMBIE_HORSE).setCategory(EntityClassification.MONSTER);
        ParrotAccessor.getMobSounds().put(CAMEL_HUSK.get(), ModSounds.PARROT_IMITATE_CAMEL_HUSK.get());
        ParrotAccessor.getMobSounds().put(PARCHED.get(), ModSounds.PARROT_IMITATE_PARCHED.get());
        ParrotAccessor.getMobSounds().put(ZOMBIE_NAUTILUS.get(), ModSounds.PARROT_IMITATE_ZOMBIE_NAUTILUS.get());
        ParrotAccessor.getMobSounds().put(EntityType.ZOMBIE_HORSE, ModSounds.PARROT_IMITATE_ZOMBIE_HORSE.get());
    }

    public static boolean isEnabled() {
        return BackportCapabilities.isFeatureEnabled(FEATURE);
    }

    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(CAMEL_HUSK.get(), CamelMount.createAttributes().build());
        event.put(PARCHED.get(), Parched.createAttributes().build());
        event.put(NAUTILUS.get(), AbstractNautilus.createAttributes().build());
        event.put(ZOMBIE_NAUTILUS.get(), ZombieNautilus.createAttributes().build());
    }

    /** Called once all mobs are registered. */
    public static void registerSpawnRules() {
        SpawnRules.register(PARCHED.get(), EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MountsOfMayhem::canSpawnOnSurface);
        SpawnRules.register(CAMEL_HUSK.get(), EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MountsOfMayhem::canSpawnOnSurface);
        SpawnRules.register(NAUTILUS.get(), EntitySpawnPlacementRegistry.PlacementType.IN_WATER, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, AbstractNautilus::canSpawn);
        SpawnRules.register(ZOMBIE_NAUTILUS.get(), EntitySpawnPlacementRegistry.PlacementType.IN_WATER, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, AbstractNautilus::canSpawn);
        SpawnRules.register(EntityType.ZOMBIE_HORSE, null, null, (type, level, reason, pos, random) -> isEnabled() && canSpawnInTheDark(type, level, reason, pos, random));
    }

    private static boolean canSpawnInTheDark(EntityType<? extends MobEntity> type, IServerWorld level, SpawnReason reason, BlockPos pos, Random random) {
        return level.getDifficulty() != Difficulty.PEACEFUL && MonsterEntity.isDarkEnoughToSpawn(level, pos, random) && MobEntity.checkMobSpawnRules(type, level, reason, pos, random);
    }

    private static boolean canSpawnOnSurface(EntityType<? extends MobEntity> type, IServerWorld level, SpawnReason reason, BlockPos pos, Random random) {
        return canSpawnInTheDark(type, level, reason, pos, random) && (reason == SpawnReason.SPAWNER || level.canSeeSky(pos));
    }

    public static List<IItemProvider> creativeItems() {
        List<IItemProvider> items = new ArrayList<>();
        SPEARS.forEach(spear -> items.add(spear.get()));
        items.addAll(J8.listOf(NETHERITE_HORSE_ARMOR.get(), COPPER_NAUTILUS_ARMOR.get(), IRON_NAUTILUS_ARMOR.get(), GOLDEN_NAUTILUS_ARMOR.get(), DIAMOND_NAUTILUS_ARMOR.get(),
                NETHERITE_NAUTILUS_ARMOR.get(), CAMEL_HUSK_SPAWN_EGG.get(), NAUTILUS_SPAWN_EGG.get(), PARCHED_SPAWN_EGG.get(), ZOMBIE_NAUTILUS_SPAWN_EGG.get()));
        return items;
    }

    @Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
    public static final class InGame {
        private InGame() {
        }

        /** Horses, mules, donkeys and camels no longer sink under their rider. */
        @SubscribeEvent
        public static void onTick(LivingEvent.LivingUpdateEvent event) {
            LivingEntity mount = event.getEntityLiving();
            if (mount.isVehicle() && mount.getType().is(FLOATS_WHILE_RIDDEN) && mount.isControlledByLocalInstance()
                    && mount.getFluidHeight(FluidTags.WATER) > mount.getFluidJumpThreshold() && isEnabled()) {
                mount.setDeltaMovement(mount.getDeltaMovement().add(0.0D, 0.04D, 0.0D));
            }
        }
    }
}
