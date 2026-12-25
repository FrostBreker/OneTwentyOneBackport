package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.common.block.ModPane;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.compat.WeatheringCopper.WeatherState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

/** Unwaxed copper bars. */
public class AgingBarsBlock extends ModPane implements AgingCopper {
    private final WeatherState age;

    public AgingBarsBlock(WeatherState age, Props properties) {
        super(properties);
        this.age = age;
        this.setTickRandomly(this.canAge());
    }

    @Override
    public WeatherState getAge() {
        return this.age;
    }

    @Override
    public void randomTick(World level, BlockPos pos, IBlockState state, Random random) {
        if (!level.isRemote) {
            this.onRandomTick(state, level, pos, random);
        }
    }
}
