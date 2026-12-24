package fr.frostbreker.onetwentyone.copper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Random;

public class CopperWallTorchBlock extends WallTorchBlock {
    public CopperWallTorchBlock(Properties properties) {
        super(properties, ParticleTypes.FLAME);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, Random random) {
        Direction wall = state.getValue(FACING).getOpposite();
        CopperTorchBlock.flame(level, pos.getX() + 0.5D + 0.27D * wall.getStepX(), pos.getY() + 0.92D, pos.getZ() + 0.5D + 0.27D * wall.getStepZ());
    }
}
