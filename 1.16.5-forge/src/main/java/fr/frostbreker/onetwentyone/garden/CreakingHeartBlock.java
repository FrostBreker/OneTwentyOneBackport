package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.onetwentyone.advancement.Progress;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.init.ModTags;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.ContainerBlock;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Direction;
import net.minecraft.util.Rotation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.Random;

/** The heart of a pale oak: between two logs of its axis, it wakes a creaking every night. */
public class CreakingHeartBlock extends ContainerBlock {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;
    public static final EnumProperty<CreakingHeartState> STATE = EnumProperty.create("creaking_heart_state", CreakingHeartState.class);
    /** Grown by the world: it gives experience. */
    public static final BooleanProperty NATURAL = BooleanProperty.create("natural");

    public CreakingHeartBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(AXIS, Direction.Axis.Y).setValue(STATE, CreakingHeartState.UPROOTED).setValue(NATURAL, false));
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(AXIS, STATE, NATURAL);
    }

    @Override
    public BlockRenderType getRenderShape(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    public TileEntity newBlockEntity(IBlockReader level) {
        return new CreakingHeartBlockEntity();
    }

    // --- logs ---------------------------------------------------------------------------------------------------

    public static boolean isRooted(BlockState state, IWorldReader level, BlockPos pos) {
        Direction.Axis axis = state.getValue(AXIS);
        for (Direction.AxisDirection side : Direction.AxisDirection.values()) {
            BlockState log = level.getBlockState(pos.relative(Direction.fromAxisAndDirection(axis, side)));
            if (!log.is(ModTags.PALE_OAK_LOGS) || log.getValue(AXIS) != axis) {
                return false;
            }
        }
        return true;
    }

    private static BlockState wakeIfRooted(BlockState state, World level, BlockPos pos) {
        if (state.getValue(STATE) != CreakingHeartState.UPROOTED || !isRooted(state, level, pos)) {
            return state;
        }
        return state.setValue(STATE, NightTime.isNight(level) ? CreakingHeartState.AWAKE : CreakingHeartState.DORMANT);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockItemUseContext context) {
        return wakeIfRooted(this.defaultBlockState().setValue(AXIS, context.getClickedFace().getAxis()), context.getLevel(), context.getClickedPos());
    }

    @Override
    public void setPlacedBy(World level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (state.getValue(STATE) != CreakingHeartState.UPROOTED && placer instanceof PlayerEntity player) {
            Progress.grant(player, "adventure/heart_transplanter");
        }
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, IWorld level, BlockPos pos, BlockPos neighborPos) {
        Later.scheduleTick(level, pos, this, 1);
        return super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }

    @Override
    public void tick(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        BlockState next = wakeIfRooted(state, level, pos);
        if (next != state) {
            level.setBlock(pos, next, 3);
        }
    }

    @Override
    public void animateTick(BlockState state, World level, BlockPos pos, Random random) {
        if (NightTime.isNight(level) && state.getValue(STATE) != CreakingHeartState.UPROOTED && random.nextInt(16) == 0 && isHidden(level, pos)) {
            level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), ModSounds.CREAKING_HEART_IDLE.get(), SoundCategory.BLOCKS, 1.0F, 1.0F, false);
        }
    }

    private static boolean isHidden(World level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            if (!level.getBlockState(pos.relative(direction)).is(ModTags.PALE_OAK_LOGS)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        Direction.Axis axis = state.getValue(AXIS);
        boolean quarter = rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90;
        return !quarter || axis == Direction.Axis.Y ? state : state.setValue(AXIS, axis == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X);
    }

    // --- end of the heart ---------------------------------------------------------------------------------------

    @Override
    public void onRemove(BlockState state, World level, BlockPos pos, BlockState next, boolean moving) {
        if (!state.is(next.getBlock())) {
            if (level.getBlockEntity(pos) instanceof CreakingHeartBlockEntity heart) {
                heart.removeProtector(null);
            }
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, next, moving);
    }

    @Override
    public void onBlockExploded(BlockState state, World level, BlockPos pos, Explosion explosion) {
        if (level.getBlockEntity(pos) instanceof CreakingHeartBlockEntity heart) {
            heart.removeProtector(explosion.getDamageSource());
            if (explosion.getSourceMob() instanceof PlayerEntity player) {
                this.giveExperience(player, state, level, pos);
            }
        }
        super.onBlockExploded(state, level, pos, explosion);
    }

    @Override
    public void playerWillDestroy(World level, BlockPos pos, BlockState state, PlayerEntity player) {
        if (level.getBlockEntity(pos) instanceof CreakingHeartBlockEntity heart) {
            heart.removeProtector(DamageSource.playerAttack(player));
            this.giveExperience(player, state, level, pos);
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    private void giveExperience(PlayerEntity player, BlockState state, World level, BlockPos pos) {
        if (!player.abilities.instabuild && !player.isSpectator() && state.getValue(NATURAL) && level instanceof ServerWorld server) {
            this.popExperience(server, pos, MathHelper.nextInt(level.random, 20, 24));
        }
    }

    // --- redstone -----------------------------------------------------------------------------------------------

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, World level, BlockPos pos) {
        return state.getValue(STATE) != CreakingHeartState.UPROOTED && level.getBlockEntity(pos) instanceof CreakingHeartBlockEntity heart ? heart.getSignal() : 0;
    }
}
