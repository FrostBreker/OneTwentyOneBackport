package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.compat.Cliffs;
import fr.frostbreker.onetwentyone.mixin.TridentAccessor;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.EndRodBlock;
import net.minecraft.block.IWaterLoggable;
import net.minecraft.block.material.PushReaction;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.util.Direction;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.Random;

/** Draws the lightning to itself and gives a redstone signal when it strikes. Caves and Cliffs Backport has the youngest one, and this mod the others. */
public class LightningRodBlock extends EndRodBlock implements IWaterLoggable {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final int RANGE = 128;
    private static final int SIGNAL_TIME = 8;

    public LightningRodBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.UP).setValue(WATERLOGGED, false).setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED, WATERLOGGED);
    }

    @Override
    public BlockState getStateForPlacement(BlockItemUseContext context) {
        return this.defaultBlockState().setValue(FACING, context.getClickedFace())
                .setValue(WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction side, BlockState neighbor, IWorld level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.getLiquidTicks().scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, side, neighbor, level, pos, neighborPos);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public PushReaction getPistonPushReaction(BlockState state) {
        return PushReaction.NORMAL;
    }

    // ---- signal ----

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState state, IBlockReader level, BlockPos pos, Direction side) {
        return state.getValue(POWERED) ? 15 : 0;
    }

    @Override
    public int getDirectSignal(BlockState state, IBlockReader level, BlockPos pos, Direction side) {
        return state.getValue(FACING) == side ? this.getSignal(state, level, pos, side) : 0;
    }

    private void updateNeighbours(BlockState state, World level, BlockPos pos) {
        level.updateNeighborsAt(pos.relative(state.getValue(FACING).getOpposite()), this);
    }

    public void onLightningStrike(BlockState state, World level, BlockPos pos) {
        level.setBlock(pos, state.setValue(POWERED, true), 3);
        this.updateNeighbours(state, level, pos);
        level.getBlockTicks().scheduleTick(pos, this, SIGNAL_TIME);
        if (level instanceof ServerWorld server) {
            sparks(server, pos, state.getValue(FACING).getAxis());
        }
    }

    @Override
    public void tick(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        level.setBlock(pos, state.setValue(POWERED, false), 3);
        this.updateNeighbours(state, level, pos);
    }

    @Override
    public void onRemove(BlockState state, World level, BlockPos pos, BlockState next, boolean moved) {
        if (!state.is(next.getBlock())) {
            if (state.getValue(POWERED)) {
                this.updateNeighbours(state, level, pos);
            }
            super.onRemove(state, level, pos, next, moved);
        }
    }

    @Override
    public void onPlace(BlockState state, World level, BlockPos pos, BlockState old, boolean moved) {
        if (!state.is(old.getBlock()) && state.getValue(POWERED) && !level.getBlockTicks().hasScheduledTick(pos, this)) {
            level.setBlock(pos, state.setValue(POWERED, false), 18);
        }
    }

    // ---- sparks ----

    private static IParticleData spark() {
        return Cliffs.particle("electric_spark", ParticleTypes.CRIT);
    }

    private static void sparks(ServerWorld level, BlockPos pos, Direction.Axis axis) {
        double wide = 0.125D;
        level.sendParticles(spark(), pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, MathHelper.nextInt(level.random, 10, 19), axis == Direction.Axis.X ? 0.5D : wide,
                axis == Direction.Axis.Y ? 0.5D : wide, axis == Direction.Axis.Z ? 0.5D : wide, 0.1D);
    }

    @Override
    public void animateTick(BlockState state, World level, BlockPos pos, Random random) {
        if (level.isThundering() && level.random.nextInt(200) <= level.getGameTime() % 200L && pos.getY() == level.getHeight(Heightmap.Type.WORLD_SURFACE, pos.getX(), pos.getZ()) - 1) {
            Direction.Axis axis = state.getValue(FACING).getAxis();
            for (int i = MathHelper.nextInt(random, 1, 2); i > 0; i--) {
                double[] at = new double[3];
                for (Direction.Axis way : Direction.Axis.values()) {
                    at[way.ordinal()] = 0.5D + MathHelper.nextDouble(random, -1.0D, 1.0D) * (way == axis ? 0.5D : 0.125D);
                }
                level.addParticle(spark(), pos.getX() + at[0], pos.getY() + at[1], pos.getZ() + at[2], 0.0D, 0.0D, 0.0D);
            }
        }
    }

    // ---- lightning ----

    /** A trident with Channeling calls the lightning. */
    @Override
    public void onProjectileHit(World level, BlockState state, BlockRayTraceResult hit, ProjectileEntity projectile) {
        BlockPos pos = hit.getBlockPos();
        if (level.isClientSide || !level.isThundering() || !(projectile instanceof TridentEntity) || !EnchantmentHelper.hasChanneling(((TridentAccessor) projectile).onetwentyone$getItem()) || !level.canSeeSky(pos)) {
            return;
        }
        LightningBoltEntity bolt = EntityType.LIGHTNING_BOLT.create(level);
        bolt.moveTo(Vector3d.atBottomCenterOf(pos.above()));
        Entity owner = projectile.getOwner();
        bolt.setCause(owner instanceof ServerPlayerEntity player ? player : null);
        level.addFreshEntity(bolt);
        level.playSound(null, pos, SoundEvents.TRIDENT_THUNDER, SoundCategory.WEATHER, 5.0F, 1.0F);
    }

    /** The nearest rod that is the highest block of its column, in the loaded chunks around. */
    @Nullable
    public static BlockPos findRod(ServerWorld level, BlockPos strike) {
        BlockPos best = null;
        double shortest = (double) RANGE * RANGE;
        BlockPos.Mutable cursor = new BlockPos.Mutable();
        for (int x = strike.getX() - RANGE >> 4; x <= strike.getX() + RANGE >> 4; x++) {
            for (int z = strike.getZ() - RANGE >> 4; z <= strike.getZ() + RANGE >> 4; z++) {
                Chunk chunk = level.getChunkSource().getChunkNow(x, z);
                for (int i = 0; chunk != null && i < 256; i++) {
                    cursor.set((x << 4) + (i & 15), 0, (z << 4) + (i >> 4));
                    cursor.setY(chunk.getHeight(Heightmap.Type.WORLD_SURFACE, cursor.getX(), cursor.getZ()));
                    double distance = cursor.distSqr(strike);
                    if (distance <= shortest && chunk.getBlockState(cursor).getBlock() instanceof LightningRodBlock) {
                        best = cursor.immutable();
                        shortest = distance;
                    }
                }
            }
        }
        return best;
    }
}
