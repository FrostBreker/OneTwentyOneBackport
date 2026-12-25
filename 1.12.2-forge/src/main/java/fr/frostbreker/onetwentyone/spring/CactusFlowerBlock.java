package fr.frostbreker.onetwentyone.spring;

import fr.frostbreker.onetwentyone.common.block.LaterPlantBlock;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.common.compat.VoxelShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

/** The flower that grows on a cactus. It also stands on any block with a firm middle. */
public class CactusFlowerBlock extends LaterPlantBlock {
    private static final VoxelShape SHAPE = VoxelShape.box(1.0D, 0.0D, 1.0D, 15.0D, 12.0D, 15.0D);

    public CactusFlowerBlock(Props properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(IBlockState state, IBlockAccess level, BlockPos pos) {
        return SHAPE;
    }

    @Override
    protected boolean mayPlaceOn(IBlockState state, IBlockAccess level, BlockPos pos) {
        return state.getBlock() == Blocks.CACTUS || state.getBlock() == Blocks.FARMLAND || state.getBlock().canPlaceTorchOnTop(state, level, pos);
    }
}
