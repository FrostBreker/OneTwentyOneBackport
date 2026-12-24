package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.leash.Leashes;
import net.minecraft.dispenser.BeehiveDispenseBehavior;
import net.minecraft.entity.Entity;
import net.minecraft.util.EntityPredicates;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Shears in a dispenser cut leashes before they cut wool. */
@Mixin(BeehiveDispenseBehavior.class)
public abstract class ShearsDispenseItemBehaviorMixin {
    @Inject(method = "tryShearLivingEntity", at = @At("HEAD"), cancellable = true)
    private static void onetwentyone$cutLeashes(ServerWorld level, BlockPos pos, CallbackInfoReturnable<Boolean> info) {
        for (Entity entity : level.getEntitiesOfClass(Entity.class, new AxisAlignedBB(pos), EntityPredicates.NO_SPECTATORS)) {
            if (Leashes.cutAll(entity, null)) {
                info.setReturnValue(true);
                return;
            }
        }
    }
}
