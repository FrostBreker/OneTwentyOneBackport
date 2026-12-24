package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.worldgen.TrialChamberPoolElement;
import fr.frostbreker.onetwentyone.worldgen.TrialChamberStructure;
import net.minecraft.core.Registry;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElementType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModStructures {
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registry.STRUCTURE_TYPE_REGISTRY, OneTwentyOneMod.MOD_ID);

    public static final DeferredRegister<StructurePoolElementType<?>> POOL_ELEMENTS =
            DeferredRegister.create(Registry.STRUCTURE_POOL_ELEMENT_REGISTRY, OneTwentyOneMod.MOD_ID);

    public static final RegistryObject<StructureType<TrialChamberStructure>> TRIAL_CHAMBER =
            STRUCTURE_TYPES.register("trial_chambers", () -> () -> TrialChamberStructure.CODEC);

    public static final RegistryObject<StructurePoolElementType<TrialChamberPoolElement>> TRIAL_CHAMBER_ELEMENT =
            POOL_ELEMENTS.register("trial_chambers", () -> () -> TrialChamberPoolElement.CODEC);

    private ModStructures() {
    }

    public static void register(IEventBus eventBus) {
        STRUCTURE_TYPES.register(eventBus);
        POOL_ELEMENTS.register(eventBus);
    }
}
