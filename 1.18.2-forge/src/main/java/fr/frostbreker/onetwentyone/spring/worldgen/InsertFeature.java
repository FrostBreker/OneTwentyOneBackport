package fr.frostbreker.onetwentyone.spring.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.worldgen.biome.BiomeBuilder;
import fr.frostbreker.onetwentyone.worldgen.biome.BiomeChange;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.List;

/** Adds a feature before the first of some others, or at the end. The same order in every biome keeps the generator free of cycles. */
public record InsertFeature(String enabledBy, HolderSet<Biome> biomes, Holder<PlacedFeature> feature, List<ResourceKey<PlacedFeature>> before) implements BiomeChange {
    public static final Codec<InsertFeature> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("enabled_by").forGetter(InsertFeature::enabledBy),
            Biome.LIST_CODEC.fieldOf("biomes").forGetter(InsertFeature::biomes),
            PlacedFeature.CODEC.fieldOf("feature").forGetter(InsertFeature::feature),
            ResourceKey.codec(Registry.PLACED_FEATURE_REGISTRY).listOf().fieldOf("before").forGetter(InsertFeature::before)).apply(instance, InsertFeature::new));

    @Override
    public void modify(Holder<Biome> biome, BiomeBuilder builder) {
        if (this.biomes.contains(biome) && BackportCapabilities.isFeatureEnabled(this.enabledBy)) {
            List<Holder<PlacedFeature>> features = builder.getFeatures(GenerationStep.Decoration.VEGETAL_DECORATION);
            int index = 0;
            while (index < features.size() && this.before.stream().noneMatch(features.get(index)::is)) {
                index++;
            }
            features.add(index, this.feature);
        }
    }
}
