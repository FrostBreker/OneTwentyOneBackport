package fr.frostbreker.onetwentyone.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;

import java.util.Optional;
import java.util.Random;

public class WeatheringCopperBlock extends Block {
    public WeatheringCopperBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return CopperWeatheringHelper.getNextOxidation(state.getBlock()).isPresent();
    }

    @Override
    public void randomTick(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        if (random.nextFloat() < 0.05688889F) {
            Optional<Block> next = CopperWeatheringHelper.getNextOxidation(state.getBlock());
            next.ifPresent(b -> level.setBlock(pos, CopperWeatheringHelper.copyProperties(state, b), 3));
        }
    }
}
