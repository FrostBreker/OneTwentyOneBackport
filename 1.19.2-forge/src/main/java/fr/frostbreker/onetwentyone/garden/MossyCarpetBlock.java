package fr.frostbreker.onetwentyone.garden;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;

/** The pale moss carpet: it climbs on the walls that it touches, up to a second block that has no base. */
public class MossyCarpetBlock extends Block implements BonemealableBlock {
    public static final BooleanProperty BASE = BlockStateProperties.BOTTOM;
    private static final VoxelShape FLOOR = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 1.0D, 16.0D);
    private final Map<BlockState, VoxelShape> shapes = new HashMap<>();

    public MossyCarpetBlock(Properties properties) {
        super(properties);
        BlockState state = this.stateDefinition.any().setValue(BASE, true);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            state = state.setValue(side(direction), WallSide.NONE);
        }
        this.registerDefaultState(state);
        for (BlockState each : this.stateDefinition.getPossibleStates()) {
            this.shapes.put(each, shape(each));
        }
    }

    public static EnumProperty<WallSide> side(Direction direction) {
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
        VoxelShape shape = state.getValue(BASE) ? FLOOR : Shapes.empty();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            WallSide wall = state.getValue(side(direction));
            if (wall != WallSide.NONE) {
                double top = wall == WallSide.LOW ? 10.0D : 16.0D;
                shape = Shapes.or(shape, Block.box(direction == Direction.EAST ? 15.0D : 0.0D, 0.0D, direction == Direction.SOUTH ? 15.0D : 0.0D,
                        direction == Direction.WEST ? 1.0D : 16.0D, top, direction == Direction.NORTH ? 1.0D : 16.0D));
            }
        }
        return shape.isEmpty() ? Shapes.block() : shape;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BASE, BlockStateProperties.NORTH_WALL, BlockStateProperties.EAST_WALL, BlockStateProperties.SOUTH_WALL, BlockStateProperties.WEST_WALL);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.shapes.get(state);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(BASE) ? FLOOR : Shapes.empty();
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        return state.getValue(BASE) ? !below.isAir() : below.is(this) && below.getValue(BASE);
    }

    private static boolean hasFaces(BlockState state) {
        if (state.getValue(BASE)) {
            return true;
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (state.getValue(side(direction)) != WallSide.NONE) {
                return true;
            }
        }
        return false;
    }

    /** Fits the sides to the walls around. With {@code grow}, moss comes on every wall that can hold it. */
    private static BlockState fit(BlockState state, BlockGetter level, BlockPos pos, boolean grow) {
        boolean all = grow || state.getValue(BASE);
        BlockState above = level.getBlockState(pos.above());
        BlockState below = level.getBlockState(pos.below());
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            EnumProperty<WallSide> side = side(direction);
            BlockPos wallPos = pos.relative(direction);
            WallSide wall = !MultifaceBlock.canAttachTo(level, direction, wallPos, level.getBlockState(wallPos)) ? WallSide.NONE
                    : all ? WallSide.LOW : state.getValue(side);
            if (wall == WallSide.LOW) {
                if (above.is(state.getBlock()) && above.getValue(side) != WallSide.NONE && !above.getValue(BASE)) {
                    wall = WallSide.TALL;
                }
                if (!state.getValue(BASE) && below.is(state.getBlock()) && below.getValue(side) == WallSide.NONE) {
                    wall = WallSide.NONE;
                }
            }
            state = state.setValue(side, wall);
        }
        return state;
    }

    /** The upper half that may grow above a carpet, or air. */
    private static BlockState upperHalf(BlockGetter level, BlockPos pos, BooleanSupplier keepSide) {
        Block carpet = PaleGarden.PALE_MOSS_CARPET.get();
        BlockState there = level.getBlockState(pos.above());
        boolean isCarpet = there.is(carpet);
        if (isCarpet ? there.getValue(BASE) : !there.getMaterial().isReplaceable()) {
            return Blocks.AIR.defaultBlockState();
        }
        BlockState upper = fit(carpet.defaultBlockState().setValue(BASE, false), level, pos.above(), true);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (upper.getValue(side(direction)) != WallSide.NONE && !keepSide.getAsBoolean()) {
                upper = upper.setValue(side(direction), WallSide.NONE);
            }
        }
        return hasFaces(upper) && upper != there ? upper : Blocks.AIR.defaultBlockState();
    }

    /** Used by the world generation. */
    public static void placeAt(LevelAccessor level, BlockPos pos, RandomSource random, int flags) {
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
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return fit(this.defaultBlockState(), context.getLevel(), context.getClickedPos(), true);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide) {
            BlockState upper = upperHalf(level, pos, level.random::nextBoolean);
            if (!upper.isAir()) {
                level.setBlock(pos.above(), upper, 3);
            }
        }
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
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
    public boolean isValidBonemealTarget(BlockGetter level, BlockPos pos, BlockState state, boolean clientSide) {
        return state.getValue(BASE) && !upperHalf(level, pos, () -> true).isAir();
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        BlockState upper = upperHalf(level, pos, () -> true);
        if (!upper.isAir()) {
            level.setBlock(pos.above(), upper, 3);
        }
    }
}
