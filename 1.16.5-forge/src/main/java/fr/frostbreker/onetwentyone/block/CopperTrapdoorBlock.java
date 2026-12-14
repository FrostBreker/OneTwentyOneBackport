package fr.frostbreker.onetwentyone.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.TrapDoorBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;

import java.util.Optional;
import java.util.Random;

public class CopperTrapdoorBlock extends TrapDoorBlock {
    private final boolean canOxidize;

    public CopperTrapdoorBlock(Properties properties, boolean canOxidize) {
        super(properties);
        this.canOxidize = canOxidize;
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
}
