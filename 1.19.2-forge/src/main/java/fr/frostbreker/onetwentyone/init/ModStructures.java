package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.worldgen.TrialChamberPiece;
import fr.frostbreker.onetwentyone.worldgen.TrialChamberStructure;
import net.minecraft.core.Registry;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModStructures {
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registry.STRUCTURE_TYPE_REGISTRY, OneTwentyOneMod.MOD_ID);

    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECES =
            DeferredRegister.create(Registry.STRUCTURE_PIECE_REGISTRY, OneTwentyOneMod.MOD_ID);

    public static final RegistryObject<StructureType<TrialChamberStructure>> TRIAL_CHAMBER =
            STRUCTURE_TYPES.register("trial_chambers", () -> () -> TrialChamberStructure.CODEC);

    public static final RegistryObject<StructurePieceType> TRIAL_CHAMBER_PIECE =
            STRUCTURE_PIECES.register("trial_chamber_piece", () -> TrialChamberPiece::new);

    private ModStructures() {
    }

    public static void register(IEventBus eventBus) {
        STRUCTURE_TYPES.register(eventBus);
        STRUCTURE_PIECES.register(eventBus);
    }
}
