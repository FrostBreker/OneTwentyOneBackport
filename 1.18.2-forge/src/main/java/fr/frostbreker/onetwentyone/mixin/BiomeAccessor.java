package fr.frostbreker.onetwentyone.mixin;

import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.MobSpawnSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Biome.class)
public interface BiomeAccessor {
    @Accessor
    BiomeGenerationSettings getGenerationSettings();

    @Mutable
    @Accessor
    void setGenerationSettings(BiomeGenerationSettings settings);

    @Accessor
    MobSpawnSettings getMobSettings();

    @Mutable
    @Accessor
    void setMobSettings(MobSpawnSettings settings);
}
