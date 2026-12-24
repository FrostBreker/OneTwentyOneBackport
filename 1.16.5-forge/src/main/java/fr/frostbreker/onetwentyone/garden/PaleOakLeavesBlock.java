package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.onetwentyone.init.ModParticles;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.LeavesBlock;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

/** Leaves that fall slowly. */
public class PaleOakLeavesBlock extends LeavesBlock {
    public PaleOakLeavesBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, World level, BlockPos pos, Random random) {
        super.animateTick(state, level, pos, random);
        if (random.nextFloat() < 0.02F && !Block.isFaceFull(level.getBlockState(pos.below()).getCollisionShape(level, pos.below()), Direction.UP)) {
            level.addParticle(ModParticles.PALE_OAK_LEAVES.get(), pos.getX() + random.nextDouble(), pos.getY() - 0.05D, pos.getZ() + random.nextDouble(), 0.0D, 0.0D, 0.0D);
        }
    }
}
