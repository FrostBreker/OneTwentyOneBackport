package fr.frostbreker.onetwentyone.mixin;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.FenceGateBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(FenceGateBlock.class)
public interface FenceGateBlockAccessor {
    @Accessor(value = "openSound", remap = false)
    SoundEvent onetwentyone$openSound();

    @Accessor(value = "closeSound", remap = false)
    SoundEvent onetwentyone$closeSound();
}
