package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.worldgen.TrialChamberFeature;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.WorldGenRegistries;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.IFeatureConfig;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraft.world.gen.placement.ChanceConfig;
import net.minecraft.world.gen.placement.Placement;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModStructures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, OneTwentyOneMod.MOD_ID);

    public static final RegistryObject<Feature<NoFeatureConfig>> TRIAL_CHAMBER_FEATURE =
            FEATURES.register("trial_chambers", () -> new TrialChamberFeature(NoFeatureConfig.CODEC));

    public static ConfiguredFeature<?, ?> TRIAL_CHAMBER_CONFIGURED;

    private ModStructures() {}

    public static void initConfiguredFeatures() {
        TRIAL_CHAMBER_CONFIGURED = Registry.register(
                WorldGenRegistries.CONFIGURED_FEATURE,
                OneTwentyOneMod.id("trial_chambers"),
                TRIAL_CHAMBER_FEATURE.get().configured(IFeatureConfig.NONE)
                        .decorated(Placement.CHANCE.configured(new ChanceConfig(180))));
    }

    public static void register(IEventBus eventBus) {
        FEATURES.register(eventBus);
    }
}
