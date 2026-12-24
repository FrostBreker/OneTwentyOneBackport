package fr.frostbreker.onetwentyone.copper.client;

import fr.frostbreker.onetwentyone.compat.Cliffs;
import net.minecraft.client.Minecraft;
import net.minecraft.particles.BasicParticleType;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import java.util.Random;

/** Sparks on every side of a block, with the particles of Caves and Cliffs Backport when it is there. */
public final class CopperParticles {
    private CopperParticles() {
    }

    public static void show(BlockPos pos, String name, BasicParticleType without) {
        World level = Minecraft.getInstance().level;
        Random random = level.random;
        for (Direction side : Direction.values()) {
            int x = side.getStepX();
            int y = side.getStepY();
            int z = side.getStepZ();
            for (int count = 3 + random.nextInt(3); count > 0; count--) {
                level.addParticle(Cliffs.particle(name, without), pos.getX() + place(random, x), pos.getY() + place(random, y), pos.getZ() + place(random, z),
                        speed(random, x), speed(random, y), speed(random, z));
            }
        }
    }

    private static double place(Random random, int step) {
        return 0.5D + (step == 0 ? MathHelper.nextDouble(random, -0.5D, 0.5D) : step * 0.55D);
    }

    private static double speed(Random random, int step) {
        return step == 0 ? MathHelper.nextDouble(random, -1.0D, 1.0D) : 0.0D;
    }
}
