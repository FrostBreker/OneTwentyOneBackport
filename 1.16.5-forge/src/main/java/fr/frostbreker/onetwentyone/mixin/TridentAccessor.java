package fr.frostbreker.onetwentyone.mixin;

import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(TridentEntity.class)
public interface TridentAccessor {
    @Accessor("tridentItem")
    ItemStack onetwentyone$getItem();
}
