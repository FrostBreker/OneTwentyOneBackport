package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.onetwentyone.advancement.Progress;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.init.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;

import javax.annotation.Nullable;

/** The heart of a pale oak: between two logs of its axis, it wakes a creaking every night. */
public class CreakingHeartBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;
    public static final EnumProperty<CreakingHeartState> STATE = EnumProperty.create("creaking_heart_state", CreakingHeartState.class);
    /** Grown by the world: it gives experience. */
    public static final BooleanProperty NATURAL = BooleanProperty.create("natural");

    public CreakingHeartBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(AXIS, Direction.Axis.Y).setValue(STATE, CreakingHeartState.UPROOTED).setValue(NATURAL, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS, STATE, NATURAL);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CreakingHeartBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide || state.getValue(STATE) == CreakingHeartState.UPROOTED ? null
                : createTickerHelper(type, PaleGarden.CREAKING_HEART_ENTITY.get(), CreakingHeartBlockEntity::serverTick);
    }

    // --- logs ---------------------------------------------------------------------------------------------------

    public static boolean isRooted(BlockState state, LevelReader level, BlockPos pos) {
        Direction.Axis axis = state.getValue(AXIS);
        for (Direction.AxisDirection side : Direction.AxisDirection.values()) {
            BlockState log = level.getBlockState(pos.relative(Direction.fromAxisAndDirection(axis, side)));
            if (!log.is(ModTags.PALE_OAK_LOGS) || log.getValue(AXIS) != axis) {
                return false;
            }
        }
        return true;
    }

    private static BlockState wakeIfRooted(BlockState state, Level level, BlockPos pos) {
        if (state.getValue(STATE) != CreakingHeartState.UPROOTED || !isRooted(state, level, pos)) {
            return state;
        }
        return state.setValue(STATE, NightTime.isNight(level) ? CreakingHeartState.AWAKE : CreakingHeartState.DORMANT);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return wakeIfRooted(this.defaultBlockState().setValue(AXIS, context.getClickedFace().getAxis()), context.getLevel(), context.getClickedPos());
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (state.getValue(STATE) != CreakingHeartState.UPROOTED && placer instanceof Player player) {
            Progress.grant(player, "adventure/heart_transplanter");
        }
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        level.scheduleTick(pos, this, 1);
        return super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockState next = wakeIfRooted(state, level, pos);
        if (next != state) {
            level.setBlock(pos, next, 3);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (NightTime.isNight(level) && state.getValue(STATE) != CreakingHeartState.UPROOTED && random.nextInt(16) == 0 && isHidden(level, pos)) {
            level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), ModSounds.CREAKING_HEART_IDLE.get(), SoundSource.BLOCKS, 1.0F, 1.0F, false);
        }
    }

    private static boolean isHidden(Level level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            if (!level.getBlockState(pos.relative(direction)).is(ModTags.PALE_OAK_LOGS)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return RotatedPillarBlock.rotatePillar(state, rotation);
    }

    // --- end of the heart ---------------------------------------------------------------------------------------

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!state.is(next.getBlock())) {
            if (level.getBlockEntity(pos) instanceof CreakingHeartBlockEntity heart) {
                heart.removeProtector(null);
            }
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, next, moving);
    }

    @Override
    public void onBlockExploded(BlockState state, Level level, BlockPos pos, Explosion explosion) {
        if (level.getBlockEntity(pos) instanceof CreakingHeartBlockEntity heart) {
            heart.removeProtector(explosion.getDamageSource());
            if (explosion.getSourceMob() instanceof Player player) {
                this.giveExperience(player, state, level, pos);
            }
        }
        super.onBlockExploded(state, level, pos, explosion);
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (level.getBlockEntity(pos) instanceof CreakingHeartBlockEntity heart) {
            heart.removeProtector(DamageSource.playerAttack(player));
            this.giveExperience(player, state, level, pos);
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    private void giveExperience(Player player, BlockState state, Level level, BlockPos pos) {
        if (!player.getAbilities().instabuild && !player.isSpectator() && state.getValue(NATURAL) && level instanceof ServerLevel server) {
            this.popExperience(server, pos, Mth.nextInt(level.random, 20, 24));
        }
    }

    // --- redstone -----------------------------------------------------------------------------------------------

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return state.getValue(STATE) != CreakingHeartState.UPROOTED && level.getBlockEntity(pos) instanceof CreakingHeartBlockEntity heart ? heart.getSignal() : 0;
    }
}
