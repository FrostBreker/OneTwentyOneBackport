package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.copper.CopperChestBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Copper chests have their own sounds, which change with their age. */
@Mixin(ChestBlockEntity.class)
public abstract class ChestBlockEntityMixin {
    @ModifyVariable(method = "playSound", at = @At("HEAD"), argsOnly = true)
    private static SoundEvent onetwentyone$copperSound(SoundEvent sound, Level level, BlockPos pos, BlockState state) {
        return state.getBlock() instanceof CopperChestBlock chest ? chest.getSound(sound) : sound;
    }
}
