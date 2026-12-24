package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.copper.ShelfBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** A shelf is read only through its back. */
@Mixin(ComparatorBlock.class)
public abstract class ComparatorBlockMixin {
    @Redirect(method = "getInputSignal", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getAnalogOutputSignal(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)I"))
    private int onetwentyone$shelfSignal(BlockState read, Level level, BlockPos readPos, Level sameLevel, BlockPos pos, BlockState comparator) {
        Direction towardsRead = comparator.getValue(ComparatorBlock.FACING);
        return read.getBlock() instanceof ShelfBlock && read.getValue(ShelfBlock.FACING) != towardsRead ? 0 : read.getAnalogOutputSignal(level, readPos);
    }
}
