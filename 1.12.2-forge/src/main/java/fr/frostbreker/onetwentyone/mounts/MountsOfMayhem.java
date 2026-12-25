package fr.frostbreker.onetwentyone.mounts;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.EntityType;
import fr.frostbreker.onetwentyone.common.compat.ItemProps;
import fr.frostbreker.onetwentyone.common.compat.J8;
import fr.frostbreker.onetwentyone.common.compat.RegistryObject;
import fr.frostbreker.onetwentyone.common.compat.Tag;
import fr.frostbreker.onetwentyone.common.item.ModSpawnEgg;
import fr.frostbreker.onetwentyone.compat.Nether;
import fr.frostbreker.onetwentyone.copper.CopperItems;
import fr.frostbreker.onetwentyone.init.ModEffect;
import fr.frostbreker.onetwentyone.init.ModEffects;
import fr.frostbreker.onetwentyone.init.ModEnchantments;
import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.mounts.nautilus.Nautilus;
import fr.frostbreker.onetwentyone.mounts.nautilus.NautilusArmorItem;
import fr.frostbreker.onetwentyone.mounts.nautilus.ZombieNautilus;
import fr.frostbreker.onetwentyone.mounts.spear.LungeEnchantment;
import fr.frostbreker.onetwentyone.mounts.spear.SpearItem;
import net.minecraft.block.BlockDispenser;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.item.Item;
import net.minecraft.potion.Potion;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** "Mounts of Mayhem", the drop of 1.21.11: spears, nautiluses, and new mounted monsters. */
public final class MountsOfMayhem {
    public static final String FEATURE = "onetwentyone:mounts_of_mayhem";

    public static final Tag<Item> NAUTILUS_FOOD = Tag.item("nautilus_food");
    public static final Tag<Item> NAUTILUS_BUCKET_FOOD = Tag.item("nautilus_bucket_food");
    public static final Tag<Item> NAUTILUS_TAMING_ITEMS = Tag.item("nautilus_taming_items");
    public static final Tag<Item> CAMEL_HUSK_FOOD = Tag.item("camel_husk_food");
    public static final Tag<Item> ZOMBIE_HORSE_FOOD = Tag.item("zombie_horse_food");
    public static final Tag<Entity> NAUTILUS_HOSTILES = Tag.entity("nautilus_hostiles");
    public static final Tag<Entity> FLOATS_WHILE_RIDDEN = Tag.entity("can_float_while_ridden");

    // ---- spears ----

    private static final List<RegistryObject<Item>> SPEARS = new ArrayList<>();
    public static final RegistryObject<Item> WOODEN_SPEAR = spear("wooden", () -> Item.ToolMaterial.WOOD, 0.65F, 0.7F, 0.75F, 5.0F, 14.0F, 10.0F, 15.0F, 200, new ItemProps());
    public static final RegistryObject<Item> STONE_SPEAR = spear("stone", () -> Item.ToolMaterial.STONE, 0.75F, 0.82F, 0.7F, 4.5F, 10.0F, 9.0F, 13.75F, 0, new ItemProps());
    public static final RegistryObject<Item> COPPER_SPEAR = spear("copper", () -> CopperItems.TOOLS, 0.85F, 0.82F, 0.65F, 4.0F, 9.0F, 8.25F, 12.5F, 0, new ItemProps());
    public static final RegistryObject<Item> IRON_SPEAR = spear("iron", () -> Item.ToolMaterial.IRON, 0.95F, 0.95F, 0.6F, 2.5F, 8.0F, 6.75F, 11.25F, 0, new ItemProps());
    public static final RegistryObject<Item> GOLDEN_SPEAR = spear("golden", () -> Item.ToolMaterial.GOLD, 0.95F, 0.7F, 0.7F, 3.5F, 10.0F, 8.5F, 13.75F, 0, new ItemProps());
    public static final RegistryObject<Item> DIAMOND_SPEAR = spear("diamond", () -> Item.ToolMaterial.DIAMOND, 1.05F, 1.075F, 0.5F, 3.0F, 7.5F, 6.5F, 10.0F, 0, new ItemProps());
    public static final RegistryObject<Item> NETHERITE_SPEAR = spear("netherite", () -> Nether.TOOLS, 1.15F, 1.2F, 0.4F, 2.5F, 7.0F, 5.5F, 8.75F, 0,
            new ItemProps().fireResistant());
    public static final RegistryObject<Enchantment> LUNGE = ModEnchantments.ENCHANTMENTS.register("lunge", LungeEnchantment::new);

