package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.copper.ShelfBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.ComparatorBlock;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** A shelf is read only through its back. */
@Mixin(ComparatorBlock.class)
public abstract class ComparatorBlockMixin {
    @Redirect(method = "getInputSignal", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockState;getAnalogOutputSignal(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)I"))
    private int onetwentyone$shelfSignal(BlockState read, World level, BlockPos readPos, World sameLevel, BlockPos pos, BlockState comparator) {
        Direction towardsRead = comparator.getValue(ComparatorBlock.FACING);
        return read.getBlock() instanceof ShelfBlock && read.getValue(ShelfBlock.FACING) != towardsRead ? 0 : read.getAnalogOutputSignal(level, readPos);
    }
}
