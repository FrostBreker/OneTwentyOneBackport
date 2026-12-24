package fr.frostbreker.onetwentyone.worldgen.biome;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.Locale;

/** Adds features to some biomes, or takes them away. */
public record FeatureChange(boolean add, HolderSet<Biome> biomes, HolderSet<PlacedFeature> features, GenerationStep.Decoration step) implements BiomeChange {
    private static final Codec<GenerationStep.Decoration> STEP = Codec.STRING.xmap(
            name -> GenerationStep.Decoration.valueOf(name.toUpperCase(Locale.ROOT)), step -> step.name().toLowerCase(Locale.ROOT));

    static Codec<FeatureChange> codec(boolean add) {
        return RecordCodecBuilder.create(instance -> instance.group(
                Biome.LIST_CODEC.fieldOf("biomes").forGetter(FeatureChange::biomes),
                PlacedFeature.LIST_CODEC.fieldOf("features").forGetter(FeatureChange::features),
                STEP.fieldOf(add ? "step" : "steps").forGetter(FeatureChange::step))
                .apply(instance, (biomes, features, step) -> new FeatureChange(add, biomes, features, step)));
    }

    @Override
    public void modify(Holder<Biome> biome, BiomeBuilder builder) {
        if (this.biomes.contains(biome)) {
            if (this.add) {
                this.features.forEach(builder.getFeatures(this.step)::add);
            } else {
                builder.getFeatures(this.step).removeIf(this.features::contains);
            }
        }
    }
}
