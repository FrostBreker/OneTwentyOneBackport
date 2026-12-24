package fr.frostbreker.onetwentyone.copper;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;

/** An unwaxed copper lantern. */
public class AgingLanternBlock extends LanternBlock implements AgingCopper {
    private final WeatherState age;

    public AgingLanternBlock(WeatherState age, Properties properties) {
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
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        this.onRandomTick(state, level, pos, random);
    }
}
