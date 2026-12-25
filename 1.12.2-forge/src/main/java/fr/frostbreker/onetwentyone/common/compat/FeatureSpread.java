package fr.frostbreker.onetwentyone.common.compat;

import com.github.bsideup.jabel.Desugar;

import java.util.Random;

/** A number between two others. */
@Desugar
public record FeatureSpread(int least, int spread) {
    public static FeatureSpread of(int least, int spread) {
        return new FeatureSpread(least, spread);
    }

    public int sample(Random random) {
        return this.least + random.nextInt(this.spread + 1);
    }
}
