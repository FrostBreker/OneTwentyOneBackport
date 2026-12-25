package fr.frostbreker.onetwentyone.spring;

import net.minecraft.item.EnumDyeColor;
import net.minecraft.util.ResourceLocation;

import java.util.Random;

/** The wool of the sheep that the world spawns: mostly white, brown or black after the climate. */
public final class SheepColors {
    private SheepColors() {
    }

    public static EnumDyeColor pick(ResourceLocation biome, Random random) {
        return switch (Climate.of(biome)) {
            case WARM -> pick(random, EnumDyeColor.BROWN, EnumDyeColor.GRAY, EnumDyeColor.SILVER, EnumDyeColor.WHITE, EnumDyeColor.BLACK);
            case COLD -> pick(random, EnumDyeColor.BLACK, EnumDyeColor.SILVER, EnumDyeColor.GRAY, EnumDyeColor.WHITE, EnumDyeColor.BROWN);
            case TEMPERATE -> pick(random, EnumDyeColor.WHITE, EnumDyeColor.BLACK, EnumDyeColor.GRAY, EnumDyeColor.SILVER, EnumDyeColor.BROWN);
        };
    }

    private static EnumDyeColor pick(Random random, EnumDyeColor common, EnumDyeColor first, EnumDyeColor second, EnumDyeColor third, EnumDyeColor rare) {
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
        return random.nextInt(500) == 0 ? EnumDyeColor.PINK : common;
    }
}
