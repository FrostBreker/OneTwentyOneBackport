package fr.frostbreker.onetwentyone.block;

import fr.frostbreker.onetwentyone.compat.WeatheringCopper.WeatherState;
import fr.frostbreker.onetwentyone.compat.WeatheringCopper;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;

import java.util.Optional;
import java.util.Random;

public class WeatheringCopperGrateBlock extends CopperGrateBlock implements WeatheringCopper {
    private final WeatherState weatherState;

    public WeatheringCopperGrateBlock(WeatherState weatherState, Properties properties) {
        super(properties);
        this.weatherState = weatherState;
    }

    @Override
    public void randomTick(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        this.onRandomTick(state, level, pos, random);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return CopperWeatheringHelper.getNextOxidation(state.getBlock()).isPresent();
    }

    @Override
    public WeatherState getAge() {
        return this.weatherState;
    }

    @Override
    public Optional<BlockState> getNext(BlockState state) {
        return CopperWeatheringHelper.getNextOxidation(state.getBlock())
                .map(next -> Later.withPropertiesOf(next, state));
    }
}
