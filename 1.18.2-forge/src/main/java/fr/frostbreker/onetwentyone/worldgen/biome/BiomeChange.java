package fr.frostbreker.onetwentyone.worldgen.biome;

import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;

/** One change of the biomes, read from a file. */
public interface BiomeChange {
    void modify(Holder<Biome> biome, BiomeBuilder builder);
}
