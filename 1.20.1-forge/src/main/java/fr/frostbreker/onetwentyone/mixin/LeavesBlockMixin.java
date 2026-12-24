package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.spring.client.SpringClient;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Leaves fall from the trees. */
@Mixin(LeavesBlock.class)
public abstract class LeavesBlockMixin {
    @Inject(method = "animateTick", at = @At("TAIL"))
    private void onetwentyone$fall(BlockState state, Level level, BlockPos pos, RandomSource random, CallbackInfo info) {
        SpringClient.dropLeaf(state, level, pos, random);
    }
}
