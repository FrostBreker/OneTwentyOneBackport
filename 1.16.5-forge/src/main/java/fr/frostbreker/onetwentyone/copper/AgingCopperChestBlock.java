package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.compat.WeatheringCopper.WeatherState;
import net.minecraft.block.BlockState;
import net.minecraft.state.properties.ChestType;
import net.minecraft.tileentity.ChestTileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;

import java.util.Random;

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
    public void randomTick(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        if (state.getValue(TYPE) != ChestType.RIGHT && ChestTileEntity.getOpenCount(level, pos) == 0) {
            this.onRandomTick(state, level, pos, random);
        }
    }
}
