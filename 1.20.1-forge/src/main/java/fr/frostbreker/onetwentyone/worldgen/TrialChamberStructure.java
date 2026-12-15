package fr.frostbreker.onetwentyone.worldgen;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import com.mojang.serialization.Codec;
import fr.frostbreker.onetwentyone.init.ModStructures;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/**
 * Minecraft 1.21 Trial Chambers structure: spawns underground around Y = -24 to -12.
 */
public class TrialChamberStructure extends Structure {
    public static final Codec<TrialChamberStructure> CODEC = simpleCodec(TrialChamberStructure::new);

    public TrialChamberStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        if (!BackportCapabilities.isFeatureEnabled("onetwentyone:trial_chambers")) return Optional.empty();
        int x = context.chunkPos().getMinBlockX();
        int z = context.chunkPos().getMinBlockZ();
        int y = -24 + context.random().nextInt(12);
        return Optional.of(new GenerationStub(new net.minecraft.core.BlockPos(x, y, z), builder -> {
            builder.addPiece(new TrialChamberPiece(x, y, z));
        }));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.TRIAL_CHAMBER.get();
    }
}
