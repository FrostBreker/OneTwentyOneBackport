package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.block.CopperWeatheringHelper;
import fr.frostbreker.onetwentyone.compat.WeatheringCopper.WeatherState;
import fr.frostbreker.onetwentyone.compat.WeatheringCopper;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;

import java.util.Optional;
import java.util.Random;

/** Unwaxed copper that follows the oxidation chain of the mod. */
public interface AgingCopper extends WeatheringCopper {
    @Override
    default Optional<BlockState> getNext(BlockState state) {
        return CopperWeatheringHelper.getNextOxidation(state.getBlock()).map(next -> Later.withPropertiesOf(next, state));
    }

    /** Ages a younger block of the same family, which cannot do it by itself. */
    default void ageAs(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        this.onRandomTick(state, level, pos, random);
    }

    /** Read while the registries are frozen, so it cannot ask for the next block yet. */
    default boolean canAge() {
        return this.getAge() != WeatherState.OXIDIZED;
    }
}
