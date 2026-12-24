package fr.frostbreker.onetwentyone.worldgen;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pieces.PieceGenerator;
import net.minecraft.world.level.levelgen.structure.pieces.PieceGeneratorSupplier;
import net.minecraft.world.level.levelgen.structure.pools.EmptyPoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.phys.AABB;

import java.util.Optional;

/**
 * The Trial Chambers of 1.21: a jigsaw structure whose mob spawners are drawn once for the whole structure
 * (one melee mob, one small mob and one archer) through the pool aliases.
 */
public class TrialChamberStructure extends StructureFeature<TrialChamberConfiguration> {
    public TrialChamberStructure() {
        super(TrialChamberConfiguration.CODEC, TrialChamberStructure::createGenerator);
    }

    @Override
    public GenerationStep.Decoration step() {
        return GenerationStep.Decoration.UNDERGROUND_STRUCTURES;
    }

    private static Optional<PieceGenerator<TrialChamberConfiguration>> createGenerator(PieceGeneratorSupplier.Context<TrialChamberConfiguration> context) {
        if (!BackportCapabilities.isFeatureEnabled("onetwentyone:trial_chambers")) {
            return Optional.empty();
        }
        TrialChamberConfiguration config = context.config();
        WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(0L));
        random.setLargeFeatureSeed(context.seed(), context.chunkPos().x, context.chunkPos().z);
        LevelHeightAccessor heights = context.heightAccessor();
        int y = config.startHeight().sample(random, new WorldGenerationContext(context.chunkGenerator(), heights));
        BlockPos pos = new BlockPos(context.chunkPos().getMinBlockX(), y, context.chunkPos().getMinBlockZ());
        Rotation rotation = Rotation.getRandom(random);
        StructurePoolElement element = config.startPool().value().getRandomTemplate(random);
        if (element == EmptyPoolElement.INSTANCE) {
            return Optional.empty();
        }
        TrialChamberPiece start = new TrialChamberPiece(context.structureManager(), element, pos,
                element.getGroundLevelDelta(), rotation, element.getBoundingBox(context.structureManager(), pos, rotation));
        BoundingBox box = start.getBoundingBox();
        int x = (box.maxX() + box.minX()) / 2;
        int z = (box.maxZ() + box.minZ()) / 2;
        if (!context.validBiome().test(context.chunkGenerator().getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z)))) {
            return Optional.empty();
        }
        start.move(0, y - box.minY() - start.getGroundLevelDelta(), 0);
        return Optional.of((builder, generation) -> {
            AABB limits = new AABB(x - config.maxDistance(), Math.max(y - config.maxDistance(), heights.getMinBuildHeight() + config.padding()), z - config.maxDistance(),
                    x + config.maxDistance() + 1, Math.min(y + config.maxDistance() + 1, heights.getMaxBuildHeight() - config.padding()), z + config.maxDistance() + 1);
            new ChamberAssembler(context.registryAccess().registryOrThrow(Registry.TEMPLATE_POOL_REGISTRY), context.structureManager(),
                    random, config.drawAliases(random), config.size()).assemble(start, limits).forEach(builder::addPiece);
        });
    }
}
