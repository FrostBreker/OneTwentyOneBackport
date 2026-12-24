package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.compat.WeatheringCopper.WeatherState;
import net.minecraft.block.BlockState;
import net.minecraft.block.PaneBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;

import java.util.Random;

/** Unwaxed copper bars. */
public class AgingBarsBlock extends PaneBlock implements AgingCopper {
    private final WeatherState age;

    public AgingBarsBlock(WeatherState age, Properties properties) {
        super(properties);
        this.age = age;
    }

    @Override
    public WeatherState getAge() {
        return this.age;
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return this.canAge();
    }

    @Override
    public void randomTick(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        this.onRandomTick(state, level, pos, random);
    }
}
