package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.block.CopperWeatheringHelper;
import fr.frostbreker.onetwentyone.compat.WeatheringCopper.WeatherState;
import fr.frostbreker.onetwentyone.compat.WeatheringCopper;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.state.IBlockState;

import java.util.Optional;

/** Unwaxed copper that follows the oxidation chain of the mod. */
public interface AgingCopper extends WeatheringCopper {
    @Override
    default Optional<IBlockState> getNext(IBlockState state) {
        return CopperWeatheringHelper.getNextOxidation(state.getBlock()).map(next -> Later.withPropertiesOf(next, state));
    }

    /** Whether there is an older age. */
    default boolean canAge() {
        return this.getAge() != WeatherState.OXIDIZED;
    }
}
