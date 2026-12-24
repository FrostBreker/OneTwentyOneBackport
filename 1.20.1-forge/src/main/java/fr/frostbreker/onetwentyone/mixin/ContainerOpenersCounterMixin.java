package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.copper.CopperGolem;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A golem holds a chest open too. */
@Mixin(ContainerOpenersCounter.class)
public abstract class ContainerOpenersCounterMixin {
    @Inject(method = "getOpenCount", at = @At("RETURN"), cancellable = true)
    private void onetwentyone$countGolems(Level level, BlockPos pos, CallbackInfoReturnable<Integer> info) {
        int golems = level.getEntitiesOfClass(CopperGolem.class, new AABB(pos).inflate(5.0D), golem -> golem.hasChestOpen(pos)).size();
        if (golems > 0) {
            info.setReturnValue(info.getReturnValue() + golems);
        }
    }
}
