package fr.frostbreker.onetwentyone.mixin;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Dynamic;
import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import fr.frostbreker.onetwentyone.mounts.spear.SpearBehavior;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.memory.MemoryModuleType;
import net.minecraft.entity.ai.brain.schedule.Activity;
import net.minecraft.entity.monster.piglin.PiglinEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** One golden sword in ten is a golden spear. */
@Mixin(PiglinEntity.class)
public abstract class SpearPiglinMixin {
    @Inject(method = "createSpawnWeapon", at = @At("RETURN"), cancellable = true)
    private void onetwentyone$takeSpear(CallbackInfoReturnable<ItemStack> info) {
        if (Later.is(info.getReturnValue(), Items.GOLDEN_SWORD) && BackportCapabilities.isFeatureEnabled(MountsOfMayhem.FEATURE) && ((PiglinEntity) (Object) this).getRandom().nextInt(10) == 0) {
            info.setReturnValue(new ItemStack(MountsOfMayhem.GOLDEN_SPEAR.get()));
        }
    }

    @SuppressWarnings("unchecked")
    @Inject(method = "makeBrain", at = @At("RETURN"))
    private void onetwentyone$learnSpear(Dynamic<?> data, CallbackInfoReturnable<Brain<?>> info) {
        ((Brain<PiglinEntity>) info.getReturnValue()).addActivityAndRemoveMemoryWhenStopped(Activity.FIGHT, 14, ImmutableList.of(new SpearBehavior()), MemoryModuleType.ATTACK_TARGET);
    }
}
