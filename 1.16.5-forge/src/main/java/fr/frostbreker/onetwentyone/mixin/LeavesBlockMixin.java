package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.spring.client.SpringClient;
import net.minecraft.block.BlockState;
import net.minecraft.block.LeavesBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

/** Leaves fall from the trees. */
@Mixin(LeavesBlock.class)
public abstract class LeavesBlockMixin {
    @Inject(method = "animateTick", at = @At("TAIL"))
    private void onetwentyone$fall(BlockState state, World level, BlockPos pos, Random random, CallbackInfo info) {
        SpringClient.dropLeaf(state, level, pos, random);
    }
}
