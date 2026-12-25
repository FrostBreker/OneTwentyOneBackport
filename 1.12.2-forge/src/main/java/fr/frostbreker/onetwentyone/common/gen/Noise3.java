package fr.frostbreker.onetwentyone.common.gen;

import net.minecraft.util.math.MathHelper;

import java.util.Random;

/**
 * Gradient noise with the octaves and the scale of the noises of the later versions (first octave and amplitudes of
 * data/onetwentyone/worldgen/noise): two sums of octaves, the second one at a slightly different scale.
 */
public final class Noise3 {
    private static final double SECOND_SCALE = 1.0181268882175227D;
    private static final int[][] GRADIENTS = {{1, 1, 0}, {-1, 1, 0}, {1, -1, 0}, {-1, -1, 0}, {1, 0, 1}, {-1, 0, 1}, {1, 0, -1}, {-1, 0, -1},
            {0, 1, 1}, {0, -1, 1}, {0, 1, -1}, {0, -1, -1}, {1, 1, 0}, {0, -1, 1}, {-1, 1, 0}, {0, -1, -1}};

    private final Octave[] first;
    private final Octave[] second;
    private final double[] amplitudes;
    private final double frequency;
    private final double factor;

    public Noise3(long seed, int firstOctave, double... amplitudes) {
        Random random = new Random(seed);
        this.first = new Octave[amplitudes.length];
        this.second = new Octave[amplitudes.length];
        this.amplitudes = amplitudes;
        this.frequency = Math.pow(2.0D, firstOctave);
        for (int i = 0; i < amplitudes.length; i++) {
            this.first[i] = new Octave(random);
            this.second[i] = new Octave(random);
        }
        int n = amplitudes.length;
        double lowest = Math.pow(2.0D, n - 1) / (Math.pow(2.0D, n) - 1.0D);
        this.factor = lowest * (1.0D / 6.0D) / (0.1D * (1.0D + 1.0D / n));
    }

    public double get(double x, double y, double z) {
        return (this.sum(this.first, x, y, z) + this.sum(this.second, x * SECOND_SCALE, y * SECOND_SCALE, z * SECOND_SCALE)) * this.factor;
    }

    private double sum(Octave[] octaves, double x, double y, double z) {
        double total = 0.0D;
        double scale = this.frequency;
        double weight = 1.0D;
        for (int i = 0; i < octaves.length; i++) {
            if (this.amplitudes[i] != 0.0D) {
                total += this.amplitudes[i] * weight * octaves[i].get(x * scale, y * scale, z * scale);
            }
            scale *= 2.0D;
            weight /= 2.0D;
        }
        return total;
    }

    private static final class Octave {
        private final int[] table = new int[512];
        private final double dx;
        private final double dy;
        private final double dz;

        private Octave(Random random) {
            this.dx = random.nextDouble() * 256.0D;
            this.dy = random.nextDouble() * 256.0D;
            this.dz = random.nextDouble() * 256.0D;
            for (int i = 0; i < 256; i++) {
                this.table[i] = i;
            }
            for (int i = 0; i < 256; i++) {
                int j = i + random.nextInt(256 - i);
                int value = this.table[i];
                this.table[i] = this.table[j];
                this.table[j] = value;
            }
            System.arraycopy(this.table, 0, this.table, 256, 256);
        }

        private double get(double x, double y, double z) {
            x += this.dx;
            y += this.dy;
            z += this.dz;
            int ix = MathHelper.floor(x);
            int iy = MathHelper.floor(y);
            int iz = MathHelper.floor(z);
            x -= ix;
            y -= iy;
            z -= iz;
            double u = fade(x);
            double v = fade(y);
            double w = fade(z);
            double total = 0.0D;
            for (int corner = 0; corner < 8; corner++) {
                int cx = corner & 1;
                int cy = corner >> 1 & 1;
                int cz = corner >> 2;
                int hash = this.table[this.table[this.table[ix + cx & 255] + (iy + cy & 255)] + (iz + cz & 255)];
                int[] g = GRADIENTS[hash & 15];
                double dot = g[0] * (x - cx) + g[1] * (y - cy) + g[2] * (z - cz);
                total += dot * (cx == 1 ? u : 1.0D - u) * (cy == 1 ? v : 1.0D - v) * (cz == 1 ? w : 1.0D - w);
            }
            return total;
        }

        private static double fade(double t) {
            return t * t * t * (t * (t * 6.0D - 15.0D) + 10.0D);
        }
    }
}
