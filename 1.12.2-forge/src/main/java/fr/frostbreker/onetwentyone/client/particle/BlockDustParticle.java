package fr.frostbreker.onetwentyone.client.particle;

import fr.frostbreker.onetwentyone.common.compat.ParticleType;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleDigging;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

/** Dust of a block, with the speed and the time that it is told. */
@SideOnly(Side.CLIENT)
public final class BlockDustParticle extends ParticleDigging {
    private BlockDustParticle(World level, double x, double y, double z, double motionX, double motionY, double motionZ, IBlockState state) {
        super(level, x, y, z, motionX, motionY, motionZ, state);
        this.motionX = motionX;
        this.motionY = motionY;
        this.motionZ = motionZ;
    }

    public static @Nullable Particle create(ParticleType type, World level, double x, double y, double z, double motionX, double motionY, double motionZ, int time) {
        IBlockState state = Block.getStateById(type.args.length == 0 ? 0 : (int) type.args[0]);
        if (state.getMaterial() == Material.AIR) {
            return null;
        }
        Particle particle = new BlockDustParticle(level, x, y, z, motionX, motionY, motionZ, state).setBlockPos(new BlockPos(x, y, z));
        particle.setMaxAge(time);
        return particle;
    }
}
