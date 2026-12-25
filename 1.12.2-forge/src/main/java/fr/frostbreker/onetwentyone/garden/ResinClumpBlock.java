package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.onetwentyone.common.block.LaterBlock;
import fr.frostbreker.onetwentyone.common.compat.BlockItemUseContext;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.common.compat.VoxelShape;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Random;

/**
 * Resin on the faces of the blocks around, like glow lichen without its light nor its growth. A block of this version cannot save six faces: there are
 * four blocks, which tell whether the floor and the ceiling have resin, and each saves the four other sides.
 */
public class ResinClumpBlock extends LaterBlock {
    private static final PropertyBool[] SIDES = {PropertyBool.create("south"), PropertyBool.create("west"), PropertyBool.create("north"), PropertyBool.create("east")};
    /** A layer of one pixel on each side, by the number of the direction. */
    private static final VoxelShape[] LAYERS = Arrays.stream(EnumFacing.values()).map(ResinClumpBlock::layer).toArray(VoxelShape[]::new);
    private final boolean floor;
    private final boolean ceiling;

    public ResinClumpBlock(boolean floor, boolean ceiling, Props properties) {
        super(properties);
        this.floor = floor;
        this.ceiling = ceiling;
        IBlockState state = this.blockState.getBaseState();
        for (PropertyBool side : SIDES) {
            state = state.withProperty(side, false);
        }
        this.setDefaultState(state);
    }

    private static VoxelShape layer(EnumFacing side) {
        double[] from = new double[3];
        double[] to = {16.0D, 16.0D, 16.0D};
        int axis = side.getAxis().ordinal();
        if (side.getAxisDirection() == EnumFacing.AxisDirection.POSITIVE) {
            from[axis] = 15.0D;
        } else {
            to[axis] = 1.0D;
        }
        return VoxelShape.box(from[0], from[1], from[2], to[0], to[1], to[2]);
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, SIDES);
    }

    // --- faces --------------------------------------------------------------------------------------------------

    public static boolean hasFace(IBlockState state, EnumFacing side) {
        ResinClumpBlock block = (ResinClumpBlock) state.getBlock();
        return switch (side) {
            case DOWN -> block.floor;
            case UP -> block.ceiling;
            default -> state.getValue(SIDES[side.getHorizontalIndex()]);
        };
    }

    public static IBlockState withFace(IBlockState state, EnumFacing side, boolean resin) {
        if (side.getAxis().isHorizontal()) {
            return state.withProperty(SIDES[side.getHorizontalIndex()], resin);
        }
        boolean floor = side == EnumFacing.DOWN ? resin : hasFace(state, EnumFacing.DOWN);
        boolean ceiling = side == EnumFacing.UP ? resin : hasFace(state, EnumFacing.UP);
        IBlockState next = PaleGarden.resinClump(floor, ceiling).getDefaultState();
        for (PropertyBool one : SIDES) {
            next = next.withProperty(one, state.getValue(one));
        }
        return next;
    }

    public static int countFaces(IBlockState state) {
        return (int) Arrays.stream(EnumFacing.values()).filter(side -> hasFace(state, side)).count();
    }

    public static boolean canAttachTo(IBlockAccess level, EnumFacing side, BlockPos wall, IBlockState state) {
        return Later.canAttachTo(level, side, wall, state);
    }

    @Override
    public VoxelShape getShape(IBlockState state, IBlockAccess level, BlockPos pos) {
        VoxelShape shape = VoxelShape.EMPTY;
        for (EnumFacing side : EnumFacing.values()) {
            if (hasFace(state, side)) {
                shape = VoxelShape.or(shape, LAYERS[side.ordinal()]);
            }
        }
        return shape.isEmpty() ? VoxelShape.BLOCK : shape;
    }

    @Override
    public boolean canSurvive(IBlockState state, World level, BlockPos pos) {
        for (EnumFacing side : EnumFacing.values()) {
            BlockPos wall = pos.offset(side);
            if (hasFace(state, side) && !canAttachTo(level, side, wall, level.getBlockState(wall))) {
                return false;
            }
        }
        return countFaces(state) > 0;
    }

    @Override
    public IBlockState updateShape(IBlockState state, EnumFacing side, IBlockState neighbor, World level, BlockPos pos, BlockPos neighborPos) {
        IBlockState left = hasFace(state, side) && !canAttachTo(level, side, neighborPos, neighbor) ? withFace(state, side, false) : state;
        return countFaces(left) == 0 ? Blocks.AIR.getDefaultState() : left;
    }

    // --- placement ----------------------------------------------------------------------------------------------

    @Override
    public boolean canBeReplaced(IBlockState state, BlockItemUseContext context) {
        return context.getItemInHand().getItem() == PaleGarden.RESIN_CLUMP_ITEM.get() && countFaces(state) < 6;
    }

    /** One more face, on the side the player looks at. */
    @Override
    public @Nullable IBlockState getStateForPlacement(BlockItemUseContext context) {
        BlockPos pos = context.getClickedPos();
        IBlockState there = context.getLevel().getBlockState(pos);
        IBlockState base = there.getBlock() instanceof ResinClumpBlock ? there : this.getDefaultState();
        for (EnumFacing side : context.getNearestLookingDirections()) {
            BlockPos wall = pos.offset(side);
            if (!hasFace(base, side) && canAttachTo(context.getLevel(), side, wall, context.getLevel().getBlockState(wall))) {
                return withFace(base, side, true);
            }
        }
        return null;
    }

    @Override
    public IBlockState withRotation(IBlockState state, Rotation rotation) {
        IBlockState turned = state;
        for (EnumFacing side : EnumFacing.Plane.HORIZONTAL) {
            turned = withFace(turned, rotation.rotate(side), hasFace(state, side));
        }
        return turned;
    }

    @Override
    public IBlockState withMirror(IBlockState state, Mirror mirror) {
        IBlockState turned = state;
        for (EnumFacing side : EnumFacing.Plane.HORIZONTAL) {
            turned = withFace(turned, mirror.mirror(side), hasFace(state, side));
        }
        return turned;
    }

    // --- item ---------------------------------------------------------------------------------------------------

    @Override
    public Item getItemDropped(IBlockState state, Random random, int fortune) {
        return PaleGarden.RESIN_CLUMP_ITEM.get();
    }

    @Override
    public int quantityDropped(IBlockState state, int fortune, Random random) {
        return countFaces(state);
    }

    @Override
    protected boolean canSilkHarvest() {
        return false;
    }

    @Override
    public ItemStack getItem(World level, BlockPos pos, IBlockState state) {
        return new ItemStack(PaleGarden.RESIN_CLUMP_ITEM.get());
    }
}
