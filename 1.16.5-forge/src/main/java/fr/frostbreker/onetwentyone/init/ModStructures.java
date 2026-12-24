package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import fr.frostbreker.onetwentyone.worldgen.EngineFeature;
import fr.frostbreker.onetwentyone.worldgen.TrialChamberPoolElement;
import fr.frostbreker.onetwentyone.worldgen.TrialChamberStructure;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.WorldGenRegistries;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.feature.IFeatureConfig;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraft.world.gen.feature.StructureFeature;
import net.minecraft.world.gen.feature.jigsaw.IJigsawDeserializer;
import net.minecraft.world.gen.feature.structure.Structure;
import net.minecraft.world.gen.settings.StructureSeparationSettings;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Map;

/** The structure of the mod and its place in the generation of the game. */
public final class ModStructures {
    private static final DeferredRegister<Structure<?>> STRUCTURES = DeferredRegister.create(ForgeRegistries.STRUCTURE_FEATURES, OneTwentyOneMod.MOD_ID);
    public static final RegistryObject<TrialChamberStructure> TRIAL_CHAMBER = STRUCTURES.register("trial_chambers", TrialChamberStructure::new);
    public static final IJigsawDeserializer<TrialChamberPoolElement> TRIAL_CHAMBER_ELEMENT = Registry.register(Registry.STRUCTURE_POOL_ELEMENT,
            OneTwentyOneMod.id("trial_chambers"), () -> TrialChamberPoolElement.CODEC);
    private static StructureFeature<NoFeatureConfig, ? extends Structure<NoFeatureConfig>> chambers;

    private ModStructures() {
    }

    public static void register(IEventBus eventBus) {
        STRUCTURES.register(eventBus);
        EngineFeature.FEATURES.register(eventBus);
        MinecraftForge.EVENT_BUS.register(ModStructures.class);
    }

    public static void setup() {
        TrialChamberStructure structure = TRIAL_CHAMBER.get();
        Structure.STRUCTURES_REGISTRY.put(TRIAL_CHAMBER.getId().toString(), structure);
        WorldGenRegistries.NOISE_GENERATOR_SETTINGS.entrySet().forEach(entry ->
                entry.getValue().structureSettings().structureConfig().put(structure, separation()));
        chambers = Registry.register(WorldGenRegistries.CONFIGURED_STRUCTURE_FEATURE, TRIAL_CHAMBER.getId(), structure.configured(IFeatureConfig.NONE));
        PaleGarden.FEATURES_OF_BIOME.forEach(name -> Registry.register(WorldGenRegistries.CONFIGURED_FEATURE, OneTwentyOneMod.id(name), EngineFeature.of(OneTwentyOneMod.id(name))));
    }

    private static StructureSeparationSettings separation() {
        return new StructureSeparationSettings(34, 12, 94251327);
    }

    @SubscribeEvent
    public static void onBiomeLoading(BiomeLoadingEvent event) {
        Biome.Category category = event.getCategory();
        if (chambers != null && event.getName() != null && !event.getName().getPath().equals("deep_dark")
                && category != Biome.Category.NETHER && category != Biome.Category.THEEND && category != Biome.Category.NONE) {
            event.getGeneration().addStructureStart(chambers);
        }
    }

    /** Worlds whose generator settings were saved before the mod was added do not list the structure. */
    @SubscribeEvent
    public static void onWorldLoad(WorldEvent.Load event) {
        if (event.getWorld() instanceof ServerWorld level && level.dimension() == World.OVERWORLD) {
            Map<Structure<?>, StructureSeparationSettings> map = level.getChunkSource().generator.getSettings().structureConfig();
            if (!map.containsKey(TRIAL_CHAMBER.get())) {
                map.put(TRIAL_CHAMBER.get(), separation());
            }
        }
    }

    public static boolean isInChambers(ServerWorld level, BlockPos pos) {
        return level.structureFeatureManager().getStructureAt(pos, true, TRIAL_CHAMBER.get()).isValid();
    }

    /** Only the trial spawners bring monsters to the chambers. */
    @SubscribeEvent
    public static void onSpawnList(WorldEvent.PotentialSpawns event) {
        if (event.getWorld() instanceof ServerWorld level && isInChambers(level, event.getPos())) {
            event.setCanceled(true);
        }
    }
}
