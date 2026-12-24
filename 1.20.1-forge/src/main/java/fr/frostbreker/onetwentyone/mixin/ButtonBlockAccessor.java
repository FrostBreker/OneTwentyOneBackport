package fr.frostbreker.onetwentyone.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.ButtonBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import javax.annotation.Nullable;

@Mixin(ButtonBlock.class)
public interface ButtonBlockAccessor {
    @Invoker("playSound")
    void onetwentyone$playSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean on);
}
