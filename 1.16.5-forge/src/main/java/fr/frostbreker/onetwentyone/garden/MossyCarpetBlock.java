package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.IGrowable;
import net.minecraft.block.WallHeight;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.EnumProperty;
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
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.function.BooleanSupplier;

/** The pale moss carpet: it climbs on the walls that it touches, up to a second block that has no base. */
public class MossyCarpetBlock extends Block implements IGrowable {
    public static final BooleanProperty BASE = BlockStateProperties.BOTTOM;
    private static final VoxelShape FLOOR = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 1.0D, 16.0D);
    private final Map<BlockState, VoxelShape> shapes = new HashMap<>();

    public MossyCarpetBlock(Properties properties) {
        super(properties);
        BlockState state = this.stateDefinition.any().setValue(BASE, true);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            state = state.setValue(side(direction), WallHeight.NONE);
        }
        this.registerDefaultState(state);
        for (BlockState each : this.stateDefinition.getPossibleStates()) {
            this.shapes.put(each, shape(each));
        }
    }

    public static EnumProperty<WallHeight> side(Direction direction) {
        switch (direction) {
            case NORTH:
                return BlockStateProperties.NORTH_WALL;
            case SOUTH:
                return BlockStateProperties.SOUTH_WALL;
            case WEST:
                return BlockStateProperties.WEST_WALL;
            default:
                return BlockStateProperties.EAST_WALL;
        }
    }

    private static VoxelShape shape(BlockState state) {
        VoxelShape shape = state.getValue(BASE) ? FLOOR : VoxelShapes.empty();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            WallHeight wall = state.getValue(side(direction));
            if (wall != WallHeight.NONE) {
                double top = wall == WallHeight.LOW ? 10.0D : 16.0D;
                shape = VoxelShapes.or(shape, Block.box(direction == Direction.EAST ? 15.0D : 0.0D, 0.0D, direction == Direction.SOUTH ? 15.0D : 0.0D,
                        direction == Direction.WEST ? 1.0D : 16.0D, top, direction == Direction.NORTH ? 1.0D : 16.0D));
            }
        }
        return shape.isEmpty() ? VoxelShapes.block() : shape;
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(BASE, BlockStateProperties.NORTH_WALL, BlockStateProperties.EAST_WALL, BlockStateProperties.SOUTH_WALL, BlockStateProperties.WEST_WALL);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader level, BlockPos pos, ISelectionContext context) {
        return this.shapes.get(state);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, IBlockReader level, BlockPos pos, ISelectionContext context) {
        return state.getValue(BASE) ? FLOOR : VoxelShapes.empty();
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, IBlockReader level, BlockPos pos) {
        return true;
    }

    @Override
    public boolean canSurvive(BlockState state, IWorldReader level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        return state.getValue(BASE) ? !below.isAir() : below.is(this) && below.getValue(BASE);
    }

    private static boolean hasFaces(BlockState state) {
        if (state.getValue(BASE)) {
            return true;
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (state.getValue(side(direction)) != WallHeight.NONE) {
                return true;
            }
        }
        return false;
    }

    /** Fits the sides to the walls around. With {@code grow}, moss comes on every wall that can hold it. */
    private static BlockState fit(BlockState state, IBlockReader level, BlockPos pos, boolean grow) {
        boolean all = grow || state.getValue(BASE);
        BlockState above = level.getBlockState(pos.above());
        BlockState below = level.getBlockState(pos.below());
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            EnumProperty<WallHeight> side = side(direction);
            BlockPos wallPos = pos.relative(direction);
            WallHeight wall = !Later.canAttachTo(level, direction, wallPos, level.getBlockState(wallPos)) ? WallHeight.NONE
                    : all ? WallHeight.LOW : state.getValue(side);
            if (wall == WallHeight.LOW) {
                if (above.is(state.getBlock()) && above.getValue(side) != WallHeight.NONE && !above.getValue(BASE)) {
                    wall = WallHeight.TALL;
                }
                if (!state.getValue(BASE) && below.is(state.getBlock()) && below.getValue(side) == WallHeight.NONE) {
                    wall = WallHeight.NONE;
                }
            }
            state = state.setValue(side, wall);
        }
        return state;
    }

    /** The upper half that may grow above a carpet, or air. */
    private static BlockState upperHalf(IBlockReader level, BlockPos pos, BooleanSupplier keepSide) {
        Block carpet = PaleGarden.PALE_MOSS_CARPET.get();
        BlockState there = level.getBlockState(pos.above());
        boolean isCarpet = there.is(carpet);
        if (isCarpet ? there.getValue(BASE) : !there.getMaterial().isReplaceable()) {
            return Blocks.AIR.defaultBlockState();
        }
        BlockState upper = fit(carpet.defaultBlockState().setValue(BASE, false), level, pos.above(), true);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (upper.getValue(side(direction)) != WallHeight.NONE && !keepSide.getAsBoolean()) {
                upper = upper.setValue(side(direction), WallHeight.NONE);
            }
        }
        return hasFaces(upper) && upper != there ? upper : Blocks.AIR.defaultBlockState();
    }

    /** Used by the world generation. */
    public static void placeAt(IWorld level, BlockPos pos, Random random, int flags) {
        BlockState state = fit(PaleGarden.PALE_MOSS_CARPET.get().defaultBlockState(), level, pos, true);
        level.setBlock(pos, state, flags);
        BlockState upper = upperHalf(level, pos, random::nextBoolean);
        if (!upper.isAir()) {
            level.setBlock(pos.above(), upper, flags);
            level.setBlock(pos, fit(state, level, pos, true), flags);
        }
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockItemUseContext context) {
        return fit(this.defaultBlockState(), context.getLevel(), context.getClickedPos(), true);
    }

    @Override
    public void setPlacedBy(World level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide) {
            BlockState upper = upperHalf(level, pos, level.random::nextBoolean);
            if (!upper.isAir()) {
                level.setBlock(pos.above(), upper, 3);
            }
        }
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, IWorld level, BlockPos pos, BlockPos neighborPos) {
        if (!state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        BlockState next = fit(state, level, pos, false);
        return hasFaces(next) ? next : Blocks.AIR.defaultBlockState();
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        BlockState next = state;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            next = next.setValue(side(rotation.rotate(direction)), state.getValue(side(direction)));
        }
        return next;
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        BlockState next = state;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            next = next.setValue(side(mirror.mirror(direction)), state.getValue(side(direction)));
        }
        return next;
    }

    @Override
    public boolean isValidBonemealTarget(IBlockReader level, BlockPos pos, BlockState state, boolean clientSide) {
        return state.getValue(BASE) && !upperHalf(level, pos, () -> true).isAir();
    }

    @Override
    public boolean isBonemealSuccess(World level, Random random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerWorld level, Random random, BlockPos pos, BlockState state) {
        BlockState upper = upperHalf(level, pos, () -> true);
        if (!upper.isAir()) {
            level.setBlock(pos.above(), upper, 3);
        }
    }
}
