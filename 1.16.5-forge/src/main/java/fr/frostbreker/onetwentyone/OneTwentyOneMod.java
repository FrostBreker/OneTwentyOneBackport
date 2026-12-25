package fr.frostbreker.onetwentyone;

import fr.frostbreker.frostbackport.api.ArmorTrimApi;
import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.bundle.Bundles;
import fr.frostbreker.onetwentyone.client.ClientEvents;
import fr.frostbreker.onetwentyone.copper.CopperAge;
import fr.frostbreker.onetwentyone.event.ModEvents;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import fr.frostbreker.onetwentyone.ghast.ChaseTheSkies;
import fr.frostbreker.onetwentyone.init.ModBlockEntities;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.init.ModCreativeTabs;
import fr.frostbreker.onetwentyone.init.ModEffects;
import fr.frostbreker.onetwentyone.init.ModEnchantments;
import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModMenuTypes;
import fr.frostbreker.onetwentyone.init.ModPaintings;
import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.init.ModStructures;
import fr.frostbreker.onetwentyone.item.BrushDispenseBehavior;
import fr.frostbreker.onetwentyone.item.WindChargeItem;
import fr.frostbreker.onetwentyone.locator.LocatorBar;
import fr.frostbreker.onetwentyone.loot.KnownItemEntry;
import fr.frostbreker.onetwentyone.mixin.GossipTypeAccessor;
import fr.frostbreker.onetwentyone.mixin.ItemAccessor;
import fr.frostbreker.onetwentyone.mixin.ParrotAccessor;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import fr.frostbreker.onetwentyone.rule.WorldRules;
import fr.frostbreker.onetwentyone.spring.SpringEvents;
import fr.frostbreker.onetwentyone.spring.SpringToLife;
import fr.frostbreker.onetwentyone.util.Siblings;
import fr.frostbreker.onetwentyone.water.WaterLife;
import net.minecraft.block.DispenserBlock;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ResourceLocation;
import net.minecraft.village.GossipType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(OneTwentyOneMod.MOD_ID)
public class OneTwentyOneMod {
    public static final String MOD_ID = "onetwentyone";
    public static final Logger LOGGER = LogManager.getLogger();

    public OneTwentyOneMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenuTypes.register(modEventBus);
        ModEntities.register(modEventBus);
        ModEnchantments.register(modEventBus);
        ModEffects.register(modEventBus);
        ModSounds.register(modEventBus);
        ModParticles.register(modEventBus);
        ModPaintings.register(modEventBus);
        ModStructures.register(modEventBus);

        PaleGarden.register(modEventBus);
        SpringToLife.register(modEventBus);
        ChaseTheSkies.register();
        CopperAge.register();
        MountsOfMayhem.register(modEventBus);
        LocatorBar.register(modEventBus);
        Bundles.register(modEventBus);
        WorldRules.register();
        KnownItemEntry.register();
        WaterLife.register();

        modEventBus.addListener(this::commonSetup);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientEvents.start(modEventBus));

        registerFeatures();
    }

    private void registerFeatures() {
        BackportCapabilities.registerFeature("onetwentyone:copper_blocks");
        BackportCapabilities.registerFeature("onetwentyone:tuff_blocks");
        BackportCapabilities.registerFeature("onetwentyone:crafter");
        BackportCapabilities.registerFeature("onetwentyone:mace");
        BackportCapabilities.registerFeature("onetwentyone:wind_charge");
        BackportCapabilities.registerFeature("onetwentyone:trial_chambers");
        BackportCapabilities.registerFeature("onetwentyone:breeze");
        BackportCapabilities.registerFeature("onetwentyone:bogged");
        BackportCapabilities.registerFeature("onetwentyone:armadillo");
        // Disabled mob features stop natural, structure and spawner spawns (handled by FrostBackportLib)
        BackportCapabilities.bindEntity("onetwentyone:breeze", id("breeze"));
        BackportCapabilities.bindEntity("onetwentyone:bogged", id("bogged"));
        BackportCapabilities.bindEntity("onetwentyone:armadillo", id("armadillo"));
        BackportCapabilities.registerFeature("onetwentyone:trims");
        BackportCapabilities.registerFeature("onetwentyone:sherds");
        BackportCapabilities.registerFeature("onetwentyone:music_discs");
        BackportCapabilities.registerFeature(PaleGarden.FEATURE);
        BackportCapabilities.bindEntity(PaleGarden.FEATURE, id("creaking"));
        BackportCapabilities.registerFeature(SpringToLife.FEATURE);
        BackportCapabilities.registerFeature(ChaseTheSkies.FEATURE);
        BackportCapabilities.registerFeature(LocatorBar.FEATURE);
        BackportCapabilities.registerFeature(CopperAge.FEATURE);
        BackportCapabilities.bindEntity(CopperAge.FEATURE, id("copper_golem"));
        BackportCapabilities.registerFeature(MountsOfMayhem.FEATURE);
        for (String mob : new String[]{"camel_husk", "parched", "nautilus", "zombie_nautilus"}) {
            BackportCapabilities.bindEntity(MountsOfMayhem.FEATURE, id(mob));
        }
        BackportCapabilities.bindEntity(ChaseTheSkies.FEATURE, id("happy_ghast"));
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ModEvents.ModBusEvents.registerSpawnRules();
            MountsOfMayhem.registerSpawnRules();
            SpringEvents.registerSpawnRules();
            ModNetwork.register();
            // Since 1.20.2 a villager gives the discount for its cure only once.
            ((GossipTypeAccessor) (Object) GossipType.MAJOR_POSITIVE).setMax(20);
            ModCreativeTabs.setup();
            ModBlocks.initCopperWeathering();
            ModEffects.registerBrewingRecipes();
            ArmorTrimApi.registerPattern(id("bolt"), ModItems.BOLT_ARMOR_TRIM_SMITHING_TEMPLATE);
            ArmorTrimApi.registerPattern(id("flow"), ModItems.FLOW_ARMOR_TRIM_SMITHING_TEMPLATE);
            if (ForgeRegistries.ITEMS.containsKey(Siblings.DECORATED_POT)) {
                ((ItemAccessor) ForgeRegistries.ITEMS.getValue(Siblings.DECORATED_POT)).setMaxStackSize(64);
            }
            if (ForgeRegistries.ITEMS.containsKey(Siblings.BRUSH)) {
                DispenserBlock.registerBehavior(ForgeRegistries.ITEMS.getValue(Siblings.BRUSH), new BrushDispenseBehavior());
            }
            DispenserBlock.registerBehavior(ModItems.WIND_CHARGE.get(), WindChargeItem.DISPENSE);
            ModStructures.setup();
            PaleGarden.setup();
            SpringToLife.setup();
            ChaseTheSkies.setup();
            CopperAge.setup();
            MountsOfMayhem.setup();
            WorldRules.setup();
            ArmorTrimApi.registerMaterial(id("resin"), ItemTags.createOptional(id("trim_resin")), 0xFC7812);
            ParrotAccessor.getMobSounds().put(ModEntities.BOGGED.get(), ModSounds.PARROT_IMITATE_BOGGED.get());
            ParrotAccessor.getMobSounds().put(ModEntities.BREEZE.get(), ModSounds.PARROT_IMITATE_BREEZE.get());
            ParrotAccessor.getMobSounds().put(PaleGarden.CREAKING.get(), ModSounds.PARROT_IMITATE_CREAKING.get());
            LOGGER.info("OneTwentyOneBackport initialized with FrostBackportLib!");
        });
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
