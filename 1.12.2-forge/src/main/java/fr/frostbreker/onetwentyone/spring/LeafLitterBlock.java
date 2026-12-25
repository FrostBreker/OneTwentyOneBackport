package fr.frostbreker.onetwentyone.spring;

import fr.frostbreker.onetwentyone.common.block.LaterPlantBlock;
import fr.frostbreker.onetwentyone.common.compat.BlockItemUseContext;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.common.compat.VoxelShape;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/** One to four heaps of dead leaves on any full face. */
public class LeafLitterBlock extends LaterPlantBlock {
    public static final PropertyDirection FACING = BlockHorizontal.FACING;
    public static final PropertyInteger AMOUNT = PropertyInteger.create("segment_amount", 1, 4);
    private static final SegmentShapes SHAPES = new SegmentShapes(1.0D);

    public LeafLitterBlock(Props properties) {
        super(properties);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(AMOUNT, 1));
    }

    @Override
    public boolean canSurvive(IBlockState state, World level, BlockPos pos) {
        BlockPos below = pos.down();
        return C.isFaceSturdy(level.getBlockState(below), level, below, EnumFacing.UP);
    }

    @Override
    public VoxelShape getShape(IBlockState state, IBlockAccess level, BlockPos pos) {
        return SHAPES.get(state.getValue(FACING), state.getValue(AMOUNT));
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean canBeReplaced(IBlockState state, BlockItemUseContext context) {
        return !context.isSecondaryUseActive() && Later.is(context.getItemInHand(), Item.getItemFromBlock(this)) && state.getValue(AMOUNT) < 4 || super.canBeReplaced(state, context);
    }

    @Override
    public IBlockState getStateForPlacement(BlockItemUseContext context) {
        IBlockState there = context.getLevel().getBlockState(context.getClickedPos());
        return there.getBlock() == this ? there.withProperty(AMOUNT, Math.min(4, there.getValue(AMOUNT) + 1))
                : this.getDefaultState().withProperty(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    @SuppressWarnings("deprecation")
    public IBlockState withRotation(IBlockState state, Rotation rotation) {
        return state.withProperty(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    @SuppressWarnings("deprecation")
    public IBlockState withMirror(IBlockState state, Mirror mirror) {
        return state.withRotation(mirror.toRotation(state.getValue(FACING)));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, AMOUNT);
    }
}
