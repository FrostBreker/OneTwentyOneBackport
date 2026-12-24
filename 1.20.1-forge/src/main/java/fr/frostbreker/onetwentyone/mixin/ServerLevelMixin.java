package fr.frostbreker.onetwentyone.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** No skeleton trap appears on a lightning rod, whatever its age. */
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @Redirect(method = "tickChunk", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
    private boolean onetwentyone$isAnyRod(BlockState state, Block block) {
        return state.is(block) || block == Blocks.LIGHTNING_ROD && state.getBlock() instanceof LightningRodBlock;
    }
}
