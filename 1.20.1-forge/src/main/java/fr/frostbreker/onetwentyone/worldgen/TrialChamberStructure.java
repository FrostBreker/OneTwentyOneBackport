package fr.frostbreker.onetwentyone.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.init.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.EmptyPoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The Trial Chambers of 1.21: a jigsaw structure whose mob spawners are drawn once for the whole structure
 * (one melee mob, one small mob and one archer) through the pool aliases.
 */
public class TrialChamberStructure extends Structure {
    /** One choice of a draw: the pools to use in place of the alias names. */
    public record AliasChoice(int weight, Map<ResourceLocation, ResourceLocation> pools) {
        public static final Codec<AliasChoice> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("weight").forGetter(AliasChoice::weight),
                Codec.unboundedMap(ResourceLocation.CODEC, ResourceLocation.CODEC).fieldOf("pools").forGetter(AliasChoice::pools)
        ).apply(instance, AliasChoice::new));
    }

    public static final Codec<TrialChamberStructure> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            settingsCodec(instance),
            StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(s -> s.startPool),
            Codec.INT.fieldOf("size").forGetter(s -> s.size),
            HeightProvider.CODEC.fieldOf("start_height").forGetter(s -> s.startHeight),
            Codec.INT.fieldOf("max_distance_from_center").forGetter(s -> s.maxDistance),
            Codec.INT.fieldOf("dimension_padding").forGetter(s -> s.padding),
            AliasChoice.CODEC.listOf().listOf().fieldOf("pool_aliases").forGetter(s -> s.aliases)
    ).apply(instance, TrialChamberStructure::new));

    private final Holder<StructureTemplatePool> startPool;
    private final int size;
    private final HeightProvider startHeight;
    private final int maxDistance;
    private final int padding;
    private final List<List<AliasChoice>> aliases;

    public TrialChamberStructure(StructureSettings settings, Holder<StructureTemplatePool> startPool, int size, HeightProvider startHeight,
                                 int maxDistance, int padding, List<List<AliasChoice>> aliases) {
        super(settings);
        this.startPool = startPool;
        this.size = size;
        this.startHeight = startHeight;
        this.maxDistance = maxDistance;
        this.padding = padding;
        this.aliases = aliases;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        if (!BackportCapabilities.isFeatureEnabled("onetwentyone:trial_chambers")) {
            return Optional.empty();
        }
        RandomSource random = context.random();
        LevelHeightAccessor heights = context.heightAccessor();
        int y = startHeight.sample(random, new WorldGenerationContext(context.chunkGenerator(), heights));
        BlockPos pos = new BlockPos(context.chunkPos().getMinBlockX(), y, context.chunkPos().getMinBlockZ());
        Rotation rotation = Rotation.getRandom(random);
        StructurePoolElement element = startPool.value().getRandomTemplate(random);
        if (element == EmptyPoolElement.INSTANCE) {
            return Optional.empty();
        }
        PoolElementStructurePiece start = new PoolElementStructurePiece(context.structureTemplateManager(), element, pos,
                element.getGroundLevelDelta(), rotation, element.getBoundingBox(context.structureTemplateManager(), pos, rotation));
        BoundingBox box = start.getBoundingBox();
        int x = (box.maxX() + box.minX()) / 2;
        int z = (box.maxZ() + box.minZ()) / 2;
        start.move(0, y - box.minY() - start.getGroundLevelDelta(), 0);
        return Optional.of(new GenerationStub(new BlockPos(x, y, z), builder -> {
            AABB limits = new AABB(x - maxDistance, Math.max(y - maxDistance, heights.getMinBuildHeight() + padding), z - maxDistance,
                    x + maxDistance + 1, Math.min(y + maxDistance + 1, heights.getMaxBuildHeight() - padding), z + maxDistance + 1);
            new ChamberAssembler(context.registryAccess().registryOrThrow(Registries.TEMPLATE_POOL), context.structureTemplateManager(),
                    random, drawAliases(random), size).assemble(start, limits).forEach(builder::addPiece);
        }));
    }

    private Map<ResourceLocation, ResourceLocation> drawAliases(RandomSource random) {
        Map<ResourceLocation, ResourceLocation> drawn = new HashMap<>();
        for (List<AliasChoice> choices : aliases) {
            int pick = random.nextInt(choices.stream().mapToInt(AliasChoice::weight).sum());
            for (AliasChoice choice : choices) {
                pick -= choice.weight();
                if (pick < 0) {
                    drawn.putAll(choice.pools());
                    break;
                }
            }
        }
        return drawn;
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.TRIAL_CHAMBER.get();
    }
}
