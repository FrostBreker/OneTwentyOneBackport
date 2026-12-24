package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.copper.CopperGolem;
import net.minecraft.entity.EntityPredicate;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ShowVillagerFlowerGoal;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.AxisAlignedBB;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** An iron golem also offers its poppy to a copper golem, which puts it on its antenna. */
@Mixin(ShowVillagerFlowerGoal.class)
public abstract class OfferFlowerGoalMixin {
    @Shadow
    @Final
    private static EntityPredicate OFFER_TARGER_CONTEXT;
    @Shadow
    @Final
    private IronGolemEntity golem;
    @Shadow
    private VillagerEntity villager;
    @Shadow
    private int tick;
    @Unique
    private CopperGolem onetwentyone$friend;

    /** Reached only once the time of day and the chance have allowed an offer. */
    @Inject(method = "canUse", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/ai/goal/ShowVillagerFlowerGoal;villager:Lnet/minecraft/entity/merchant/villager/VillagerEntity;", ordinal = 1), cancellable = true)
    private void onetwentyone$findCopperGolem(CallbackInfoReturnable<Boolean> info) {
        LivingEntity other = this.golem.level.getNearestEntity(CopperGolem.class, OFFER_TARGER_CONTEXT, this.golem, this.golem.getX(), this.golem.getY(), this.golem.getZ(),
                this.onetwentyone$reach());
        this.onetwentyone$friend = null;
        if (other instanceof CopperGolem friend && (this.villager == null || this.golem.distanceToSqr(friend) < this.golem.distanceToSqr(this.villager))) {
            this.onetwentyone$friend = friend;
            info.setReturnValue(true);
        }
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$lookAtCopperGolem(CallbackInfo info) {
        if (this.onetwentyone$friend != null) {
            this.golem.getLookControl().setLookAt(this.onetwentyone$friend, 30.0F, 30.0F);
            this.tick--;
            info.cancel();
        }
    }

    @Inject(method = "stop", at = @At("TAIL"))
    private void onetwentyone$giveFlower(CallbackInfo info) {
        CopperGolem friend = this.onetwentyone$friend;
        if (friend != null && this.tick == 0 && friend.isAlive() && friend.getAntennaItem().isEmpty() && this.onetwentyone$reach().intersects(friend.getBoundingBox())) {
            friend.setAntennaItem(new ItemStack(Items.POPPY));
        }
        this.onetwentyone$friend = null;
    }

    @Unique
    private AxisAlignedBB onetwentyone$reach() {
        return this.golem.getBoundingBox().inflate(6.0D, 2.0D, 6.0D);
    }
}
