package fr.frostbreker.onetwentyone.spring.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.worldgen.biome.BiomeBuilder;
import fr.frostbreker.onetwentyone.worldgen.biome.BiomeChange;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.Map;

/** Puts features in the place of others in every biome that has them, so the order of the features stays the same. */
public record ReplaceFeatures(String enabledBy, Map<ResourceKey<PlacedFeature>, Holder<PlacedFeature>> features) implements BiomeChange {
    public static final Codec<ReplaceFeatures> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("enabled_by").forGetter(ReplaceFeatures::enabledBy),
            Codec.unboundedMap(ResourceKey.codec(Registry.PLACED_FEATURE_REGISTRY), PlacedFeature.CODEC).fieldOf("features").forGetter(ReplaceFeatures::features))
            .apply(instance, ReplaceFeatures::new));

    @Override
    public void modify(Holder<Biome> biome, BiomeBuilder builder) {
        if (BackportCapabilities.isFeatureEnabled(this.enabledBy)) {
            builder.getFeatures(GenerationStep.Decoration.VEGETAL_DECORATION)
                    .replaceAll(feature -> feature.unwrapKey().map(this.features::get).orElse(feature));
        }
    }
}
