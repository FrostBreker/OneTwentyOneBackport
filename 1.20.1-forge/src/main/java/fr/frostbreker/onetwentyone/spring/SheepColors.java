package fr.frostbreker.onetwentyone.spring;

import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.biome.Biome;

/** The wool of the sheep that the world spawns: mostly white, brown or black after the climate. */
public final class SheepColors {
    private SheepColors() {
    }

    public static DyeColor pick(Holder<Biome> biome, RandomSource random) {
        return switch (Climate.of(biome)) {
            case WARM -> pick(random, DyeColor.BROWN, DyeColor.GRAY, DyeColor.LIGHT_GRAY, DyeColor.WHITE, DyeColor.BLACK);
            case COLD -> pick(random, DyeColor.BLACK, DyeColor.LIGHT_GRAY, DyeColor.GRAY, DyeColor.WHITE, DyeColor.BROWN);
            case TEMPERATE -> pick(random, DyeColor.WHITE, DyeColor.BLACK, DyeColor.GRAY, DyeColor.LIGHT_GRAY, DyeColor.BROWN);
        };
    }

    private static DyeColor pick(RandomSource random, DyeColor common, DyeColor first, DyeColor second, DyeColor third, DyeColor rare) {
        int roll = random.nextInt(100);
        if (roll < 5) {
            return first;
        } else if (roll < 10) {
            return second;
        } else if (roll < 15) {
            return third;
        } else if (roll < 18) {
            return rare;
        }
        return random.nextInt(500) == 0 ? DyeColor.PINK : common;
    }
}
