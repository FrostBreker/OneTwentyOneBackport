package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.water.WaterLife;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Dolphin.class)
public abstract class DolphinMixin {
    /** A fish makes a young dolphin grow, it does not lead to treasures yet. */
    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$feedYoung(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> callback) {
        Dolphin dolphin = (Dolphin) (Object) this;
        ItemStack food = player.getItemInHand(hand);
        if (!dolphin.isBaby() || !food.is(ItemTags.FISHES)) {
            return;
        }
        if (dolphin.level() instanceof ServerLevel level) {
            WaterLife.Young young = (WaterLife.Young) dolphin;
            dolphin.playSound(SoundEvents.DOLPHIN_EAT, 1.0F, 1.0F);
            young.onetwentyone$grow(AgeableMob.getSpeedUpSecondsWhenFeeding(-young.onetwentyone$getAge()) * 20);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, dolphin.getX(), dolphin.getY(0.5D), dolphin.getZ(), 10, 0.3D, 0.3D, 0.3D, 0.0D);
        }
        if (!player.getAbilities().instabuild) {
            food.shrink(1);
        }
        callback.setReturnValue(InteractionResult.sidedSuccess(dolphin.level().isClientSide));
    }
}
