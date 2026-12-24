package fr.frostbreker.onetwentyone.mixin;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Dynamic;
import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import fr.frostbreker.onetwentyone.mounts.spear.SpearBehavior;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** One golden sword in ten is a golden spear. */
@Mixin(Piglin.class)
public abstract class SpearPiglinMixin {
    @Inject(method = "createSpawnWeapon", at = @At("RETURN"), cancellable = true)
    private void onetwentyone$takeSpear(CallbackInfoReturnable<ItemStack> info) {
        if (info.getReturnValue().is(Items.GOLDEN_SWORD) && BackportCapabilities.isFeatureEnabled(MountsOfMayhem.FEATURE) && ((Piglin) (Object) this).getRandom().nextInt(10) == 0) {
            info.setReturnValue(new ItemStack(MountsOfMayhem.GOLDEN_SPEAR.get()));
        }
    }

    @SuppressWarnings("unchecked")
    @Inject(method = "makeBrain", at = @At("RETURN"))
    private void onetwentyone$learnSpear(Dynamic<?> data, CallbackInfoReturnable<Brain<?>> info) {
        ((Brain<Piglin>) info.getReturnValue()).addActivityAndRemoveMemoryWhenStopped(Activity.FIGHT, 14, ImmutableList.of(new SpearBehavior()), MemoryModuleType.ATTACK_TARGET);
    }
}
