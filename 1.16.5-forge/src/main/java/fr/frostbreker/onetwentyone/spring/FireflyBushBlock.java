package fr.frostbreker.onetwentyone.spring;

import fr.frostbreker.onetwentyone.garden.NightTime;
import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockState;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraft.world.gen.Heightmap;

import java.util.Random;

/** A bush with fireflies around it where it is dark, and their song at night. */
public class FireflyBushBlock extends SpreadingBushBlock {
    public FireflyBushBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader level, BlockPos pos, ISelectionContext context) {
        return VoxelShapes.block();
    }

    @Override
    public void animateTick(BlockState state, World level, BlockPos pos, Random random) {
        if (random.nextInt(30) == 0 && NightTime.isNight(level) && level.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ()) <= pos.getY()) {
            Later.playLocalSound(level, pos, ModSounds.FIREFLY_BUSH_IDLE.get(), SoundCategory.AMBIENT, 1.0F, 1.0F, false);
        }
        if (level.getMaxLocalRawBrightness(pos, skyDarkening(level)) <= 13 && random.nextDouble() <= 0.7D) {
            level.addParticle(ModParticles.FIREFLY.get(), pos.getX() + random.nextDouble() * 10.0D - 5.0D, pos.getY() + random.nextDouble() * 5.0D,
                    pos.getZ() + random.nextDouble() * 10.0D - 5.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    /** The client of this version never updates its own value, so it is computed from the hour and the weather. */
    private static int skyDarkening(World level) {
        double rain = 1.0D - level.getRainLevel(1.0F) * 5.0D / 16.0D;
        double thunder = 1.0D - level.getThunderLevel(1.0F) * 5.0D / 16.0D;
        double sun = 0.5D + 2.0D * MathHelper.clamp(MathHelper.cos(level.getTimeOfDay(1.0F) * Later.TWO_PI), -0.25D, 0.25D);
        return (int) ((1.0D - sun * rain * thunder) * 11.0D);
    }
}
