package fr.frostbreker.onetwentyone.copper;

import net.minecraft.block.BlockState;
import net.minecraft.block.WallTorchBlock;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

public class CopperWallTorchBlock extends WallTorchBlock {
    public CopperWallTorchBlock(Properties properties) {
        super(properties, ParticleTypes.FLAME);
    }

    @Override
    public void animateTick(BlockState state, World level, BlockPos pos, Random random) {
        Direction wall = state.getValue(FACING).getOpposite();
        CopperTorchBlock.flame(level, pos.getX() + 0.5D + 0.27D * wall.getStepX(), pos.getY() + 0.92D, pos.getZ() + 0.5D + 0.27D * wall.getStepZ());
    }
}
