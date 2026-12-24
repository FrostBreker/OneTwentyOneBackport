package fr.frostbreker.onetwentyone.worldgen;

import com.google.common.collect.ImmutableList;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.worldgen.engine.Gen;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.SharedSeedRandom;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MutableBoundingBox;
import net.minecraft.util.registry.DynamicRegistries;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.provider.BiomeProvider;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraft.world.gen.feature.jigsaw.JigsawPattern;
import net.minecraft.world.gen.feature.jigsaw.JigsawPiece;
import net.minecraft.world.gen.feature.structure.AbstractVillagePiece;
import net.minecraft.world.gen.feature.structure.Structure;
import net.minecraft.world.gen.feature.structure.StructureStart;
import net.minecraft.world.gen.feature.template.TemplateManager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * The Trial Chambers of 1.21: a jigsaw structure whose mob spawners are drawn once for the whole structure
 * (one melee mob, one small mob and one archer) through the pool aliases. The world ends at 0 here, so they lie just
 * above the bedrock, deep enough to stay under the ground or the sea.
 */
public class TrialChamberStructure extends Structure<NoFeatureConfig> {
    private static final int SIZE = 20;
    private static final int MAX_DISTANCE = 116;
    private static final int LOWEST = 6;
    private static final int HIGHEST_START = 30;
    private static final int COVER = 4;
    private static final int SAMPLES = 40;

    public TrialChamberStructure() {
        super(NoFeatureConfig.CODEC);
    }

    @Override
    public GenerationStage.Decoration step() {
        return GenerationStage.Decoration.UNDERGROUND_STRUCTURES;
    }

    @Override
    protected boolean isFeatureChunk(ChunkGenerator generator, BiomeProvider biomes, long seed, SharedSeedRandom random, int chunkX, int chunkZ,
                                     Biome biome, ChunkPos chunkPos, NoFeatureConfig config) {
        return BackportCapabilities.isFeatureEnabled("onetwentyone:trial_chambers");
    }

    @Override
    public IStartFactory<NoFeatureConfig> getStartFactory() {
        return Start::new;
    }

    public static class Start extends StructureStart<NoFeatureConfig> {
        public Start(Structure<NoFeatureConfig> structure, int chunkX, int chunkZ, MutableBoundingBox bounds, int references, long seed) {
            super(structure, chunkX, chunkZ, bounds, references, seed);
        }

        @Override
        public void generatePieces(DynamicRegistries registries, ChunkGenerator generator, TemplateManager templates, int chunkX, int chunkZ,
                                   Biome biome, NoFeatureConfig none) {
            JsonObject config = Gen.json("/data/onetwentyone/gen/trial_chambers.json");
            Registry<JigsawPattern> pools = registries.registryOrThrow(Registry.TEMPLATE_POOL_REGISTRY);
            JigsawPattern pool = pools.get(new ResourceLocation(config.get("start_pool").getAsString()));
            if (pool == null) {
                return;
            }
            JigsawPiece element = pool.getRandomTemplate(this.random);
            BlockPos pos = new BlockPos(chunkX << 4, HIGHEST_START, chunkZ << 4);
            Rotation rotation = Rotation.getRandom(this.random);
            MutableBoundingBox box = element.getBoundingBox(templates, pos, rotation);
            // The ground is 64 blocks deep here: the rooms may not grow out of it. Under a sea the first room lies lower.
            int roof = lowestGround(generator, (box.x1 + box.x0) / 2, (box.z1 + box.z0) / 2) - COVER;
            int lower = Math.max(0, box.y1 + 1 - roof);
            if (box.y0 - lower < LOWEST) {
                return;
            }
            pos = pos.below(lower);
            box.move(0, -lower, 0);
            AbstractVillagePiece start = new AbstractVillagePiece(templates, element, pos, element.getGroundLevelDelta(), rotation, box);
            int x = (box.x1 + box.x0) / 2;
            int z = (box.z1 + box.z0) / 2;
            AxisAlignedBB limits = new AxisAlignedBB(x - MAX_DISTANCE, LOWEST, z - MAX_DISTANCE, x + MAX_DISTANCE + 1, roof + 1, z + MAX_DISTANCE + 1);
            List<AbstractVillagePiece> rooms = new ChamberAssembler(pools, templates, this.random, drawAliases(config, this.random), SIZE).assemble(start, limits);
            this.pieces.addAll(rooms);
            this.calculateBoundingBox();
            int ground = roof + COVER;
            for (AbstractVillagePiece room : ImmutableList.copyOf(rooms)) {
                MutableBoundingBox walls = room.getBoundingBox();
                if (walls.y1 > this.boundingBox.y1 - 12) {
                    ground = Math.min(ground, generator.getBaseHeight((walls.x0 + walls.x1) / 2, (walls.z0 + walls.z1) / 2, Heightmap.Type.OCEAN_FLOOR_WG));
                }
            }
            int lowest = LOWEST - this.boundingBox.y0;
            int highest = ground - COVER - this.boundingBox.y1;
            if (highest < lowest) {
                this.pieces.clear();
                return;
            }
            int rise = lowest + this.random.nextInt(Math.min(highest - lowest, 12) + 1);
            rooms.forEach(room -> room.move(0, rise, 0));
            this.calculateBoundingBox();
        }

        private static int lowestGround(ChunkGenerator generator, int x, int z) {
            int ground = 255;
            for (int dx = -SAMPLES; dx <= SAMPLES; dx += SAMPLES) {
                for (int dz = -SAMPLES; dz <= SAMPLES; dz += SAMPLES) {
                    ground = Math.min(ground, generator.getBaseHeight(x + dx, z + dz, Heightmap.Type.OCEAN_FLOOR_WG));
                }
            }
            return ground;
        }

        /** Draws one mob of each kind for the whole structure. */
        private static Map<ResourceLocation, ResourceLocation> drawAliases(JsonObject config, Random random) {
            Map<ResourceLocation, ResourceLocation> drawn = new HashMap<>();
            for (JsonElement group : config.getAsJsonArray("pool_aliases")) {
                int total = 0;
                for (JsonElement choice : group.getAsJsonArray()) {
                    total += choice.getAsJsonObject().get("weight").getAsInt();
                }
                int pick = random.nextInt(total);
                for (JsonElement choice : group.getAsJsonArray()) {
                    pick -= choice.getAsJsonObject().get("weight").getAsInt();
                    if (pick < 0) {
                        choice.getAsJsonObject().getAsJsonObject("pools").entrySet().forEach(pair ->
                                drawn.put(new ResourceLocation(pair.getKey()), new ResourceLocation(pair.getValue().getAsString())));
                        break;
                    }
                }
            }
            return drawn;
        }
    }
}
