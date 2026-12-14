package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.worldgen.TrialChamberFeature;
import net.minecraft.core.Holder;
import net.minecraft.data.worldgen.features.FeatureUtils;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

public final class ModStructures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, OneTwentyOneMod.MOD_ID);

    public static final RegistryObject<Feature<NoneFeatureConfiguration>> TRIAL_CHAMBER_FEATURE =
            FEATURES.register("trial_chambers", () -> new TrialChamberFeature(NoneFeatureConfiguration.CODEC));

    public static Holder<PlacedFeature> TRIAL_CHAMBER_PLACED;

    private ModStructures() {
    }

    public static void initPlacedFeatures() {
        Holder<ConfiguredFeature<NoneFeatureConfiguration, ?>> configured = FeatureUtils.register(
                OneTwentyOneMod.MOD_ID + ":trial_chambers",
                TRIAL_CHAMBER_FEATURE.get(),
                NoneFeatureConfiguration.INSTANCE);
        TRIAL_CHAMBER_PLACED = PlacementUtils.register(
                OneTwentyOneMod.MOD_ID + ":trial_chambers",
                configured,
                List.of(RarityFilter.onAverageOnceEvery(180), InSquarePlacement.spread()));
    }

    public static void register(IEventBus eventBus) {
        FEATURES.register(eventBus);
    }
}
