package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.mounts.spear.SpearItem;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.monster.AbstractSkeletonEntity;
import net.minecraft.entity.monster.DrownedEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The skeletons and the drowned do not pick spears up. */
@Mixin(MobEntity.class)
public abstract class SpearRefusalMixin {
    @Inject(method = "canReplaceCurrentItem", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$leaveSpear(ItemStack found, ItemStack held, CallbackInfoReturnable<Boolean> info) {
        if (found.getItem() instanceof SpearItem && ((Object) this instanceof AbstractSkeletonEntity || (Object) this instanceof DrownedEntity)) {
            info.setReturnValue(false);
        }
    }
}
