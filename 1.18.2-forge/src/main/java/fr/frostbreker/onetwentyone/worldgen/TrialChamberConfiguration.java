package fr.frostbreker.onetwentyone.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** The size and the rooms of the Trial Chambers. */
public record TrialChamberConfiguration(Holder<StructureTemplatePool> startPool, int size, HeightProvider startHeight, int maxDistance, int padding,
                                        List<List<AliasChoice>> aliases) implements FeatureConfiguration {
    /** One choice of a draw: the pools to use in place of the alias names. */
    public record AliasChoice(int weight, Map<ResourceLocation, ResourceLocation> pools) {
        public static final Codec<AliasChoice> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("weight").forGetter(AliasChoice::weight),
                Codec.unboundedMap(ResourceLocation.CODEC, ResourceLocation.CODEC).fieldOf("pools").forGetter(AliasChoice::pools)
        ).apply(instance, AliasChoice::new));
    }

    public static final Codec<TrialChamberConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(TrialChamberConfiguration::startPool),
            Codec.INT.fieldOf("size").forGetter(TrialChamberConfiguration::size),
            HeightProvider.CODEC.fieldOf("start_height").forGetter(TrialChamberConfiguration::startHeight),
            Codec.INT.fieldOf("max_distance_from_center").forGetter(TrialChamberConfiguration::maxDistance),
            Codec.INT.fieldOf("dimension_padding").forGetter(TrialChamberConfiguration::padding),
            AliasChoice.CODEC.listOf().listOf().fieldOf("pool_aliases").forGetter(TrialChamberConfiguration::aliases)
    ).apply(instance, TrialChamberConfiguration::new));

    /** Draws one mob of each kind for the whole structure. */
    Map<ResourceLocation, ResourceLocation> drawAliases(Random random) {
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
}
