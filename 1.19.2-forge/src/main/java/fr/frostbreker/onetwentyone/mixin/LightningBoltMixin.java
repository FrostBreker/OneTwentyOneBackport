package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.block.CopperWeatheringHelper;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Optional;

/** Lightning powers the lightning rods of every age, and cleans the copper of the mod like the copper of the game. */
@Mixin(LightningBolt.class)
public abstract class LightningBoltMixin {
    @Redirect(method = "powerLightningRod", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
    private boolean onetwentyone$powerAnyRod(BlockState state, Block block) {
        return onetwentyone$isAnyRod(state, block);
    }

    @Redirect(method = "clearCopperOnLightningStrike", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
    private static boolean onetwentyone$cleanUnderAnyRod(BlockState state, Block block) {
        return onetwentyone$isAnyRod(state, block);
    }

    @Unique
    private static boolean onetwentyone$isAnyRod(BlockState state, Block block) {
        return state.is(block) || block == Blocks.LIGHTNING_ROD && state.getBlock() instanceof LightningRodBlock;
    }

    @Redirect(method = "clearCopperOnLightningStrike",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/WeatheringCopper;getFirst(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private static BlockState onetwentyone$cleanStruckBlock(BlockState state) {
        BlockState first = WeatheringCopper.getFirst(state);
        for (Optional<Block> before = CopperWeatheringHelper.getPreviousOxidation(first.getBlock()); before.isPresent(); before = CopperWeatheringHelper.getPreviousOxidation(first.getBlock())) {
            first = before.get().withPropertiesOf(first);
        }
        return first;
    }

    @Redirect(method = "randomStepCleaningCopper",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/WeatheringCopper;getPrevious(Lnet/minecraft/world/level/block/state/BlockState;)Ljava/util/Optional;"))
    private static Optional<BlockState> onetwentyone$cleanAround(BlockState state) {
        return WeatheringCopper.getPrevious(state).or(() -> CopperWeatheringHelper.getPreviousOxidation(state.getBlock()).map(before -> before.withPropertiesOf(state)));
    }
}
