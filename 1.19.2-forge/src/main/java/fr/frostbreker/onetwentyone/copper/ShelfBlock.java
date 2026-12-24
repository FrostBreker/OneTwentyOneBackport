package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.List;

/** A shelf shows three stacks. With a redstone signal, up to three shelves in a row swap their content with the hotbar at once. */
public class ShelfBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final EnumProperty<ShelfPart> PART = EnumProperty.create("side_chain", ShelfPart.class);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final int LONGEST_ROW = 3;
    private static final VoxelShape[] SHAPES = new VoxelShape[4];

    static {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            SHAPES[side.get2DDataValue()] = Shapes.or(slab(side, 12.0D, 16.0D, 11.0D, 13.0D), slab(side, 0.0D, 16.0D, 13.0D, 16.0D), slab(side, 0.0D, 4.0D, 11.0D, 13.0D));
        }
    }

    public ShelfBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false).setValue(PART, ShelfPart.UNCONNECTED).setValue(WATERLOGGED, false));
    }

    /** A box of the shelf that faces north, turned to the given side. */
    private static VoxelShape slab(Direction side, double bottom, double top, double front, double back) {
        return switch (side) {
            case SOUTH -> Block.box(0.0D, bottom, 16.0D - back, 16.0D, top, 16.0D - front);
            case WEST -> Block.box(front, bottom, 0.0D, back, top, 16.0D);
            case EAST -> Block.box(16.0D - back, bottom, 0.0D, 16.0D - front, top, 16.0D);
            default -> Block.box(0.0D, bottom, front, 16.0D, top, back);
        };
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED, PART, WATERLOGGED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()).setValue(POWERED, level.hasNeighborSignal(pos))
                .setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
    }

    // ---- rows ----

    private static boolean isPoweredShelf(BlockState state, Direction facing) {
        return state.getBlock() instanceof ShelfBlock && state.getValue(POWERED) && state.getValue(FACING) == facing;
    }

    /** The shelves tied to this one, itself included, from left to right. */
    public static List<BlockPos> row(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        List<BlockPos> row = new ArrayList<>();
        if (!(state.getBlock() instanceof ShelfBlock) || !state.getValue(POWERED)) {
            return row;
        }
        Direction facing = state.getValue(FACING);
        row.add(pos);
        BlockPos left = pos;
        while (row.size() < LONGEST_ROW && level.getBlockState(left).getValue(PART).isTiedLeft()) {
            left = left.relative(facing.getClockWise());
            if (!isPoweredShelf(level.getBlockState(left), facing)) {
                break;
            }
            row.add(0, left);
        }
        BlockPos right = pos;
        while (row.size() < LONGEST_ROW && level.getBlockState(right).getValue(PART).isTiedRight()) {
            right = right.relative(facing.getCounterClockWise());
            if (!isPoweredShelf(level.getBlockState(right), facing)) {
                break;
            }
            row.add(right);
        }
        return row;
    }

    private static void setPart(Level level, BlockPos pos, boolean left, boolean right) {
        BlockState state = level.getBlockState(pos);
        ShelfPart part = ShelfPart.of(left, right);
        if (state.getValue(PART) != part) {
            level.setBlock(pos, state.setValue(PART, part), 3);
        }
    }

    private static void tie(Level level, BlockPos pos, Direction facing) {
        BlockPos left = pos.relative(facing.getClockWise());
        BlockPos right = pos.relative(facing.getCounterClockWise());
        int before = isPoweredShelf(level.getBlockState(left), facing) ? row(level, left).size() : 0;
        int after = isPoweredShelf(level.getBlockState(right), facing) ? row(level, right).size() : 0;
        boolean tiedLeft = before > 0 && 1 + before <= LONGEST_ROW;
        boolean tiedRight = after > 0 && 1 + (tiedLeft ? before : 0) + after <= LONGEST_ROW;
        if (tiedLeft) {
            setPart(level, left, level.getBlockState(left).getValue(PART).isTiedLeft(), true);
        }
        if (tiedRight) {
            setPart(level, right, true, level.getBlockState(right).getValue(PART).isTiedRight());
        }
        setPart(level, pos, tiedLeft, tiedRight);
    }

    private static void untie(Level level, BlockPos pos, Direction facing) {
        BlockPos left = pos.relative(facing.getClockWise());
        BlockPos right = pos.relative(facing.getCounterClockWise());
        if (isPoweredShelf(level.getBlockState(left), facing)) {
            setPart(level, left, level.getBlockState(left).getValue(PART).isTiedLeft(), false);
        }
        if (isPoweredShelf(level.getBlockState(right), facing)) {
            setPart(level, right, false, level.getBlockState(right).getValue(PART).isTiedRight());
        }
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        boolean wasPowered = old.is(this) && old.getValue(POWERED);
        if (!level.isClientSide && state.getValue(POWERED) != wasPowered) {
            if (state.getValue(POWERED)) {
                tie(level, pos, state.getValue(FACING));
            } else {
                untie(level, pos, state.getValue(FACING));
            }
        }
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moved) {
        boolean powered = level.hasNeighborSignal(pos);
        if (!level.isClientSide && state.getValue(POWERED) != powered) {
            BlockState next = state.setValue(POWERED, powered).setValue(PART, ShelfPart.UNCONNECTED);
            level.setBlock(pos, next, 3);
            play(level, pos, (powered ? ModSounds.SHELF_ACTIVATE : ModSounds.SHELF_DEACTIVATE).get());
            level.gameEvent(powered ? GameEvent.BLOCK_ACTIVATE : GameEvent.BLOCK_DEACTIVATE, pos, GameEvent.Context.of(next));
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        if (!state.is(next.getBlock())) {
            if (level.getBlockEntity(pos) instanceof ShelfBlockEntity shelf) {
                Containers.dropContents(level, pos, shelf);
                level.updateNeighbourForOutputSignal(pos, this);
            }
            if (state.getValue(POWERED)) {
                untie(level, pos, state.getValue(FACING));
            }
        }
        super.onRemove(state, level, pos, next, moved);
    }

    // ---- use ----

    /** The slot in front of the hit, or -1 when the hit is not on the front. */
    private static int slotAt(BlockHitResult hit, Direction facing) {
        if (hit.getDirection() != facing) {
            return -1;
        }
        double x = hit.getLocation().x - hit.getBlockPos().getX();
        double z = hit.getLocation().z - hit.getBlockPos().getZ();
        double across = switch (facing) {
            case NORTH -> 1.0D - x;
            case SOUTH -> x;
            case WEST -> z;
            default -> 1.0D - z;
        };
        return Mth.clamp(Mth.floor(across * ShelfBlockEntity.SIZE), 0, ShelfBlockEntity.SIZE - 1);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        int slot = slotAt(hit, state.getValue(FACING));
        if (hand == InteractionHand.OFF_HAND || slot < 0 || !(level.getBlockEntity(pos) instanceof ShelfBlockEntity shelf)) {
            return InteractionResult.PASS;
        }
        ItemStack held = player.getItemInHand(hand);
        if (level.isClientSide) {
            return held.isEmpty() ? InteractionResult.PASS : InteractionResult.SUCCESS;
        }
        if (state.getValue(POWERED)) {
            if (!swapHotbar(level, pos, player.getInventory())) {
                return InteractionResult.CONSUME;
            }
            play(level, pos, ModSounds.SHELF_MULTI_SWAP.get());
            return InteractionResult.SUCCESS;
        }
        boolean placed = !held.isEmpty();
        ItemStack taken = shelf.swap(slot, held.copy());
        if (!placed && taken.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!(player.getAbilities().instabuild && taken.isEmpty())) {
            player.setItemInHand(hand, taken);
        }
        shelf.changed(GameEvent.ITEM_INTERACT_FINISH);
        play(level, pos, (taken.isEmpty() ? ModSounds.SHELF_PLACE_ITEM : placed ? ModSounds.SHELF_SINGLE_SWAP : ModSounds.SHELF_TAKE_ITEM).get());
        return InteractionResult.SUCCESS;
    }

    /** The row lines up with the right end of the hotbar. */
    private static boolean swapHotbar(Level level, BlockPos pos, Inventory inventory) {
        List<BlockPos> row = row(level, pos);
        boolean swapped = false;
        for (int i = 0; i < row.size(); i++) {
            if (level.getBlockEntity(row.get(i)) instanceof ShelfBlockEntity shelf) {
                for (int slot = 0; slot < ShelfBlockEntity.SIZE; slot++) {
                    int hotbar = Inventory.getSelectionSize() - (row.size() - i) * ShelfBlockEntity.SIZE + slot;
                    ItemStack mine = inventory.removeItemNoUpdate(hotbar);
                    ItemStack theirs = shelf.swap(slot, mine);
                    if (!mine.isEmpty() || !theirs.isEmpty()) {
                        inventory.setItem(hotbar, theirs);
                        swapped = true;
                    }
                }
                inventory.setChanged();
                shelf.changed(GameEvent.ENTITY_INTERACT);
            }
        }
        return swapped;
    }

    private static void play(Level level, BlockPos pos, SoundEvent sound) {
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    // ---- redstone, shape and water ----

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** One bit for each filled slot. {@link fr.frostbreker.onetwentyone.mixin.ComparatorBlockMixin} lets only a comparator behind the shelf read it. */
    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        int signal = 0;
        if (level.getBlockEntity(pos) instanceof ShelfBlockEntity shelf) {
            for (int slot = 0; slot < ShelfBlockEntity.SIZE; slot++) {
                signal |= shelf.getItem(slot).isEmpty() ? 0 : 1 << slot;
            }
        }
        return signal;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ShelfBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(FACING).get2DDataValue()];
    }

    @Override
    public boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {
        return type == PathComputationType.WATER && state.getFluidState().is(FluidTags.WATER);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction side, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, side, neighbor, level, pos, neighborPos);
    }
}
