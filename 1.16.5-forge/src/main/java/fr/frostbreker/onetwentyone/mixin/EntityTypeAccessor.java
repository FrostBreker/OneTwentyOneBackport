package fr.frostbreker.onetwentyone.mixin;

import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityType.class)
public interface EntityTypeAccessor {
    @Mutable
    @Accessor("category")
    void setCategory(EntityClassification category);
}
