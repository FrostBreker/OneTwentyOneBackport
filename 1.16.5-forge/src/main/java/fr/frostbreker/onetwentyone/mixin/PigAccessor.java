package fr.frostbreker.onetwentyone.mixin;

import net.minecraft.entity.BoostHelper;
import net.minecraft.entity.passive.PigEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PigEntity.class)
public interface PigAccessor {
    @Accessor
    BoostHelper getSteering();
}
