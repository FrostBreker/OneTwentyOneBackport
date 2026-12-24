package fr.frostbreker.onetwentyone.spring;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.BushBlock;
import net.minecraft.block.IGrowable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import java.util.Random;

/** Dry grass. Bone meal makes the short one tall, and the tall one grows short grass beside it. */
public class DryGrassBlock extends BushBlock implements IGrowable {
    private static final VoxelShape SHORT = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 10.0D, 14.0D);
    private static final VoxelShape TALL = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 16.0D, 15.0D);
    private final boolean tall;

    public DryGrassBlock(boolean tall, Properties properties) {
        super(properties);
        this.tall = tall;
    }

    @Override
    public OffsetType getOffsetType() {
        return OffsetType.XYZ;
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader level, BlockPos pos, ISelectionContext context) {
        return this.tall ? TALL : SHORT;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, IBlockReader level, BlockPos pos) {
        return state.is(SpringToLife.DRY_VEGETATION_MAY_PLACE_ON);
    }

    @Override
    public void animateTick(BlockState state, World level, BlockPos pos, Random random) {
        DesertSounds.dryGrass(level, pos, random);
    }

    @Override
    public boolean isValidBonemealTarget(IBlockReader level, BlockPos pos, BlockState state, boolean isClient) {
        return !this.tall || PlantSpread.canSpread(level, pos, SpringToLife.SHORT_DRY_GRASS.get().defaultBlockState());
    }

    @Override
    public boolean isBonemealSuccess(World level, Random random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerWorld level, Random random, BlockPos pos, BlockState state) {
        if (this.tall) {
            BlockState grass = SpringToLife.SHORT_DRY_GRASS.get().defaultBlockState();
            PlantSpread.findPlace(level, pos, grass, random).ifPresent(side -> level.setBlockAndUpdate(side, grass));
        } else {
            level.setBlockAndUpdate(pos, SpringToLife.TALL_DRY_GRASS.get().defaultBlockState());
        }
    }
}
