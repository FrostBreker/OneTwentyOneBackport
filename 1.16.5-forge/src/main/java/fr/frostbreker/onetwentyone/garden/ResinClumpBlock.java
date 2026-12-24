package fr.frostbreker.onetwentyone.garden;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.IWaterLoggable;
import net.minecraft.block.SixWayBlock;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.util.Direction;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.IWorldReader;

import javax.annotation.Nullable;
import java.util.Arrays;

/** Resin on the faces of the blocks around, like glow lichen without its light nor its growth. */
public class ResinClumpBlock extends Block implements IWaterLoggable {
    private static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    /** A layer of one pixel on each side, by the number of the direction. */
    private static final VoxelShape[] LAYERS = Arrays.stream(Direction.values()).map(ResinClumpBlock::layer).toArray(VoxelShape[]::new);

    public ResinClumpBlock(Properties properties) {
        super(properties);
        BlockState state = this.stateDefinition.any().setValue(WATERLOGGED, false);
        for (Direction side : Direction.values()) {
            state = state.setValue(getFaceProperty(side), false);
        }
        this.registerDefaultState(state);
    }

    private static VoxelShape layer(Direction side) {
        double[] from = new double[3];
        double[] to = {16.0D, 16.0D, 16.0D};
        int axis = side.getAxis().ordinal();
        if (side.getAxisDirection() == Direction.AxisDirection.POSITIVE) {
            from[axis] = 15.0D;
        } else {
            to[axis] = 1.0D;
        }
        return Block.box(from[0], from[1], from[2], to[0], to[1], to[2]);
    }

    public static BooleanProperty getFaceProperty(Direction side) {
        return SixWayBlock.PROPERTY_BY_DIRECTION.get(side);
    }

    public static boolean hasFace(BlockState state, Direction side) {
        return state.getValue(getFaceProperty(side));
    }

    public static boolean canAttachTo(IBlockReader level, Direction side, BlockPos wall, BlockState state) {
        return Block.isFaceFull(state.getCollisionShape(level, wall), side.getOpposite());
    }

    private static boolean isEmpty(BlockState state) {
        return Arrays.stream(Direction.values()).noneMatch(side -> hasFace(state, side));
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED);
        for (Direction side : Direction.values()) {
            builder.add(getFaceProperty(side));
        }
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader level, BlockPos pos, ISelectionContext context) {
        VoxelShape shape = VoxelShapes.empty();
        for (Direction side : Direction.values()) {
            if (hasFace(state, side)) {
                shape = VoxelShapes.or(shape, LAYERS[side.ordinal()]);
            }
        }
        return shape.isEmpty() ? VoxelShapes.block() : shape;
    }

    @Override
    public boolean canSurvive(BlockState state, IWorldReader level, BlockPos pos) {
        for (Direction side : Direction.values()) {
            BlockPos wall = pos.relative(side);
            if (hasFace(state, side) && !canAttachTo(level, side, wall, level.getBlockState(wall))) {
                return false;
            }
        }
        return !isEmpty(state);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction side, BlockState neighbor, IWorld level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.getLiquidTicks().scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        BlockState left = hasFace(state, side) && !canAttachTo(level, side, neighborPos, neighbor) ? state.setValue(getFaceProperty(side), false) : state;
        return isEmpty(left) ? Blocks.AIR.defaultBlockState() : left;
    }

    @Override
    public boolean canBeReplaced(BlockState state, BlockItemUseContext context) {
        return context.getItemInHand().getItem() == this.asItem() && Arrays.stream(Direction.values()).anyMatch(side -> !hasFace(state, side));
    }

    /** One more face, on the side the player looks at. */
    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockItemUseContext context) {
        BlockPos pos = context.getClickedPos();
        BlockState there = context.getLevel().getBlockState(pos);
        BlockState base = there.is(this) ? there : this.defaultBlockState().setValue(WATERLOGGED, there.getFluidState().getType() == Fluids.WATER);
        for (Direction side : context.getNearestLookingDirections()) {
            BlockPos wall = pos.relative(side);
            if (!hasFace(base, side) && canAttachTo(context.getLevel(), side, wall, context.getLevel().getBlockState(wall))) {
                return base.setValue(getFaceProperty(side), true);
            }
        }
        return null;
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, IBlockReader level, BlockPos pos) {
        return state.getFluidState().isEmpty();
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        BlockState turned = state;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            turned = turned.setValue(getFaceProperty(rotation.rotate(side)), hasFace(state, side));
        }
        return turned;
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        BlockState turned = state;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            turned = turned.setValue(getFaceProperty(mirror.mirror(side)), hasFace(state, side));
        }
        return turned;
    }
}
