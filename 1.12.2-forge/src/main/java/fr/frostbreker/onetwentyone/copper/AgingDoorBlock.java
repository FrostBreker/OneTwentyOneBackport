package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.block.CopperDoorBlock;
import fr.frostbreker.onetwentyone.block.CopperWeatheringHelper;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.compat.WeatheringCopper.WeatherState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

/** An unwaxed copper door. Both halves turn older at once. */
public class AgingDoorBlock extends CopperDoorBlock implements AgingCopper {
    private final WeatherState age;

    public AgingDoorBlock(WeatherState age, Props properties) {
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
        if (!level.isRemote && state.getValue(HALF) == EnumDoorHalf.LOWER) {
            this.onRandomTick(state, level, pos, random);
        }
    }

    @Override
    public void age(IBlockState state, World level, BlockPos pos, Random random) {
        if (this.isTimeToAge(level, pos, random)) {
            CopperWeatheringHelper.getNextOxidation(this).ifPresent(next -> replace(level, pos, next));
        }
    }
}
