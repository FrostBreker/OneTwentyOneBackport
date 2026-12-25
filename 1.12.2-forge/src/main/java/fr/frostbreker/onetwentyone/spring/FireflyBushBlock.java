package fr.frostbreker.onetwentyone.spring;

import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.common.compat.VoxelShape;
import fr.frostbreker.onetwentyone.common.gen.Heightmap;
import fr.frostbreker.onetwentyone.garden.NightTime;
import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/** A bush with fireflies around it where it is dark, and their song at night. */
public class FireflyBushBlock extends SpreadingBushBlock {
    public FireflyBushBlock(Props properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(IBlockState state, IBlockAccess level, BlockPos pos) {
        return VoxelShape.BLOCK;
    }

    @Override
    public void randomDisplayTick(IBlockState state, World level, BlockPos pos, Random random) {
        if (random.nextInt(30) == 0 && NightTime.isNight(level) && C.getHeight(level, Heightmap.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ()) <= pos.getY()) {
            Later.playLocalSound(level, pos, ModSounds.FIREFLY_BUSH_IDLE.get(), SoundCategory.AMBIENT, 1.0F, 1.0F, false);
        }
        if (brightness(level, pos) <= 13 && random.nextDouble() <= 0.7D) {
            C.addParticle(level, ModParticles.FIREFLY.get(), pos.getX() + random.nextDouble() * 10.0D - 5.0D, pos.getY() + random.nextDouble() * 5.0D,
                    pos.getZ() + random.nextDouble() * 10.0D - 5.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    /** The client of this version never updates its own value of the sky, so it is computed from the hour and the weather. */
    private static int brightness(World level, BlockPos pos) {
        int sky = level.getLightFor(EnumSkyBlock.SKY, pos) - level.calculateSkylightSubtracted(1.0F);
        return Math.max(sky, level.getLightFor(EnumSkyBlock.BLOCK, pos));
    }
}
