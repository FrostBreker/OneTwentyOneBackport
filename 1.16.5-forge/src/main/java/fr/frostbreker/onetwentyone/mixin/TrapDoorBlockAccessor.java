package fr.frostbreker.onetwentyone.mixin;

import net.minecraft.block.TrapDoorBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import javax.annotation.Nullable;

@Mixin(TrapDoorBlock.class)
public interface TrapDoorBlockAccessor {
    @Invoker("playSound")
    void onetwentyone$playSound(@Nullable PlayerEntity player, World level, BlockPos pos, boolean open);
}
