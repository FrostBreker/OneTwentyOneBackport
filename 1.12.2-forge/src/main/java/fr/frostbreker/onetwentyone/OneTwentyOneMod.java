package fr.frostbreker.onetwentyone;

import fr.frostbreker.frostbackport.api.ArmorTrimApi;
import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.bundle.Bundles;
import fr.frostbreker.onetwentyone.command.RandomCommand;
import fr.frostbreker.onetwentyone.command.RotateCommand;
import fr.frostbreker.onetwentyone.common.HarvestTools;
import fr.frostbreker.onetwentyone.common.ItemMaps;
import fr.frostbreker.onetwentyone.common.block.PottedPlantBlock;
import fr.frostbreker.onetwentyone.common.compat.KnownMovement;
import fr.frostbreker.onetwentyone.common.entity.Extras;
import fr.frostbreker.onetwentyone.common.worldgen.ModWorldGen;
import fr.frostbreker.onetwentyone.copper.CopperAge;
import fr.frostbreker.onetwentyone.entity.BoggedEntity;
import fr.frostbreker.onetwentyone.entity.BreezeEntity;
import fr.frostbreker.onetwentyone.garden.Creaking;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import fr.frostbreker.onetwentyone.ghast.ChaseTheSkies;
import fr.frostbreker.onetwentyone.init.ModBlockEntities;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.init.ModEffects;
import fr.frostbreker.onetwentyone.init.ModEnchantments;
import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModPaintings;
import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.init.ModStructures;
import fr.frostbreker.onetwentyone.item.BrushDispenseBehavior;
import fr.frostbreker.onetwentyone.item.WindChargeItem;
import fr.frostbreker.onetwentyone.leash.Leashes;
import fr.frostbreker.onetwentyone.locator.LocatorBar;
import fr.frostbreker.onetwentyone.locator.WaypointCommand;
import fr.frostbreker.onetwentyone.loot.LootEvents;
import fr.frostbreker.onetwentyone.menu.GuiHandler;
import fr.frostbreker.onetwentyone.mounts.CamelHusk;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import fr.frostbreker.onetwentyone.mounts.Parched;
import fr.frostbreker.onetwentyone.mounts.ZombieHorse;
import fr.frostbreker.onetwentyone.mounts.nautilus.ZombieNautilus;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import fr.frostbreker.onetwentyone.proxy.CommonProxy;
import fr.frostbreker.onetwentyone.rule.WorldRules;
import fr.frostbreker.onetwentyone.spring.SpringToLife;
import fr.frostbreker.onetwentyone.trade.CartographerTrades;
import fr.frostbreker.onetwentyone.util.Siblings;
import fr.frostbreker.onetwentyone.water.WaterLife;
import net.minecraft.block.BlockDispenser;
import net.minecraft.entity.passive.EntityParrot;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = OneTwentyOneMod.MOD_ID, name = "OneTwentyOne Backport", version = "1.1.0-1.12.2", dependencies = "required-after:frostbackport@[1.0.2,);after:cavesandcliffs;after:wildupdate;after:netherite;after:onetwenty")
public class OneTwentyOneMod {
    public static final String MOD_ID = "onetwentyone";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);
    private static final int POTS_IN_STACK = 64;
    @Mod.Instance(MOD_ID)
    public static OneTwentyOneMod instance;
    @SidedProxy(clientSide = "fr.frostbreker.onetwentyone.proxy.ClientProxy", serverSide = "fr.frostbreker.onetwentyone.proxy.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        loadRegistryObjects();
        ModParticles.register();
        ModPaintings.all();
        ModNetwork.register();
        NetworkRegistry.INSTANCE.registerGuiHandler(this, new GuiHandler());
        Extras.register();
        MinecraftForge.EVENT_BUS.register(KnownMovement.class);
        MinecraftForge.EVENT_BUS.register(PottedPlantBlock.class);
        ModBlockEntities.register();
        ChaseTheSkies.register();
        CopperAge.register();
        Bundles.register();
        WorldRules.register();
        WaterLife.register();
        LootEvents.register();
        registerFeatures();
        proxy.preInit();
    }

    /** The lists of {@link fr.frostbreker.onetwentyone.common.compat.DeferredRegister} are complete once these classes are there. */
    private static void loadRegistryObjects() {
        for (Class<?> holder : new Class<?>[]{ModSounds.class, ModBlocks.class, ModItems.class, ModEntities.class, ModEffects.class, ModEnchantments.class, Bundles.class,
                PaleGarden.class, SpringToLife.class, ChaseTheSkies.class, CopperAge.class, MountsOfMayhem.class}) {
            try {
                Class.forName(holder.getName());
            } catch (ClassNotFoundException e) {
                throw new IllegalStateException(e);
            }
        }
    }

    private static void registerFeatures() {
        for (String feature : new String[]{"copper_blocks", "tuff_blocks", "crafter", "mace", "wind_charge", "trial_chambers", "breeze", "bogged", "armadillo", "trims", "sherds",
                "music_discs"}) {
            BackportCapabilities.registerFeature(MOD_ID + ":" + feature);
        }
        for (String feature : new String[]{PaleGarden.FEATURE, SpringToLife.FEATURE, ChaseTheSkies.FEATURE, LocatorBar.FEATURE, CopperAge.FEATURE, MountsOfMayhem.FEATURE}) {
            BackportCapabilities.registerFeature(feature);
        }
        // Disabled mob features stop natural, structure and spawner spawns (handled by FrostBackportLib)
        for (String mob : new String[]{"breeze", "bogged", "armadillo"}) {
            BackportCapabilities.bindEntity(MOD_ID + ":" + mob, id(mob));
        }
        BackportCapabilities.bindEntity(PaleGarden.FEATURE, id("creaking"));
        BackportCapabilities.bindEntity(ChaseTheSkies.FEATURE, id("happy_ghast"));
        BackportCapabilities.bindEntity(CopperAge.FEATURE, id("copper_golem"));
        for (String mob : new String[]{"camel_husk", "parched", "nautilus", "zombie_nautilus"}) {
            BackportCapabilities.bindEntity(MountsOfMayhem.FEATURE, id(mob));
        }
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        HarvestTools.apply();
        MountsOfMayhem.registerSpawnRules();
        ModBlocks.initCopperWeathering();
        ModEffects.registerBrewingRecipes();
        ArmorTrimApi.registerPattern(id("bolt"), ModItems.BOLT_ARMOR_TRIM_SMITHING_TEMPLATE);
        ArmorTrimApi.registerPattern(id("flow"), ModItems.FLOW_ARMOR_TRIM_SMITHING_TEMPLATE);
        if (ForgeRegistries.ITEMS.containsKey(Siblings.DECORATED_POT)) {
            ForgeRegistries.ITEMS.getValue(Siblings.DECORATED_POT).setMaxStackSize(POTS_IN_STACK);
        }
        if (ForgeRegistries.ITEMS.containsKey(Siblings.BRUSH)) {
            BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(ForgeRegistries.ITEMS.getValue(Siblings.BRUSH), new BrushDispenseBehavior());
        }
        BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(ModItems.WIND_CHARGE.get(), WindChargeItem.DISPENSE);
        ModStructures.setup();
        PaleGarden.setup();
        SpringToLife.setup();
        ChaseTheSkies.setup();
        CopperAge.setup();
        MountsOfMayhem.setup();
        WorldRules.setup();
        Leashes.setup();
        CartographerTrades.setup();
        ItemMaps.setup();
        teachParrots();
        ModWorldGen.setup();
        proxy.init();
        LOGGER.info("OneTwentyOneBackport initialized with FrostBackportLib!");
    }

    private static void teachParrots() {
        EntityParrot.registerMimicSound(BoggedEntity.class, ModSounds.PARROT_IMITATE_BOGGED.get());
        EntityParrot.registerMimicSound(BreezeEntity.class, ModSounds.PARROT_IMITATE_BREEZE.get());
        EntityParrot.registerMimicSound(Creaking.class, ModSounds.PARROT_IMITATE_CREAKING.get());
        EntityParrot.registerMimicSound(CamelHusk.class, ModSounds.PARROT_IMITATE_CAMEL_HUSK.get());
        EntityParrot.registerMimicSound(Parched.class, ModSounds.PARROT_IMITATE_PARCHED.get());
        EntityParrot.registerMimicSound(ZombieNautilus.class, ModSounds.PARROT_IMITATE_ZOMBIE_NAUTILUS.get());
        EntityParrot.registerMimicSound(ZombieHorse.class, ModSounds.PARROT_IMITATE_ZOMBIE_HORSE.get());
    }

    @Mod.EventHandler
    public void onServerStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new WaypointCommand());
        event.registerServerCommand(new RandomCommand());
        event.registerServerCommand(new RotateCommand());
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
