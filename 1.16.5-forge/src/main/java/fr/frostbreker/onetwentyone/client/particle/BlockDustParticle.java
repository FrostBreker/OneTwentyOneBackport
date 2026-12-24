package fr.frostbreker.onetwentyone.client.particle;

import net.minecraft.block.BlockState;
import net.minecraft.client.particle.DiggingParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.util.math.BlockPos;

import javax.annotation.Nullable;

/** Dust of a block, with the speed and the time that it is told. */
public final class BlockDustParticle extends DiggingParticle {
    private BlockDustParticle(ClientWorld level, double x, double y, double z, double xd, double yd, double zd, BlockState state) {
        super(level, x, y, z, xd, yd, zd, state);
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
    }

    @Nullable
    public static Particle create(BlockParticleData option, ClientWorld level, double x, double y, double z, double xd, double yd, double zd, int lifetime) {
        if (option.getState().isAir()) {
            return null;
        }
        Particle particle = new BlockDustParticle(level, x, y, z, xd, yd, zd, option.getState()).init(new BlockPos(x, y, z));
        particle.setLifetime(lifetime);
        return particle;
    }
}
