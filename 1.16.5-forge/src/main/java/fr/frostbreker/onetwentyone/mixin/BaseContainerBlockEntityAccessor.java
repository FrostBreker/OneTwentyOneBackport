package fr.frostbreker.onetwentyone.mixin;

import net.minecraft.tileentity.LockableTileEntity;
import net.minecraft.world.LockCode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LockableTileEntity.class)
public interface BaseContainerBlockEntityAccessor {
    @Accessor
    LockCode getLockKey();
}
