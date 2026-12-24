package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.util.Later;
import fr.frostbreker.onetwentyone.water.WaterLife;
import net.minecraft.entity.passive.DolphinEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundEvents;
import net.minecraft.world.server.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DolphinEntity.class)
public abstract class DolphinMixin {
    /** A fish makes a young dolphin grow, it does not lead to treasures yet. */
    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$feedYoung(PlayerEntity player, Hand hand, CallbackInfoReturnable<ActionResultType> callback) {
        DolphinEntity dolphin = (DolphinEntity) (Object) this;
        ItemStack food = player.getItemInHand(hand);
        if (!dolphin.isBaby() || !Later.is(food, ItemTags.FISHES)) {
            return;
        }
        if (dolphin.level instanceof ServerWorld level) {
            WaterLife.Young young = (WaterLife.Young) dolphin;
            dolphin.playSound(SoundEvents.DOLPHIN_EAT, 1.0F, 1.0F);
            young.onetwentyone$grow((int) (-young.onetwentyone$getAge() / 20 * 0.1F) * 20);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, dolphin.getX(), dolphin.getY(0.5D), dolphin.getZ(), 10, 0.3D, 0.3D, 0.3D, 0.0D);
        }
        if (!player.abilities.instabuild) {
            food.shrink(1);
        }
        callback.setReturnValue(ActionResultType.sidedSuccess(dolphin.level.isClientSide));
    }
}
