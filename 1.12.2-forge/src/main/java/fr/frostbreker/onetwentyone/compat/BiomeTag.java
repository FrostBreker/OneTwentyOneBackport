package fr.frostbreker.onetwentyone.compat;

import fr.frostbreker.onetwentyone.common.gen.Gen;
import fr.frostbreker.onetwentyone.worldgen.BiomeNames;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;
import java.util.Set;

/** A list of biomes from the mod jar: this version has no tags for them. */
public final class BiomeTag {
    private final String name;
    private @Nullable Set<ResourceLocation> biomes;

    public BiomeTag(String name) {
        this.name = name;
    }

    public synchronized boolean contains(ResourceLocation biome) {
        if (this.biomes == null) {
            this.biomes = BiomeNames.resolve(Gen.json("/data/onetwentyone/tags/worldgen/biome/" + this.name + ".json").getAsJsonArray("values"));
        }
        return this.biomes.contains(biome);
    }
}
