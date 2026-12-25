package fr.frostbreker.onetwentyone.garden.sign;

import fr.frostbreker.onetwentyone.common.compat.BlockItemUseContext;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.common.compat.VoxelShape;
import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Map;

/** Hangs from the block above. Its block entity knows whether both chains meet in the middle. */
public class CeilingHangingSignBlock extends HangingSignBlock {
    public static final PropertyInteger ROTATION = PropertyInteger.create("rotation", 0, 15);
    private static final VoxelShape PLANK_NORTH_SOUTH = VoxelShape.box(1.0D, 0.0D, 7.0D, 15.0D, 10.0D, 9.0D);
    private static final VoxelShape PLANK_EAST_WEST = VoxelShape.box(7.0D, 0.0D, 1.0D, 9.0D, 10.0D, 15.0D);
    private static final VoxelShape SHAPE_DEFAULT = VoxelShape.box(3.0D, 0.0D, 3.0D, 13.0D, 16.0D, 13.0D);

    public CeilingHangingSignBlock(Props properties) {
        super(properties);
        this.setDefaultState(this.blockState.getBaseState().withProperty(ROTATION, 0));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, ROTATION);
    }

    /** The chains need something in the middle of the lower side of the block above. */
    @Override
    public boolean canSurvive(IBlockState state, World level, BlockPos pos) {
        IBlockState above = level.getBlockState(pos.up());
        if (isHangingSign(above.getBlock())) {
            return true;
        }
        return switch (above.getBlockFaceShape(level, pos.up(), EnumFacing.DOWN)) {
            case SOLID, CENTER, CENTER_BIG, CENTER_SMALL, MIDDLE_POLE, MIDDLE_POLE_THIN, MIDDLE_POLE_THICK -> true;
            default -> false;
        };
    }

    /** Those of OneTwenty Backport too. */
    static boolean isHangingSign(Block block) {
        return block instanceof HangingSignBlock || block.getRegistryName() != null && block.getRegistryName().getPath().endsWith("_hanging_sign");
    }

    /** Both chains go to one point if the block above is small, if the sign above is turned, or if the player sneaks. */
    static boolean isAttached(World level, BlockPos pos, EnumFacing looking, boolean sneaking) {
        if (sneaking) {
            return true;
        }
        IBlockState above = level.getBlockState(pos.up());
        if (!isHangingSign(above.getBlock())) {
            return above.getBlockFaceShape(level, pos.up(), EnumFacing.DOWN) != BlockFaceShape.SOLID;
        }
        for (Map.Entry<IProperty<?>, Comparable<?>> value : above.getProperties().entrySet()) {
            if (value.getValue() instanceof EnumFacing facing) {
                return facing.getAxis() != looking.getAxis();
            }
            if (value.getValue() instanceof Integer rotation) {
                return rotation % 4 != 0 || EnumFacing.byHorizontalIndex(rotation / 4).getAxis() != looking.getAxis();
            }
        }
        return true;
    }

    @Override
    public IBlockState getStateForPlacement(BlockItemUseContext context) {
        boolean attached = isAttached(context.getLevel(), context.getClickedPos(), context.getHorizontalDirection(), context.isSecondaryUseActive());
        int rotation = attached ? MathHelper.floor((180.0F + context.getRotation()) * 16.0F / 360.0F + 0.5D) & 15
                : context.getHorizontalDirection().getOpposite().getHorizontalIndex() * 4;
        return this.getDefaultState().withProperty(ROTATION, rotation);
    }

    @Override
    public VoxelShape getShape(IBlockState state, IBlockAccess level, BlockPos pos) {
        int rotation = state.getValue(ROTATION);
        return rotation % 8 == 0 ? PLANK_NORTH_SOUTH : rotation % 4 == 0 ? PLANK_EAST_WEST : SHAPE_DEFAULT;
    }

    @Override
    protected boolean isPlaceForNext(IBlockState state, EnumFacing side) {
        return side == EnumFacing.DOWN;
    }

    @Override
    public IBlockState updateShape(IBlockState state, EnumFacing facing, IBlockState neighbor, World level, BlockPos pos, BlockPos neighborPos) {
        return facing == EnumFacing.UP && !this.canSurvive(state, level, pos) ? Blocks.AIR.getDefaultState() : state;
    }

    @Override
    public IBlockState withRotation(IBlockState state, Rotation rotation) {
        return state.withProperty(ROTATION, rotation.rotate(state.getValue(ROTATION), 16));
    }

    @Override
    public IBlockState withMirror(IBlockState state, Mirror mirror) {
        return state.withProperty(ROTATION, mirror.mirrorRotation(state.getValue(ROTATION), 16));
    }
}
