package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.common.block.LaterContainerBlock;
import fr.frostbreker.onetwentyone.common.compat.BlockItemUseContext;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.common.compat.VoxelShape;
import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.BlockRedstoneComparator;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/** A shelf shows three stacks. With a redstone signal, up to three shelves in a row swap their content with the hotbar at once. */
public class ShelfBlock extends LaterContainerBlock {
    public static final PropertyDirection FACING = BlockHorizontal.FACING;
    public static final PropertyBool POWERED = PropertyBool.create("powered");
    public static final PropertyEnum<ShelfPart> PART = PropertyEnum.create("side_chain", ShelfPart.class);
    private static final int LONGEST_ROW = 3;
    private static final VoxelShape[] SHAPES = new VoxelShape[4];

    static {
        for (EnumFacing side : EnumFacing.Plane.HORIZONTAL) {
            SHAPES[side.getHorizontalIndex()] = VoxelShape.or(slab(side, 12.0D, 16.0D, 11.0D, 13.0D), slab(side, 0.0D, 16.0D, 13.0D, 16.0D), slab(side, 0.0D, 4.0D, 11.0D, 13.0D));
        }
    }

    public ShelfBlock(Props properties) {
        super(properties);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(POWERED, false).withProperty(PART, ShelfPart.UNCONNECTED));
    }

    /** A box of the shelf that faces north, turned to the given side. */
    private static VoxelShape slab(EnumFacing side, double bottom, double top, double front, double back) {
        return switch (side) {
            case SOUTH -> VoxelShape.box(0.0D, bottom, 16.0D - back, 16.0D, top, 16.0D - front);
            case WEST -> VoxelShape.box(front, bottom, 0.0D, back, top, 16.0D);
            case EAST -> VoxelShape.box(16.0D - back, bottom, 0.0D, 16.0D - front, top, 16.0D);
            default -> VoxelShape.box(0.0D, bottom, front, 16.0D, top, back);
        };
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, POWERED, PART);
    }

    /** Only the block entity has room for the place in the row. */
    @Override
    protected boolean isSaved(IProperty<?> property) {
        return property != PART;
    }

    @Override
    public IBlockState getActualState(IBlockState state, IBlockAccess level, BlockPos pos) {
        return state.withProperty(PART, partOf(level, pos));
    }

    private static ShelfPart partOf(IBlockAccess level, BlockPos pos) {
        return level.getTileEntity(pos) instanceof ShelfBlockEntity shelf ? shelf.getPart() : ShelfPart.UNCONNECTED;
    }

    @Override
    public IBlockState getStateForPlacement(BlockItemUseContext context) {
        World level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        return this.getDefaultState().withProperty(FACING, context.getHorizontalDirection().getOpposite()).withProperty(POWERED, level.isBlockPowered(pos));
    }

    // ---- rows ----

    private static boolean isPoweredShelf(IBlockState state, EnumFacing facing) {
        return state.getBlock() instanceof ShelfBlock && state.getValue(POWERED) && state.getValue(FACING) == facing;
    }

    /** The shelves tied to this one, itself included, from left to right. */
    public static List<BlockPos> row(IBlockAccess level, BlockPos pos) {
        IBlockState state = level.getBlockState(pos);
        List<BlockPos> row = new ArrayList<>();
        if (!(state.getBlock() instanceof ShelfBlock) || !state.getValue(POWERED)) {
            return row;
        }
        EnumFacing facing = state.getValue(FACING);
        row.add(pos);
        BlockPos left = pos;
        while (row.size() < LONGEST_ROW && partOf(level, left).isTiedLeft()) {
            left = left.offset(facing.rotateY());
            if (!isPoweredShelf(level.getBlockState(left), facing)) {
                break;
            }
            row.add(0, left);
        }
        BlockPos right = pos;
        while (row.size() < LONGEST_ROW && partOf(level, right).isTiedRight()) {
            right = right.offset(facing.rotateYCCW());
            if (!isPoweredShelf(level.getBlockState(right), facing)) {
                break;
            }
            row.add(right);
        }
        return row;
    }

    private static void setPart(World level, BlockPos pos, boolean left, boolean right) {
        if (level.getTileEntity(pos) instanceof ShelfBlockEntity shelf) {
            shelf.setPart(ShelfPart.of(left, right));
        }
    }

    private static void tie(World level, BlockPos pos, EnumFacing facing) {
        BlockPos left = pos.offset(facing.rotateY());
        BlockPos right = pos.offset(facing.rotateYCCW());
        int before = isPoweredShelf(level.getBlockState(left), facing) ? row(level, left).size() : 0;
        int after = isPoweredShelf(level.getBlockState(right), facing) ? row(level, right).size() : 0;
        boolean tiedLeft = before > 0 && 1 + before <= LONGEST_ROW;
        boolean tiedRight = after > 0 && 1 + (tiedLeft ? before : 0) + after <= LONGEST_ROW;
        if (tiedLeft) {
            setPart(level, left, partOf(level, left).isTiedLeft(), true);
        }
        if (tiedRight) {
            setPart(level, right, true, partOf(level, right).isTiedRight());
        }
        setPart(level, pos, tiedLeft, tiedRight);
    }

    private static void untie(World level, BlockPos pos, EnumFacing facing) {
        BlockPos left = pos.offset(facing.rotateY());
        BlockPos right = pos.offset(facing.rotateYCCW());
        if (isPoweredShelf(level.getBlockState(left), facing)) {
            setPart(level, left, partOf(level, left).isTiedLeft(), false);
        }
        if (isPoweredShelf(level.getBlockState(right), facing)) {
            setPart(level, right, false, partOf(level, right).isTiedRight());
        }
    }

    @Override
    public void onPlace(IBlockState state, World level, BlockPos pos, IBlockState old, boolean moved) {
        if (!level.isRemote && state.getValue(POWERED)) {
            tie(level, pos, state.getValue(FACING));
        }
    }

    @Override
    public void neighborChanged(IBlockState state, World level, BlockPos pos, Block block, BlockPos from, boolean moved) {
        boolean powered = level.isBlockPowered(pos);
        if (!level.isRemote && state.getValue(POWERED) != powered) {
            level.setBlockState(pos, state.withProperty(POWERED, powered), 3);
            if (powered) {
                tie(level, pos, state.getValue(FACING));
            } else {
                untie(level, pos, state.getValue(FACING));
                setPart(level, pos, false, false);
            }
            play(level, pos, (powered ? ModSounds.SHELF_ACTIVATE : ModSounds.SHELF_DEACTIVATE).get());
            GameEvent.post(level, powered ? GameEvent.BLOCK_SWITCH : GameEvent.BLOCK_UNSWITCH, pos);
        }
    }

    @Override
    public void onRemove(IBlockState state, World level, BlockPos pos, IBlockState next, boolean moved) {
        if (state.getBlock() != next.getBlock()) {
            if (level.getTileEntity(pos) instanceof ShelfBlockEntity shelf) {
                InventoryHelper.dropInventoryItems(level, pos, shelf);
                level.updateComparatorOutputLevel(pos, this);
            }
            if (state.getValue(POWERED)) {
                untie(level, pos, state.getValue(FACING));
            }
        }
        super.onRemove(state, level, pos, next, moved);
    }

    // ---- use ----

    /** The slot in front of the hit, or -1 when the hit is not on the front. */
    private static int slotAt(RayTraceResult hit, EnumFacing facing) {
        if (hit.sideHit != facing) {
            return -1;
        }
        double x = hit.hitVec.x - hit.getBlockPos().getX();
        double z = hit.hitVec.z - hit.getBlockPos().getZ();
        double across = switch (facing) {
            case NORTH -> 1.0D - x;
            case SOUTH -> x;
            case WEST -> z;
            default -> 1.0D - z;
        };
        return MathHelper.clamp(MathHelper.floor(across * ShelfBlockEntity.SIZE), 0, ShelfBlockEntity.SIZE - 1);
    }

    @Override
    public EnumActionResult use(IBlockState state, World level, BlockPos pos, EntityPlayer player, EnumHand hand, RayTraceResult hit) {
        int slot = slotAt(hit, state.getValue(FACING));
        if (hand == EnumHand.OFF_HAND || slot < 0 || !(level.getTileEntity(pos) instanceof ShelfBlockEntity shelf)) {
            return EnumActionResult.PASS;
        }
        ItemStack held = player.getHeldItem(hand);
        if (level.isRemote) {
            return held.isEmpty() ? EnumActionResult.PASS : EnumActionResult.SUCCESS;
        }
        if (state.getValue(POWERED)) {
            if (!swapHotbar(level, pos, player.inventory)) {
                return EnumActionResult.SUCCESS;
            }
            play(level, pos, ModSounds.SHELF_MULTI_SWAP.get());
            return EnumActionResult.SUCCESS;
        }
        boolean placed = !held.isEmpty();
        ItemStack taken = shelf.swap(slot, held.copy());
        if (!placed && taken.isEmpty()) {
            return EnumActionResult.PASS;
        }
        if (!(player.capabilities.isCreativeMode && taken.isEmpty())) {
            player.setHeldItem(hand, taken);
        }
        shelf.changed(GameEvent.BLOCK_CHANGE);
        play(level, pos, (taken.isEmpty() ? ModSounds.SHELF_PLACE_ITEM : placed ? ModSounds.SHELF_SINGLE_SWAP : ModSounds.SHELF_TAKE_ITEM).get());
        return EnumActionResult.SUCCESS;
    }

    /** The row lines up with the right end of the hotbar. */
    private static boolean swapHotbar(World level, BlockPos pos, InventoryPlayer inventory) {
        List<BlockPos> row = row(level, pos);
        boolean swapped = false;
        for (int i = 0; i < row.size(); i++) {
            if (level.getTileEntity(row.get(i)) instanceof ShelfBlockEntity shelf) {
                for (int slot = 0; slot < ShelfBlockEntity.SIZE; slot++) {
                    int hotbar = InventoryPlayer.getHotbarSize() - (row.size() - i) * ShelfBlockEntity.SIZE + slot;
                    ItemStack mine = inventory.removeStackFromSlot(hotbar);
                    ItemStack theirs = shelf.swap(slot, mine);
                    if (!mine.isEmpty() || !theirs.isEmpty()) {
                        inventory.setInventorySlotContents(hotbar, theirs);
                        swapped = true;
                    }
                }
                inventory.markDirty();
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
    public boolean hasComparatorInputOverride(IBlockState state) {
        return true;
    }

    /** A comparator stands behind the shelf, or behind the block there. */
    private static boolean isReadFromBehind(World level, BlockPos pos, EnumFacing back) {
        for (int distance = 1; distance <= 2; distance++) {
            IBlockState behind = level.getBlockState(pos.offset(back, distance));
            if (behind.getBlock() instanceof BlockRedstoneComparator) {
                return behind.getValue(BlockHorizontal.FACING) == back.getOpposite();
            }
        }
        return false;
    }

    /** One bit for each filled slot. Only a comparator behind the shelf reads it. */
    @Override
    public int getComparatorInputOverride(IBlockState state, World level, BlockPos pos) {
        if (!isReadFromBehind(level, pos, state.getValue(FACING).getOpposite())) {
            return 0;
        }
        int signal = 0;
        if (level.getTileEntity(pos) instanceof ShelfBlockEntity shelf) {
            for (int slot = 0; slot < ShelfBlockEntity.SIZE; slot++) {
                signal |= shelf.getStackInSlot(slot).isEmpty() ? 0 : 1 << slot;
            }
        }
        return signal;
    }

    @Override
    public TileEntity createNewTileEntity(World level, int meta) {
        return new ShelfBlockEntity();
    }

    @Override
    public IBlockState withRotation(IBlockState state, Rotation rotation) {
        return state.withProperty(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public IBlockState withMirror(IBlockState state, Mirror mirror) {
        return state.withRotation(mirror.toRotation(state.getValue(FACING)));
    }

    @Override
    public VoxelShape getShape(IBlockState state, IBlockAccess level, BlockPos pos) {
        return SHAPES[state.getValue(FACING).getHorizontalIndex()];
    }

}
