package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.common.block.LaterBlock;
import fr.frostbreker.onetwentyone.common.compat.BlockItemUseContext;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.common.compat.VoxelShape;
import net.minecraft.block.material.EnumPushReaction;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** A lantern that stands or hangs. */
public class LanternBlock extends LaterBlock {
    public static final PropertyBool HANGING = PropertyBool.create("hanging");
    private static final VoxelShape STANDING = VoxelShape.or(VoxelShape.box(5.0D, 0.0D, 5.0D, 11.0D, 7.0D, 11.0D), VoxelShape.box(6.0D, 7.0D, 6.0D, 10.0D, 9.0D, 10.0D));
    private static final VoxelShape HUNG = VoxelShape.or(VoxelShape.box(5.0D, 1.0D, 5.0D, 11.0D, 8.0D, 11.0D), VoxelShape.box(6.0D, 8.0D, 6.0D, 10.0D, 10.0D, 10.0D));

    public LanternBlock(Props properties) {
        super(properties);
        this.setDefaultState(this.blockState.getBaseState().withProperty(HANGING, false));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, HANGING);
    }

    @Override
    public @Nullable IBlockState getStateForPlacement(BlockItemUseContext context) {
        for (EnumFacing side : context.getNearestLookingDirections()) {
            if (side.getAxis() == EnumFacing.Axis.Y) {
                IBlockState state = this.getDefaultState().withProperty(HANGING, side == EnumFacing.UP);
                if (this.canSurvive(state, context.getLevel(), context.getClickedPos())) {
                    return state;
                }
            }
        }
        return null;
    }

    @Override
    public boolean canSurvive(IBlockState state, World level, BlockPos pos) {
        EnumFacing hold = state.getValue(HANGING) ? EnumFacing.UP : EnumFacing.DOWN;
        BlockFaceShape face = level.getBlockState(pos.offset(hold)).getBlockFaceShape(level, pos.offset(hold), hold.getOpposite());
        return switch (face) {
            case SOLID, CENTER, CENTER_BIG, CENTER_SMALL, MIDDLE_POLE, MIDDLE_POLE_THICK, MIDDLE_POLE_THIN -> true;
            default -> false;
        };
    }

    @Override
    public IBlockState updateShape(IBlockState state, EnumFacing side, IBlockState neighbor, World level, BlockPos pos, BlockPos neighborPos) {
        return this.canSurvive(state, level, pos) ? state : Blocks.AIR.getDefaultState();
    }

    @Override
    public EnumPushReaction getPushReaction(IBlockState state) {
        return EnumPushReaction.DESTROY;
    }

    @Override
    public VoxelShape getShape(IBlockState state, IBlockAccess level, BlockPos pos) {
        return state.getValue(HANGING) ? HUNG : STANDING;
    }
}
