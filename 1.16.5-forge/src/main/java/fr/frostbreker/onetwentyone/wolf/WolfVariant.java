package fr.frostbreker.onetwentyone.wolf;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;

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

    public static WolfVariant forBiome(IWorld level, BlockPos pos) {
        RegistryKey<Biome> key = level.getBiomeName(pos).orElse(Biomes.PLAINS);
        Biome.Category category = level.getBiome(pos).getBiomeCategory();
        if (key == Biomes.FOREST) {
            return WOODS;
        } else if (category == Biome.Category.MESA) {
            return STRIPED;
        } else if (category == Biome.Category.JUNGLE) {
            return RUSTY;
        } else if (category == Biome.Category.SAVANNA) {
            return SPOTTED;
        } else if (key == Biomes.GIANT_SPRUCE_TAIGA || key == Biomes.GIANT_SPRUCE_TAIGA_HILLS) {
            return CHESTNUT;
        } else if (key == Biomes.SNOWY_TAIGA || key == Biomes.SNOWY_TAIGA_HILLS || key == Biomes.SNOWY_TAIGA_MOUNTAINS) {
            return ASHEN;
        } else if (key == Biomes.GIANT_TREE_TAIGA || key == Biomes.GIANT_TREE_TAIGA_HILLS) {
            return BLACK;
        }
        // The grove of version 1.18, from another mod.
        return key.location().getPath().equals("grove") ? SNOWY : PALE;
    }
}
