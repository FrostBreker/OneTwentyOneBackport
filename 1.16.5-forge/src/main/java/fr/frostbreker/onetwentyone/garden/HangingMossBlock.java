package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.init.ModTags;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.IGrowable;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.Direction;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import java.util.Random;

/** Moss that hangs under the pale oaks. Bone meal makes the string longer. */
public class HangingMossBlock extends Block implements IGrowable {
    public static final BooleanProperty TIP = BooleanProperty.create("tip");
    private static final VoxelShape STRING = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 16.0D, 15.0D);
    private static final VoxelShape END = Block.box(1.0D, 2.0D, 1.0D, 15.0D, 16.0D, 15.0D);

    public HangingMossBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(TIP, true));
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(TIP);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader level, BlockPos pos, ISelectionContext context) {
        return state.getValue(TIP) ? END : STRING;
    }

    @Override
    public void animateTick(BlockState state, World level, BlockPos pos, Random random) {
        if (random.nextInt(500) == 0) {
            BlockState above = level.getBlockState(pos.above());
            if (above.is(ModTags.PALE_OAK_LOGS) || above.is(PaleGarden.PALE_OAK_LEAVES.get())) {
                level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), ModSounds.PALE_HANGING_MOSS_IDLE.get(), SoundCategory.AMBIENT, 1.0F, 1.0F, false);
            }
        }
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, IBlockReader level, BlockPos pos) {
        return true;
    }

    @Override
    public boolean canSurvive(BlockState state, IWorldReader level, BlockPos pos) {
        BlockState above = level.getBlockState(pos.above());
        return above.is(this) || Later.canAttachTo(level, Direction.UP, pos.above(), above);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, IWorld level, BlockPos pos, BlockPos neighborPos) {
        if (!this.canSurvive(state, level, pos)) {
            Later.scheduleTick(level, pos, this, 1);
        }
        return state.setValue(TIP, !level.getBlockState(pos.below()).is(this));
    }

    @Override
    public void tick(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        if (!this.canSurvive(state, level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    private BlockPos belowTip(IBlockReader level, BlockPos pos) {
        BlockPos below = pos.below();
        while (level.getBlockState(below).is(this)) {
            below = below.below();
        }
        return below;
    }

    @Override
    public boolean isValidBonemealTarget(IBlockReader level, BlockPos pos, BlockState state, boolean clientSide) {
        return level.getBlockState(this.belowTip(level, pos)).isAir();
    }

    @Override
    public boolean isBonemealSuccess(World level, Random random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerWorld level, Random random, BlockPos pos, BlockState state) {
        BlockPos below = this.belowTip(level, pos);
        if (level.getBlockState(below).isAir()) {
            level.setBlockAndUpdate(below, state.setValue(TIP, true));
        }
    }
}
