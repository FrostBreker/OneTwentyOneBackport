package fr.frostbreker.onetwentyone.spring;

import fr.frostbreker.onetwentyone.common.block.LaterPlantBlock;
import fr.frostbreker.onetwentyone.common.compat.BlockItemUseContext;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.common.compat.VoxelShape;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.IGrowable;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/** One to four wildflowers in a block. */
public class WildflowersBlock extends LaterPlantBlock implements IGrowable {
    public static final int MIN_FLOWERS = 1;
    public static final int MAX_FLOWERS = 4;
    public static final PropertyDirection FACING = BlockHorizontal.FACING;
    public static final PropertyInteger AMOUNT = PropertyInteger.create("flower_amount", MIN_FLOWERS, MAX_FLOWERS);

    private static final SegmentShapes SHAPES = new SegmentShapes(3.0D);

    public WildflowersBlock(Props properties) {
        super(properties);
        this.setDefaultState(this.blockState.getBaseState()
                .withProperty(FACING, EnumFacing.NORTH)
                .withProperty(AMOUNT, MIN_FLOWERS));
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
    public boolean canBeReplaced(IBlockState state, BlockItemUseContext context) {
        return !context.isSecondaryUseActive()
                && Later.is(context.getItemInHand(), Item.getItemFromBlock(this))
                && state.getValue(AMOUNT) < MAX_FLOWERS
                || super.canBeReplaced(state, context);
    }

    @Override
    public VoxelShape getShape(IBlockState state, IBlockAccess level, BlockPos pos) {
        return SHAPES.get(state.getValue(FACING), state.getValue(AMOUNT));
    }

    @Override
    public IBlockState getStateForPlacement(BlockItemUseContext context) {
        IBlockState existingState = context.getLevel().getBlockState(context.getClickedPos());
        if (existingState.getBlock() == this) {
            return existingState.withProperty(AMOUNT, Math.min(MAX_FLOWERS, existingState.getValue(AMOUNT) + 1));
        }
        return this.getDefaultState().withProperty(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, AMOUNT);
    }

    @Override
    public boolean canGrow(World level, BlockPos pos, IBlockState state, boolean isClient) {
        return true;
    }

    @Override
    public boolean canUseBonemeal(World level, Random random, BlockPos pos, IBlockState state) {
        return true;
    }

    @Override
    public void grow(World level, Random random, BlockPos pos, IBlockState state) {
        int currentAmount = state.getValue(AMOUNT);
        if (currentAmount < MAX_FLOWERS) {
            level.setBlockState(pos, state.withProperty(AMOUNT, currentAmount + 1), 2);
        } else {
            spawnAsEntity(level, pos, new ItemStack(this));
        }
    }
}
