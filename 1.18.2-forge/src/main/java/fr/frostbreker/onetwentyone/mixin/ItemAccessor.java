package fr.frostbreker.onetwentyone.mixin;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Item.class)
public interface ItemAccessor {
    @Mutable
    @Accessor("maxStackSize")
    void setMaxStackSize(int size);

    @Mutable
    @Accessor("category")
    void setCategory(CreativeModeTab tab);
}
