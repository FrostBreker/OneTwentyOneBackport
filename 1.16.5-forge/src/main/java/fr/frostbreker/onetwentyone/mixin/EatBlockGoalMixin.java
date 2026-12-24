package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.spring.SpringToLife;
import net.minecraft.block.BlockState;
import net.minecraft.entity.ai.goal.EatGrassGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.Predicate;

/** Sheep also eat ferns and dry grass. */
@Mixin(EatGrassGoal.class)
public abstract class EatBlockGoalMixin {
    @Redirect(method = {"canUse", "tick"}, at = @At(value = "INVOKE", target = "Ljava/util/function/Predicate;test(Ljava/lang/Object;)Z", remap = false))
    private boolean onetwentyone$eatMore(Predicate<BlockState> grass, Object state) {
        return grass.test((BlockState) state) || ((BlockState) state).is(SpringToLife.EDIBLE_FOR_SHEEP);
    }
}
