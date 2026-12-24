package fr.frostbreker.onetwentyone.mixin;

import net.minecraft.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.entity.monster.AbstractSkeletonEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractSkeletonEntity.class)
public interface AbstractSkeletonAccessor {
    @Accessor("bowGoal")
    RangedBowAttackGoal<AbstractSkeletonEntity> getBowGoal();
}
