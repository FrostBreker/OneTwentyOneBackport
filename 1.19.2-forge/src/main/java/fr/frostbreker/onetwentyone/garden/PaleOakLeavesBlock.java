package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.onetwentyone.init.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Leaves that fall slowly. */
public class PaleOakLeavesBlock extends LeavesBlock {
    public PaleOakLeavesBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextFloat() < 0.02F && !Block.isFaceFull(level.getBlockState(pos.below()).getCollisionShape(level, pos.below()), Direction.UP)) {
            level.addParticle(ModParticles.PALE_OAK_LEAVES.get(), pos.getX() + random.nextDouble(), pos.getY() - 0.05D, pos.getZ() + random.nextDouble(), 0.0D, 0.0D, 0.0D);
        }
    }
}
