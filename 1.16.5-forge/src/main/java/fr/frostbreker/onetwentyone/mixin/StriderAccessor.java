package fr.frostbreker.onetwentyone.mixin;

import net.minecraft.entity.BoostHelper;
import net.minecraft.entity.passive.StriderEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(StriderEntity.class)
public interface StriderAccessor {
    @Accessor
    BoostHelper getSteering();
}
