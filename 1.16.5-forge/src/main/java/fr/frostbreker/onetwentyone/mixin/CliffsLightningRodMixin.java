package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.block.CopperWeatheringHelper;
import fr.frostbreker.onetwentyone.compat.Cliffs;
import fr.frostbreker.onetwentyone.compat.WeatheringCopper.WeatherState;
import fr.frostbreker.onetwentyone.copper.AgingCopper;
import fr.frostbreker.onetwentyone.copper.CopperAge;
import net.minecraft.block.BlockState;
import net.minecraft.block.DirectionalBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import java.util.Random;

/** The lightning rod of Caves and Cliffs Backport ages, as every rod does since 1.21.9. */
@Pseudo
@Mixin(targets = "fr.frostbreker.cavesandcliffs.block.LightningRodBlock", remap = false)
public abstract class CliffsLightningRodMixin extends DirectionalBlock {
    protected CliffsLightningRodMixin(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    public void randomTick(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        if (state.is(Cliffs.block("lightning_rod")) && CopperWeatheringHelper.getNextOxidation(state.getBlock()).isPresent()) {
            ((AgingCopper) CopperAge.RODS.aging(WeatherState.EXPOSED)).ageAs(state, level, pos, random);
        }
    }
}
