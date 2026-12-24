package fr.frostbreker.onetwentyone.ghast;

import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.IWaterLoggable;
import net.minecraft.entity.LivingEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.pathfinding.PathType;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.util.Direction;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.Random;

/** Drinks in water, and becomes a little happy ghast after twenty minutes. Dries again out of water. */
public class DriedGhastBlock extends HorizontalBlock implements IWaterLoggable {
    public static final IntegerProperty HYDRATION = IntegerProperty.create("hydration", 0, 3);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    static final int STAGE_TICKS = 5000;
    private static final VoxelShape SHAPE = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 10.0D, 13.0D);

    public DriedGhastBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(HYDRATION, 0).setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(FACING, HYDRATION, WATERLOGGED);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader level, BlockPos pos, ISelectionContext context) {
        return SHAPE;
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, IWorld level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            Later.scheduleTick(level, pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }

    @Override
    public void randomTick(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        if ((state.getValue(WATERLOGGED) || state.getValue(HYDRATION) > 0) && !level.getBlockTicks().hasScheduledTick(pos, this)) {
            Later.scheduleTick(level, pos, this, STAGE_TICKS);
        }
    }

    @Override
    public void tick(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        int hydration = state.getValue(HYDRATION);
        if (!state.getValue(WATERLOGGED)) {
            if (hydration > 0) {
                change(level, pos, state, hydration - 1);
            }
        } else if (hydration < 3) {
            level.playSound(null, pos, ModSounds.DRIED_GHAST_TRANSITION.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
            change(level, pos, state, hydration + 1);
        } else {
            wake(level, pos, state);
        }
    }

    private static void change(ServerWorld level, BlockPos pos, BlockState state, int hydration) {
        level.setBlock(pos, state.setValue(HYDRATION, hydration), 2);
        GameEvent.post(level, GameEvent.BLOCK_CHANGE, pos);
    }

    private static void wake(ServerWorld level, BlockPos pos, BlockState state) {
        level.removeBlock(pos, false);
        HappyGhast ghast = ChaseTheSkies.HAPPY_GHAST.get().create(level);
        if (ghast != null) {
            float yaw = state.getValue(FACING).toYRot();
            Vector3d bottom = Vector3d.atBottomCenterOf(pos);
            ghast.setBaby(true);
            ghast.setYHeadRot(yaw);
            ghast.moveTo(bottom.x, bottom.y, bottom.z, yaw, 0.0F);
            level.addFreshEntity(ghast);
            level.playSound(null, ghast, ModSounds.GHASTLING_SPAWN.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
    }

    @Override
    public void animateTick(BlockState state, World level, BlockPos pos, Random random) {
        double x = pos.getX() + 0.5D;
        double y = pos.getY() + 0.5D;
        double z = pos.getZ() + 0.5D;
        boolean wet = state.getValue(WATERLOGGED);
        if (random.nextInt(40) == 0 && (wet || level.getBlockState(pos.below()).is(ChaseTheSkies.DRIED_GHAST_SOUNDS))) {
            SoundEvent sound = wet ? ModSounds.DRIED_GHAST_AMBIENT_WATER.get() : ModSounds.DRIED_GHAST_AMBIENT.get();
            level.playLocalSound(x, y, z, sound, SoundCategory.BLOCKS, 1.0F, 1.0F, false);
        }
        if (random.nextInt(6) == 0) {
            if (wet) {
                level.addParticle(ParticleTypes.HAPPY_VILLAGER, x + (random.nextFloat() * 2.0F - 1.0F) / 3.0F, y + 0.4D, z + (random.nextFloat() * 2.0F - 1.0F) / 3.0F,
                        0.0D, random.nextFloat(), 0.0D);
            } else {
                level.addParticle(ModParticles.WHITE_SMOKE.get(), x, y, z, 0.0D, 0.02D, 0.0D);
            }
        }
    }

    @Override
    public BlockState getStateForPlacement(BlockItemUseContext context) {
        return this.defaultBlockState().setValue(WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER)
                .setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public void setPlacedBy(World level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        level.playSound(null, pos, state.getValue(WATERLOGGED) ? ModSounds.DRIED_GHAST_PLACE_IN_WATER.get() : ModSounds.DRIED_GHAST_PLACE.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
    }

    @Override
    @SuppressWarnings("deprecation")
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public boolean placeLiquid(IWorld level, BlockPos pos, BlockState state, FluidState fluid) {
        if (!IWaterLoggable.super.placeLiquid(level, pos, state, fluid)) {
            return false;
        }
        level.playSound(null, pos, ModSounds.DRIED_GHAST_PLACE_IN_WATER.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
        return true;
    }

    @Override
    public boolean isPathfindable(BlockState state, IBlockReader level, BlockPos pos, PathType type) {
        return false;
    }
}
