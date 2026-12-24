package fr.frostbreker.onetwentyone.mixin;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeGenerationSettings;
import net.minecraft.world.biome.MobSpawnInfo;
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
    MobSpawnInfo getMobSettings();

    @Mutable
    @Accessor
    void setMobSettings(MobSpawnInfo settings);
}