    // ---- mobs ----

    public static final RegistryObject<EntityType<CamelHusk>> CAMEL_HUSK = ModEntities.ENTITIES.register("camel_husk",
            () -> EntityType.Builder.of(CamelHusk.class, CamelHusk::new, EnumCreatureType.MONSTER).sized(1.7F, 2.375F).clientTrackingRange(10).build("camel_husk"));
    /** It takes the place of the zombie horse of the game. */
    public static final RegistryObject<EntityType<ZombieHorse>> ZOMBIE_HORSE = ModEntities.ENTITIES.register("zombie_horse", () -> EntityType.Builder.of(ZombieHorse.class, ZombieHorse::new, EnumCreatureType.MONSTER).sized(1.3964844F, 1.6F).clientTrackingRange(10).build("zombie_horse").replace(new ResourceLocation("zombie_horse"), "ZombieHorse"));
    public static final RegistryObject<EntityType<Parched>> PARCHED = ModEntities.ENTITIES.register("parched",
            () -> EntityType.Builder.of(Parched.class, Parched::new, EnumCreatureType.MONSTER).sized(0.6F, 1.99F).clientTrackingRange(8).build("parched"));
    public static final RegistryObject<EntityType<Nautilus>> NAUTILUS = ModEntities.ENTITIES.register("nautilus",
            () -> EntityType.Builder.of(Nautilus.class, Nautilus::new, EnumCreatureType.WATER_CREATURE).sized(0.875F, 0.95F).clientTrackingRange(10).build("nautilus"));
    public static final RegistryObject<EntityType<ZombieNautilus>> ZOMBIE_NAUTILUS = ModEntities.ENTITIES.register("zombie_nautilus",
            () -> EntityType.Builder.of(ZombieNautilus.class, ZombieNautilus::new, EnumCreatureType.MONSTER).sized(0.875F, 0.95F).clientTrackingRange(10).build("zombie_nautilus"));
    public static final RegistryObject<Item> CAMEL_HUSK_SPAWN_EGG = egg("camel_husk");
    public static final RegistryObject<Item> PARCHED_SPAWN_EGG = egg("parched");
    public static final RegistryObject<Item> NAUTILUS_SPAWN_EGG = egg("nautilus");
    public static final RegistryObject<Item> ZOMBIE_NAUTILUS_SPAWN_EGG = egg("zombie_nautilus");


    // ---- equipment of the mounts ----

    public static final RegistryObject<Item> COPPER_NAUTILUS_ARMOR = nautilusArmor("copper", 4.0D, 0.0D, 0.0D, new ItemProps());
    public static final RegistryObject<Item> IRON_NAUTILUS_ARMOR = nautilusArmor("iron", 5.0D, 0.0D, 0.0D, new ItemProps());
    public static final RegistryObject<Item> GOLDEN_NAUTILUS_ARMOR = nautilusArmor("golden", 7.0D, 0.0D, 0.0D, new ItemProps());
    public static final RegistryObject<Item> DIAMOND_NAUTILUS_ARMOR = nautilusArmor("diamond", 11.0D, 2.0D, 0.0D, new ItemProps());
    public static final RegistryObject<Item> NETHERITE_NAUTILUS_ARMOR = nautilusArmor("netherite", 19.0D, 3.0D, 0.1D, new ItemProps().fireResistant());
    public static final RegistryObject<Item> NETHERITE_HORSE_ARMOR = ModItems.ITEMS.register("netherite_horse_armor",
            () -> new NetheriteHorseArmorItem(new ItemProps().stacksTo(1).fireResistant()));
    public static final RegistryObject<Potion> BREATH_OF_THE_NAUTILUS = ModEffects.EFFECTS.register("breath_of_the_nautilus",
            () -> new ModEffect("breath_of_the_nautilus", false, 0x00FFEE));

    private MountsOfMayhem() {
    }

