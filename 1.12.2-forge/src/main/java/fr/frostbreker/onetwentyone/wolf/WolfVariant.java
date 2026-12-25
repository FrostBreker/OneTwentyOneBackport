package fr.frostbreker.onetwentyone.wolf;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.init.Biomes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeMesa;
import net.minecraftforge.common.BiomeDictionary;

import java.util.Locale;

/** The nine coats of the wolf since 1.20.5. The pale one is the wolf of the older versions. */
public enum WolfVariant {
    PALE,
    WOODS,
    STRIPED,
    SNOWY,
    RUSTY,
    SPOTTED,
    CHESTNUT,
    ASHEN,
    BLACK;

    private final ResourceLocation wild = this.texture("");
    private final ResourceLocation tame = this.texture("_tame");
    private final ResourceLocation angry = this.texture("_angry");

    private ResourceLocation texture(String mood) {
        return OneTwentyOneMod.id("textures/entity/wolf/wolf_" + this.id() + mood + ".png");
    }

    public String id() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    public ResourceLocation texture(boolean isTame, boolean isAngry) {
        return isTame ? this.tame : isAngry ? this.angry : this.wild;
    }

    /** Reads a name with or without its namespace. */
    public static WolfVariant byName(String name) {
        String id = name.substring(name.indexOf(':') + 1);
        for (WolfVariant variant : values()) {
            if (variant.id().equals(id)) {
                return variant;
            }
        }
        return PALE;
    }

    public static WolfVariant forBiome(World level, BlockPos pos) {
        Biome biome = level.getBiome(pos);
        if (biome == Biomes.FOREST || biome == Biomes.FOREST_HILLS) {
            return WOODS;
        } else if (biome instanceof BiomeMesa || BiomeDictionary.hasType(biome, BiomeDictionary.Type.MESA)) {
            return STRIPED;
        } else if (BiomeDictionary.hasType(biome, BiomeDictionary.Type.JUNGLE)) {
            return RUSTY;
        } else if (BiomeDictionary.hasType(biome, BiomeDictionary.Type.SAVANNA)) {
            return SPOTTED;
        } else if (biome == Biomes.MUTATED_REDWOOD_TAIGA || biome == Biomes.MUTATED_REDWOOD_TAIGA_HILLS) {
            return CHESTNUT;
        } else if (biome == Biomes.COLD_TAIGA || biome == Biomes.COLD_TAIGA_HILLS || biome == Biomes.MUTATED_TAIGA_COLD) {
            return ASHEN;
        } else if (biome == Biomes.REDWOOD_TAIGA || biome == Biomes.REDWOOD_TAIGA_HILLS) {
            return BLACK;
        }
        // The grove of version 1.18, from another mod.
        return biome.getRegistryName().getPath().equals("grove") ? SNOWY : PALE;
    }
}
