package fr.frostbreker.onetwentyone.spring;

import fr.frostbreker.onetwentyone.common.block.LaterPlantBlock;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.common.compat.VoxelShape;
import net.minecraft.block.IGrowable;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/** The bush. Bone meal grows another one beside it. */
public class SpreadingBushBlock extends LaterPlantBlock implements IGrowable {
    private static final VoxelShape SHAPE = VoxelShape.box(0.0D, 0.0D, 0.0D, 16.0D, 13.0D, 16.0D);

    public SpreadingBushBlock(Props properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(IBlockState state, IBlockAccess level, BlockPos pos) {
        return SHAPE;
    }

    @Override
    public boolean canGrow(World level, BlockPos pos, IBlockState state, boolean isClient) {
        return PlantSpread.canSpread(level, pos, state);
    }

    @Override
    public boolean canUseBonemeal(World level, Random random, BlockPos pos, IBlockState state) {
        return true;
    }

    @Override
    public void grow(World level, Random random, BlockPos pos, IBlockState state) {
        PlantSpread.findPlace(level, pos, state, random).ifPresent(side -> level.setBlockState(side, this.getDefaultState()));
    }
}
