package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.block.CopperWeatheringHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

/** Unwaxed copper that follows the oxidation chain of the mod. */
public interface AgingCopper extends WeatheringCopper {
    @Override
    default Optional<BlockState> getNext(BlockState state) {
        return CopperWeatheringHelper.getNextOxidation(state.getBlock()).map(next -> next.withPropertiesOf(state));
    }

    /** Ages a younger block of the same family, which cannot do it by itself. */
    default void ageAs(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        this.onRandomTick(state, level, pos, random);
    }

    /** Read while the registries are frozen, so it cannot ask for the next block yet. */
    default boolean canAge() {
        return this.getAge() != WeatherState.OXIDIZED;
    }
}
