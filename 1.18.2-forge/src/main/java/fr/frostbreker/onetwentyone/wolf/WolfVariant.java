package fr.frostbreker.onetwentyone.wolf;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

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

    public static WolfVariant forBiome(Holder<Biome> biome) {
        if (biome.is(Biomes.FOREST)) {
            return WOODS;
        } else if (biome.is(BiomeTags.IS_BADLANDS)) {
            return STRIPED;
        } else if (biome.is(Biomes.GROVE)) {
            return SNOWY;
        } else if (biome.is(BiomeTags.IS_JUNGLE)) {
            return RUSTY;
        } else if (Biome.getBiomeCategory(biome) == Biome.BiomeCategory.SAVANNA) {
            return SPOTTED;
        } else if (biome.is(Biomes.OLD_GROWTH_SPRUCE_TAIGA)) {
            return CHESTNUT;
        } else if (biome.is(Biomes.SNOWY_TAIGA)) {
            return ASHEN;
        }
        return biome.is(Biomes.OLD_GROWTH_PINE_TAIGA) ? BLACK : PALE;
    }
}
