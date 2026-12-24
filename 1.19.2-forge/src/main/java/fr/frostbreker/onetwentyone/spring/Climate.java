package fr.frostbreker.onetwentyone.spring;

import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;

import java.util.Locale;

/** The three looks of pigs, cows and chickens since 1.21.5. */
public enum Climate {
    TEMPERATE,
    WARM,
    COLD;

    public String id() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    /** Reads a name with or without its namespace. An animal of an older world has none and is temperate. */
    public static Climate byName(String name) {
        String id = name.substring(name.indexOf(':') + 1);
        return id.equals("warm") ? WARM : id.equals("cold") ? COLD : TEMPERATE;
    }

    public static Climate of(Holder<Biome> biome) {
        return biome.is(SpringToLife.WARM_ANIMALS) ? WARM : biome.is(SpringToLife.COLD_ANIMALS) ? COLD : TEMPERATE;
    }
}
