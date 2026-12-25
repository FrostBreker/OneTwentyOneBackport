package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.block.CopperWeatheringHelper;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.compat.WeatheringCopper.WeatherState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Optional;
import java.util.Random;

/** An unwaxed copper chest. Nobody has it open while it ages, and one half decides for a large one. */
public class AgingCopperChestBlock extends CopperChestBlock implements AgingCopper {
    public AgingCopperChestBlock(WeatherState age, Props properties) {
        super(age, properties);
        this.setTickRandomly(this.canAge());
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
    public void randomTick(World level, BlockPos pos, IBlockState state, Random random) {
        if (!level.isRemote && level.getTileEntity(pos) instanceof TileEntityChest chest && CopperChestBlockEntity.isFirstHalf(chest) && !CopperChestBlockEntity.isInUse(chest)) {
            this.onRandomTick(state, level, pos, random);
        }
    }

    @Override
    public Optional<IBlockState> getNext(IBlockState state) {
        return Optional.empty();
    }

    @Override
    public void age(IBlockState state, World level, BlockPos pos, Random random) {
        if (this.isTimeToAge(level, pos, random)) {
            CopperWeatheringHelper.getNextOxidation(this).ifPresent(next -> replace(level, pos, next));
        }
    }
}
