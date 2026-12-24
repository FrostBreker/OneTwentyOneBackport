package fr.frostbreker.onetwentyone.compat;

import fr.frostbreker.onetwentyone.worldgen.BiomeNames;
import fr.frostbreker.onetwentyone.worldgen.engine.Gen;
import net.minecraft.util.ResourceLocation;

import java.util.Set;

/** A list of biomes from the mod jar: this version has no tags for them. */
public final class BiomeTag {
    private final String name;
    private Set<ResourceLocation> biomes;

    public BiomeTag(String name) {
        this.name = name;
    }

    public synchronized boolean contains(ResourceLocation biome) {
        if (this.biomes == null) {
            this.biomes = BiomeNames.resolve(Gen.json("/data/onetwentyone/tags/worldgen/biome/" + this.name + ".json").get("values"));
        }
        return this.biomes.contains(biome);
    }
}
