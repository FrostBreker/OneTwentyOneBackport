package fr.frostbreker.onetwentyone.spring;

import fr.frostbreker.onetwentyone.common.block.LaterPlantBlock;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.common.compat.VoxelShape;
import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/** Dry grass. Bone meal makes the short one tall, and the tall one grows short grass beside it. */
public class DryGrassBlock extends LaterPlantBlock implements IGrowable {
    private static final VoxelShape SHORT = VoxelShape.box(2.0D, 0.0D, 2.0D, 14.0D, 10.0D, 14.0D);
    private static final VoxelShape TALL = VoxelShape.box(1.0D, 0.0D, 1.0D, 15.0D, 16.0D, 15.0D);
    private final boolean tall;

    public DryGrassBlock(boolean tall, Props properties) {
        super(properties);
        this.tall = tall;
    }

    @Override
    public Block.EnumOffsetType getOffsetType() {
        return Block.EnumOffsetType.XYZ;
    }

    @Override
    public VoxelShape getShape(IBlockState state, IBlockAccess level, BlockPos pos) {
        return this.tall ? TALL : SHORT;
    }

    @Override
    protected boolean mayPlaceOn(IBlockState state, IBlockAccess level, BlockPos pos) {
        return C.is(state, SpringToLife.DRY_VEGETATION_MAY_PLACE_ON);
    }

    @Override
    public void randomDisplayTick(IBlockState state, World level, BlockPos pos, Random random) {
        DesertSounds.dryGrass(level, pos, random);
    }

    @Override
    public boolean canGrow(World level, BlockPos pos, IBlockState state, boolean isClient) {
        return !this.tall || PlantSpread.canSpread(level, pos, SpringToLife.SHORT_DRY_GRASS.get().getDefaultState());
    }

    @Override
    public boolean canUseBonemeal(World level, Random random, BlockPos pos, IBlockState state) {
        return true;
    }

    @Override
    public void grow(World level, Random random, BlockPos pos, IBlockState state) {
        if (this.tall) {
            IBlockState grass = SpringToLife.SHORT_DRY_GRASS.get().getDefaultState();
            PlantSpread.findPlace(level, pos, grass, random).ifPresent(side -> level.setBlockState(side, grass));
        } else {
            level.setBlockState(pos, SpringToLife.TALL_DRY_GRASS.get().getDefaultState());
        }
    }
}
