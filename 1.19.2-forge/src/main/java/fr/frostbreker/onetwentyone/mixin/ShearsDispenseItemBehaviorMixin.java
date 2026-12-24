package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.leash.Leashes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.ShearsDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Shears in a dispenser cut leashes before they cut wool. */
@Mixin(ShearsDispenseItemBehavior.class)
public abstract class ShearsDispenseItemBehaviorMixin {
    @Inject(method = "tryShearLivingEntity", at = @At("HEAD"), cancellable = true)
    private static void onetwentyone$cutLeashes(ServerLevel level, BlockPos pos, CallbackInfoReturnable<Boolean> info) {
        for (Entity entity : level.getEntitiesOfClass(Entity.class, new AABB(pos), EntitySelector.NO_SPECTATORS)) {
            if (Leashes.cutAll(entity, null)) {
                info.setReturnValue(true);
                return;
            }
        }
    }
}
