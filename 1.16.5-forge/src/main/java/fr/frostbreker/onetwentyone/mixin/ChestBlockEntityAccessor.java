package fr.frostbreker.onetwentyone.mixin;

import net.minecraft.tileentity.ChestTileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ChestTileEntity.class)
public interface ChestBlockEntityAccessor {
    @Accessor("openCount")
    int onetwentyone$getOpenCount();

    @Accessor("openCount")
    void onetwentyone$setOpenCount(int count);
}
