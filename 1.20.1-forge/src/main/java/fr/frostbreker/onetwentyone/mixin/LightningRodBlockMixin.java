package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.block.CopperWeatheringHelper;
import fr.frostbreker.onetwentyone.copper.AgingCopper;
import fr.frostbreker.onetwentyone.copper.CopperAge;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.RodBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

/** The lightning rod of the game oxidizes like any copper. */
@Mixin(LightningRodBlock.class)
public abstract class LightningRodBlockMixin extends RodBlock {
    protected LightningRodBlockMixin(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return (Block) this == Blocks.LIGHTNING_ROD;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.is(Blocks.LIGHTNING_ROD) && CopperWeatheringHelper.getNextOxidation(Blocks.LIGHTNING_ROD).isPresent()) {
            ((AgingCopper) CopperAge.RODS.aging(net.minecraft.world.level.block.WeatheringCopper.WeatherState.EXPOSED)).ageAs(state, level, pos, random);
        }
    }
}