    private static RegistryObject<Item> spear(String material, Supplier<Item.ToolMaterial> tier, float attack, float multiplier, float delay, float dismountTime, float dismountSpeed,
                                              float knockbackTime, float damageTime, int burnTime, ItemProps properties) {
        SpearItem.Charge charge = SpearItem.Charge.of(attack, multiplier, delay, dismountTime, dismountSpeed, knockbackTime, 5.1F, damageTime, 4.6F);
        RegistryObject<Item> spear = ModItems.ITEMS.register(material + "_spear", () -> new SpearItem(tier.get(), charge, attack, material.equals("wooden"), burnTime, properties));
        SPEARS.add(spear);
        return spear;
    }

    private static RegistryObject<Item> egg(String name) {
        return ModItems.ITEMS.register(name + "_spawn_egg", () -> new ModSpawnEgg(OneTwentyOneMod.id(name)));
    }

    private static RegistryObject<Item> nautilusArmor(String material, double armor, double toughness, double steadiness, ItemProps properties) {
        String texture = material.equals("golden") ? "gold" : material;
        return ModItems.ITEMS.register(material + "_nautilus_armor", () -> new NautilusArmorItem(texture, armor, toughness, steadiness, properties));
    }

    public static void setup() {
        for (RegistryObject<Item> armor : J8.listOf(COPPER_NAUTILUS_ARMOR, IRON_NAUTILUS_ARMOR, GOLDEN_NAUTILUS_ARMOR, DIAMOND_NAUTILUS_ARMOR, NETHERITE_NAUTILUS_ARMOR)) {
            BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(armor.get(), NautilusArmorItem.DISPENSE);
        }
    }

    public static boolean isEnabled() {
        return BackportCapabilities.isFeatureEnabled(FEATURE);
    }

    /** Called once all mobs are registered. */
    public static void registerSpawnRules() {
        EntitySpawnPlacementRegistry.setPlacementType(Nautilus.class, EntityLiving.SpawnPlacementType.IN_WATER);
        EntitySpawnPlacementRegistry.setPlacementType(ZombieNautilus.class, EntityLiving.SpawnPlacementType.IN_WATER);
    }

    static boolean canSpawnInTheDark(EntityLiving mob) {
        World level = mob.world;
        BlockPos pos = new BlockPos(mob);
        if (!isEnabled() || level.getDifficulty() == EnumDifficulty.PEACEFUL || !level.getBlockState(pos.down()).canEntitySpawn(mob)
                || level.getLightFor(EnumSkyBlock.SKY, pos) > level.rand.nextInt(32)) {
            return false;
        }
        int dark = level.getSkylightSubtracted();
        if (level.isThundering()) {
            level.setSkylightSubtracted(10);
        }
        int light = level.getLightFromNeighbors(pos);
        level.setSkylightSubtracted(dark);
        return light <= level.rand.nextInt(8);
    }

    static boolean canSpawnOnSurface(EntityLiving mob) {
        return canSpawnInTheDark(mob) && mob.world.canSeeSky(new BlockPos(mob));
    }

    /** Whether the sun burns an undead now. */
    public static boolean isInSun(EntityLivingBase mob) {
        float light = mob.getBrightness();
        BlockPos pos = new BlockPos(mob.posX, C.getEyeY(mob), mob.posZ);
        return mob.world.isDaytime() && light > 0.5F && mob.getRNG().nextFloat() * 30.0F < (light - 0.4F) * 2.0F && !mob.isWet() && mob.world.canSeeSky(pos);
    }

    public static List<Object> creativeItems() {
        List<Object> items = new ArrayList<>();
        SPEARS.forEach(spear -> items.add(spear.get()));
        items.addAll(J8.listOf(NETHERITE_HORSE_ARMOR.get(), COPPER_NAUTILUS_ARMOR.get(), IRON_NAUTILUS_ARMOR.get(), GOLDEN_NAUTILUS_ARMOR.get(), DIAMOND_NAUTILUS_ARMOR.get(),
                NETHERITE_NAUTILUS_ARMOR.get(), CAMEL_HUSK_SPAWN_EGG.get(), NAUTILUS_SPAWN_EGG.get(), PARCHED_SPAWN_EGG.get(), ZOMBIE_NAUTILUS_SPAWN_EGG.get()));
        return items;
    }
}
