package fr.frostbreker.onetwentyone.block;

import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import java.util.Optional;
import java.util.Random;

public class CopperBulbBlock extends Block {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private final boolean canOxidize;

    public CopperBulbBlock(Properties properties, boolean canOxidize) {
        super(properties);
        this.canOxidize = canOxidize;
        this.registerDefaultState(this.defaultBlockState().setValue(LIT, false).setValue(POWERED, false));
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return canOxidize && CopperWeatheringHelper.getNextOxidation(state.getBlock()).isPresent();
    }

    @Override
    public void randomTick(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        if (canOxidize && random.nextFloat() < 0.05688889F) {
            Optional<Block> next = CopperWeatheringHelper.getNextOxidation(state.getBlock());
            next.ifPresent(b -> level.setBlock(pos, CopperWeatheringHelper.copyProperties(state, b), 3));
        }
    }

    @Override
    public void onPlace(BlockState state, World level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (oldState.getBlock() != state.getBlock() && level instanceof ServerWorld) {
            this.checkAndFlip(state, (ServerWorld) level, pos);
        }
    }

    @Override
    public void neighborChanged(BlockState state, World level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        if (level instanceof ServerWorld) {
            this.checkAndFlip(state, (ServerWorld) level, pos);
        }
    }

    public void checkAndFlip(BlockState state, ServerWorld level, BlockPos pos) {
        boolean hasSignal = level.hasNeighborSignal(pos);
        if (hasSignal != state.getValue(POWERED)) {
            BlockState updated = state;
            if (!state.getValue(POWERED)) {
                updated = state.cycle(LIT);
                level.playSound(null, pos, ModSounds.COPPER_BULB_TOGGLE.get(),
                        SoundCategory.BLOCKS, 1.0F, updated.getValue(LIT) ? 1.1F : 0.85F);
            }
            level.setBlock(pos, updated.setValue(POWERED, hasSignal), 3);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(LIT, POWERED);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, World level, BlockPos pos) {
        return state.getValue(LIT) ? 15 : 0;
    }
}
