package fr.frostbreker.onetwentyone.worldgen;

import com.mojang.serialization.Codec;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.worldgen.engine.GenFeatures;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.IFeatureConfig;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/** Runs a feature of the later versions, with its own placement, on a chunk. */
public class EngineFeature extends Feature<EngineFeature.Config> {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, OneTwentyOneMod.MOD_ID);
    /** Made at once: the biomes, which are registered before the features, need it. */
    private static final EngineFeature ENGINE = new EngineFeature();

    static {
        FEATURES.register("engine", () -> ENGINE);
    }

    private static final Map<ResourceLocation, ConfiguredFeature<?, ?>> CONFIGURED = new HashMap<>();

    private EngineFeature() {
        super(Config.CODEC);
    }

    public static synchronized ConfiguredFeature<?, ?> of(ResourceLocation id) {
        return CONFIGURED.computeIfAbsent(id, key -> ENGINE.configured(new Config(key)));
    }

    @Override
    public boolean place(ISeedReader level, ChunkGenerator generator, Random random, BlockPos pos, Config config) {
        return GenFeatures.placeSafely(config.id.toString(), level, random, new BlockPos(pos.getX() >> 4 << 4, 0, pos.getZ() >> 4 << 4));
    }

    static final class Config implements IFeatureConfig {
        private static final Codec<Config> CODEC = ResourceLocation.CODEC.fieldOf("feature").xmap(Config::new, config -> config.id).codec();
        private final ResourceLocation id;

        private Config(ResourceLocation id) {
            this.id = id;
        }
    }
}
