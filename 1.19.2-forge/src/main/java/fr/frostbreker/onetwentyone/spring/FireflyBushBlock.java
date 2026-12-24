package fr.frostbreker.onetwentyone.spring;

import fr.frostbreker.onetwentyone.garden.NightTime;
import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A bush with fireflies around it where it is dark, and their song at night. */
public class FireflyBushBlock extends SpreadingBushBlock {
    public FireflyBushBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(30) == 0 && NightTime.isNight(level) && level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ()) <= pos.getY()) {
            Later.playLocalSound(level, pos, ModSounds.FIREFLY_BUSH_IDLE.get(), SoundSource.AMBIENT, 1.0F, 1.0F, false);
        }
        if (level.getMaxLocalRawBrightness(pos, skyDarkening(level)) <= 13 && random.nextDouble() <= 0.7D) {
            level.addParticle(ModParticles.FIREFLY.get(), pos.getX() + random.nextDouble() * 10.0D - 5.0D, pos.getY() + random.nextDouble() * 5.0D,
                    pos.getZ() + random.nextDouble() * 10.0D - 5.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    /** The client of this version never updates its own value, so it is computed from the hour and the weather. */
    private static int skyDarkening(Level level) {
        double rain = 1.0D - level.getRainLevel(1.0F) * 5.0D / 16.0D;
        double thunder = 1.0D - level.getThunderLevel(1.0F) * 5.0D / 16.0D;
        double sun = 0.5D + 2.0D * Mth.clamp(Mth.cos(level.getTimeOfDay(1.0F) * Mth.TWO_PI), -0.25D, 0.25D);
        return (int) ((1.0D - sun * rain * thunder) * 11.0D);
    }
}
