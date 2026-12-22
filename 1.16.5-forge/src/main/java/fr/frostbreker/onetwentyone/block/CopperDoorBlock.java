package fr.frostbreker.onetwentyone.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.state.properties.DoubleBlockHalf;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import java.util.Optional;
import java.util.Random;

public class CopperDoorBlock extends DoorBlock {
    private final boolean canOxidize;

    public CopperDoorBlock(Properties properties, boolean canOxidize) {
        super(properties);
        this.canOxidize = canOxidize;
    }

    /** Copper is metal, but it opens by hand. */
    @Override
    public ActionResultType use(BlockState state, World level, BlockPos pos, PlayerEntity player, Hand hand, BlockRayTraceResult hit) {
        BlockState toggled = state.cycle(OPEN);
        level.setBlock(pos, toggled, 10);
        level.levelEvent(player, toggled.getValue(OPEN) ? 1005 : 1011, pos, 0);
        return ActionResultType.sidedSuccess(level.isClientSide);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return canOxidize && state.getValue(HALF) == DoubleBlockHalf.LOWER
                && CopperWeatheringHelper.getNextOxidation(state.getBlock()).isPresent();
    }

    @Override
    public void randomTick(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        if (canOxidize && state.getValue(HALF) == DoubleBlockHalf.LOWER && random.nextFloat() < 0.05688889F) {
            Optional<Block> next = CopperWeatheringHelper.getNextOxidation(state.getBlock());
            if (next.isPresent()) {
                BlockState upperOld = level.getBlockState(pos.above());
                level.setBlock(pos, CopperWeatheringHelper.copyProperties(state, next.get()), 18);
                level.setBlock(pos.above(), CopperWeatheringHelper.copyProperties(upperOld, next.get()), 18);
            }
        }
    }
}
