package fr.frostbreker.onetwentyone.spring;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Random;

/** Dry grass. Bone meal makes the short one tall, and the tall one grows short grass beside it. */
public class DryGrassBlock extends BushBlock implements BonemealableBlock {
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
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.tall ? TALL : SHORT;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(SpringToLife.DRY_VEGETATION_MAY_PLACE_ON);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, Random random) {
        DesertSounds.dryGrass(level, pos, random);
    }

    @Override
    public boolean isValidBonemealTarget(BlockGetter level, BlockPos pos, BlockState state, boolean isClient) {
        return !this.tall || PlantSpread.canSpread(level, pos, SpringToLife.SHORT_DRY_GRASS.get().defaultBlockState());
    }

    @Override
    public boolean isBonemealSuccess(Level level, Random random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, Random random, BlockPos pos, BlockState state) {
        if (this.tall) {
            BlockState grass = SpringToLife.SHORT_DRY_GRASS.get().defaultBlockState();
            PlantSpread.findPlace(level, pos, grass, random).ifPresent(side -> level.setBlockAndUpdate(side, grass));
        } else {
            level.setBlockAndUpdate(pos, SpringToLife.TALL_DRY_GRASS.get().defaultBlockState());
        }
    }
}
