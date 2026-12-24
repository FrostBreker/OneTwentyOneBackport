package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.ContainerBlock;
import net.minecraft.block.IWaterLoggable;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.pathfinding.PathType;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.DirectionProperty;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.tags.FluidTags;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/** A shelf shows three stacks. With a redstone signal, up to three shelves in a row swap their content with the hotbar at once. */
public class ShelfBlock extends ContainerBlock implements IWaterLoggable {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final EnumProperty<ShelfPart> PART = EnumProperty.create("side_chain", ShelfPart.class);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final int LONGEST_ROW = 3;
    private static final VoxelShape[] SHAPES = new VoxelShape[4];

    static {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            SHAPES[side.get2DDataValue()] = VoxelShapes.or(slab(side, 12.0D, 16.0D, 11.0D, 13.0D), slab(side, 0.0D, 16.0D, 13.0D, 16.0D), slab(side, 0.0D, 4.0D, 11.0D, 13.0D));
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
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED, PART, WATERLOGGED);
    }

    @Override
    public BlockState getStateForPlacement(BlockItemUseContext context) {
        World level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()).setValue(POWERED, level.hasNeighborSignal(pos))
                .setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
    }

    // ---- rows ----

    private static boolean isPoweredShelf(BlockState state, Direction facing) {
        return state.getBlock() instanceof ShelfBlock && state.getValue(POWERED) && state.getValue(FACING) == facing;
    }

    /** The shelves tied to this one, itself included, from left to right. */
    public static List<BlockPos> row(IBlockReader level, BlockPos pos) {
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

    private static void setPart(World level, BlockPos pos, boolean left, boolean right) {
        BlockState state = level.getBlockState(pos);
        ShelfPart part = ShelfPart.of(left, right);
        if (state.getValue(PART) != part) {
            level.setBlock(pos, state.setValue(PART, part), 3);
        }
    }

    private static void tie(World level, BlockPos pos, Direction facing) {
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

    private static void untie(World level, BlockPos pos, Direction facing) {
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
    public void onPlace(BlockState state, World level, BlockPos pos, BlockState old, boolean moved) {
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
    public void neighborChanged(BlockState state, World level, BlockPos pos, Block block, BlockPos from, boolean moved) {
        boolean powered = level.hasNeighborSignal(pos);
        if (!level.isClientSide && state.getValue(POWERED) != powered) {
            BlockState next = state.setValue(POWERED, powered).setValue(PART, ShelfPart.UNCONNECTED);
            level.setBlock(pos, next, 3);
            play(level, pos, (powered ? ModSounds.SHELF_ACTIVATE : ModSounds.SHELF_DEACTIVATE).get());
            GameEvent.post(level, powered ? GameEvent.BLOCK_SWITCH : GameEvent.BLOCK_UNSWITCH, pos);
        }
    }

    @Override
    public void onRemove(BlockState state, World level, BlockPos pos, BlockState next, boolean moved) {
        if (!state.is(next.getBlock())) {
            if (level.getBlockEntity(pos) instanceof ShelfBlockEntity shelf) {
                InventoryHelper.dropContents(level, pos, shelf);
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
    private static int slotAt(BlockRayTraceResult hit, Direction facing) {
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
        return MathHelper.clamp(MathHelper.floor(across * ShelfBlockEntity.SIZE), 0, ShelfBlockEntity.SIZE - 1);
    }

    @Override
    public ActionResultType use(BlockState state, World level, BlockPos pos, PlayerEntity player, Hand hand, BlockRayTraceResult hit) {
        int slot = slotAt(hit, state.getValue(FACING));
        if (hand == Hand.OFF_HAND || slot < 0 || !(level.getBlockEntity(pos) instanceof ShelfBlockEntity shelf)) {
            return ActionResultType.PASS;
        }
        ItemStack held = player.getItemInHand(hand);
        if (level.isClientSide) {
            return held.isEmpty() ? ActionResultType.PASS : ActionResultType.SUCCESS;
        }
        if (state.getValue(POWERED)) {
            if (!swapHotbar(level, pos, player.inventory)) {
                return ActionResultType.CONSUME;
            }
            play(level, pos, ModSounds.SHELF_MULTI_SWAP.get());
            return ActionResultType.SUCCESS;
        }
        boolean placed = !held.isEmpty();
        ItemStack taken = shelf.swap(slot, held.copy());
        if (!placed && taken.isEmpty()) {
            return ActionResultType.PASS;
        }
        if (!(player.abilities.instabuild && taken.isEmpty())) {
            player.setItemInHand(hand, taken);
        }
        shelf.changed(GameEvent.BLOCK_CHANGE);
        play(level, pos, (taken.isEmpty() ? ModSounds.SHELF_PLACE_ITEM : placed ? ModSounds.SHELF_SINGLE_SWAP : ModSounds.SHELF_TAKE_ITEM).get());
        return ActionResultType.SUCCESS;
    }

    /** The row lines up with the right end of the hotbar. */
    private static boolean swapHotbar(World level, BlockPos pos, PlayerInventory inventory) {
        List<BlockPos> row = row(level, pos);
        boolean swapped = false;
        for (int i = 0; i < row.size(); i++) {
            if (level.getBlockEntity(row.get(i)) instanceof ShelfBlockEntity shelf) {
                for (int slot = 0; slot < ShelfBlockEntity.SIZE; slot++) {
                    int hotbar = PlayerInventory.getSelectionSize() - (row.size() - i) * ShelfBlockEntity.SIZE + slot;
                    ItemStack mine = inventory.removeItemNoUpdate(hotbar);
                    ItemStack theirs = shelf.swap(slot, mine);
                    if (!mine.isEmpty() || !theirs.isEmpty()) {
                        inventory.setItem(hotbar, theirs);
                        swapped = true;
                    }
                }
                inventory.setChanged();
                shelf.changed(GameEvent.MOB_INTERACT);
            }
        }
        return swapped;
    }

    private static void play(World level, BlockPos pos, SoundEvent sound) {
        level.playSound(null, pos, sound, SoundCategory.BLOCKS, 1.0F, 1.0F);
    }

    // ---- redstone, shape and water ----

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** One bit for each filled slot. {@link fr.frostbreker.onetwentyone.mixin.ComparatorBlockMixin} lets only a comparator behind the shelf read it. */
    @Override
    public int getAnalogOutputSignal(BlockState state, World level, BlockPos pos) {
        int signal = 0;
        if (level.getBlockEntity(pos) instanceof ShelfBlockEntity shelf) {
            for (int slot = 0; slot < ShelfBlockEntity.SIZE; slot++) {
                signal |= shelf.getItem(slot).isEmpty() ? 0 : 1 << slot;
            }
        }
        return signal;
    }

    @Override
    public TileEntity newBlockEntity(IBlockReader level) {
        return new ShelfBlockEntity();
    }

    @Override
    public BlockRenderType getRenderShape(BlockState state) {
        return BlockRenderType.MODEL;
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
    public VoxelShape getShape(BlockState state, IBlockReader level, BlockPos pos, ISelectionContext context) {
        return SHAPES[state.getValue(FACING).get2DDataValue()];
    }

    @Override
    public boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    public boolean isPathfindable(BlockState state, IBlockReader level, BlockPos pos, PathType type) {
        return type == PathType.WATER && state.getFluidState().is(FluidTags.WATER);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction side, BlockState neighbor, IWorld level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            Later.scheduleTick(level, pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, side, neighbor, level, pos, neighborPos);
    }
}
