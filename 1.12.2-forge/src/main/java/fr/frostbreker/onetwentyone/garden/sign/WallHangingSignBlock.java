package fr.frostbreker.onetwentyone.garden.sign;

import fr.frostbreker.onetwentyone.common.compat.BlockItemUseContext;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.common.compat.VoxelShape;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

import javax.annotation.Nullable;

/** Hangs from a beam that rests on a wall at one of its ends. */
public class WallHangingSignBlock extends HangingSignBlock {
    public static final PropertyDirection FACING = BlockHorizontal.FACING;
    private static final VoxelShape BEAM_NORTH_SOUTH = VoxelShape.box(0.0D, 14.0D, 6.0D, 16.0D, 16.0D, 10.0D);
    private static final VoxelShape BEAM_EAST_WEST = VoxelShape.box(6.0D, 14.0D, 0.0D, 10.0D, 16.0D, 16.0D);
    private static final VoxelShape SHAPE_NORTH_SOUTH = VoxelShape.or(BEAM_NORTH_SOUTH, VoxelShape.box(1.0D, 0.0D, 7.0D, 15.0D, 10.0D, 9.0D));
    private static final VoxelShape SHAPE_EAST_WEST = VoxelShape.or(BEAM_EAST_WEST, VoxelShape.box(7.0D, 0.0D, 1.0D, 9.0D, 10.0D, 15.0D));

    public WallHangingSignBlock(Props properties) {
        super(properties);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING);
    }

    private static boolean looksNorthOrSouth(IBlockState state) {
        return state.getValue(FACING).getAxis() == EnumFacing.Axis.Z;
    }

    @Override
    public VoxelShape getShape(IBlockState state, IBlockAccess level, BlockPos pos) {
        return looksNorthOrSouth(state) ? SHAPE_NORTH_SOUTH : SHAPE_EAST_WEST;
    }

    @Override
    public VoxelShape getCollisionShape(IBlockState state, IBlockAccess level, BlockPos pos) {
        return looksNorthOrSouth(state) ? BEAM_NORTH_SOUTH : BEAM_EAST_WEST;
    }

    @Override
    public boolean isPassable(IBlockAccess level, BlockPos pos) {
        return false;
    }

    /** Whether one end of the beam touches a wall or the beam of another sign. */
    public boolean canPlace(IBlockState state, IBlockAccess level, BlockPos pos) {
        EnumFacing facing = state.getValue(FACING);
        return canRestOn(level, pos, facing, facing.rotateY()) || canRestOn(level, pos, facing, facing.rotateYCCW());
    }

    private static boolean canRestOn(IBlockAccess level, BlockPos pos, EnumFacing facing, EnumFacing end) {
        IBlockState neighbor = level.getBlockState(pos.offset(end));
        if (CeilingHangingSignBlock.isHangingSign(neighbor.getBlock()) && neighbor.getPropertyKeys().contains(FACING)) {
            return neighbor.getValue(FACING).getAxis() == facing.getAxis();
        }
        return neighbor.getBlockFaceShape(level, pos.offset(end), end.getOpposite()) == BlockFaceShape.SOLID;
    }

    @Override
    public @Nullable IBlockState getStateForPlacement(BlockItemUseContext context) {
        for (EnumFacing looking : context.getNearestLookingDirections()) {
            if (looking.getAxis().isHorizontal() && looking.getAxis() != context.getClickedFace().getAxis()) {
                IBlockState state = this.getDefaultState().withProperty(FACING, looking.getOpposite());
                if (this.canPlace(state, context.getLevel(), context.getClickedPos())) {
                    return state;
                }
            }
        }
        return null;
    }

    @Override
    protected boolean isPlaceForNext(IBlockState state, EnumFacing side) {
        return side.getAxis() != state.getValue(FACING).getAxis();
    }

    @Override
    public IBlockState withRotation(IBlockState state, Rotation rotation) {
        return state.withProperty(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public IBlockState withMirror(IBlockState state, Mirror mirror) {
        return state.withRotation(mirror.toRotation(state.getValue(FACING)));
    }
}
