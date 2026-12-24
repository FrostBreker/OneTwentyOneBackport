package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.init.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Green flame. The particle of the mod does not exist yet when the block is made, so it is read later. */
public class CopperTorchBlock extends TorchBlock {
    public CopperTorchBlock(Properties properties) {
        super(properties, ParticleTypes.FLAME);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        flame(level, pos.getX() + 0.5D, pos.getY() + 0.7D, pos.getZ() + 0.5D);
    }

    static void flame(Level level, double x, double y, double z) {
        level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0D, 0.0D, 0.0D);
        level.addParticle(ModParticles.COPPER_FIRE_FLAME.get(), x, y, z, 0.0D, 0.0D, 0.0D);
    }
}
