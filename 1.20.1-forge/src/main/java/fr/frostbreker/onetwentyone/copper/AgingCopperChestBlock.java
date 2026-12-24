package fr.frostbreker.onetwentyone.copper;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;

/** An unwaxed copper chest. Nobody has it open while it ages, and the left half decides for a large one. */
public class AgingCopperChestBlock extends CopperChestBlock implements AgingCopper {
    public AgingCopperChestBlock(WeatherState age, Properties properties) {
        super(age, properties);
    }

    @Override
    public WeatherState getAge() {
        return this.getOxidation();
    }

    @Override
    public boolean isWaxed() {
        return false;
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return this.canAge();
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(TYPE) != ChestType.RIGHT && ChestBlockEntity.getOpenCount(level, pos) == 0) {
            this.onRandomTick(state, level, pos, random);
        }
    }
}
