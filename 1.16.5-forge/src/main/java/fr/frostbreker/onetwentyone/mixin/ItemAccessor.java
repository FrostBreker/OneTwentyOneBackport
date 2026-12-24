package fr.frostbreker.onetwentyone.mixin;

import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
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
    void setCategory(ItemGroup tab);
}
