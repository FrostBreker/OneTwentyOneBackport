package fr.frostbreker.onetwentyone.mixin;

import net.minecraft.block.AbstractButtonBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import javax.annotation.Nullable;

@Mixin(AbstractButtonBlock.class)
public interface ButtonBlockAccessor {
    @Invoker("playSound")
    void onetwentyone$playSound(@Nullable PlayerEntity player, IWorld level, BlockPos pos, boolean on);
}
