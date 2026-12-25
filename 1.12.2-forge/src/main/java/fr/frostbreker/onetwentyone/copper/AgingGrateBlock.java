package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.block.CopperGrateBlock;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.compat.WeatheringCopper.WeatherState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;

import java.util.Random;

/** Unwaxed copper: it turns older with time. */
public class AgingGrateBlock extends CopperGrateBlock implements AgingCopper {
    private final WeatherState age;

    public AgingGrateBlock(WeatherState age, Props properties) {
        super(properties);
        this.age = age;
    }

    @Override
    public WeatherState getAge() {
        return this.age;
    }

    @Override
    public boolean isRandomlyTicking(IBlockState state) {
        return this.canAge();
    }

    @Override
    public void randomTick(IBlockState state, WorldServer level, BlockPos pos, Random random) {
        this.onRandomTick(state, level, pos, random);
    }
}
