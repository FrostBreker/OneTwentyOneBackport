package fr.frostbreker.onetwentyone.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import javax.annotation.Nullable;

@Mixin(TrapDoorBlock.class)
public interface TrapDoorBlockAccessor {
    @Accessor("type")
    BlockSetType onetwentyone$type();

    @Invoker("playSound")
    void onetwentyone$playSound(@Nullable Player player, Level level, BlockPos pos, boolean open);
}
