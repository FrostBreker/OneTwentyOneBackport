package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.worldgen.TrialChamberConfiguration;
import fr.frostbreker.onetwentyone.worldgen.TrialChamberPiece;
import fr.frostbreker.onetwentyone.worldgen.TrialChamberPoolElement;
import fr.frostbreker.onetwentyone.worldgen.TrialChamberStructure;
import net.minecraft.core.Registry;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElementType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModStructures {
    public static final DeferredRegister<StructureFeature<?>> STRUCTURES =
            DeferredRegister.create(ForgeRegistries.STRUCTURE_FEATURES, OneTwentyOneMod.MOD_ID);

    public static final DeferredRegister<StructurePieceType> PIECES =
            DeferredRegister.create(Registry.STRUCTURE_PIECE_REGISTRY, OneTwentyOneMod.MOD_ID);

    public static final DeferredRegister<StructurePoolElementType<?>> POOL_ELEMENTS =
            DeferredRegister.create(Registry.STRUCTURE_POOL_ELEMENT_REGISTRY, OneTwentyOneMod.MOD_ID);

    public static final RegistryObject<StructureFeature<TrialChamberConfiguration>> TRIAL_CHAMBER =
            STRUCTURES.register("trial_chambers", TrialChamberStructure::new);

    public static final RegistryObject<StructurePieceType> TRIAL_CHAMBER_PIECE =
            PIECES.register("trial_chambers", () -> TrialChamberPiece::new);

    public static final RegistryObject<StructurePoolElementType<TrialChamberPoolElement>> TRIAL_CHAMBER_ELEMENT =
            POOL_ELEMENTS.register("trial_chambers", () -> () -> TrialChamberPoolElement.CODEC);

    private ModStructures() {
    }

    public static void register(IEventBus eventBus) {
        STRUCTURES.register(eventBus);
        PIECES.register(eventBus);
        POOL_ELEMENTS.register(eventBus);
    }
}
