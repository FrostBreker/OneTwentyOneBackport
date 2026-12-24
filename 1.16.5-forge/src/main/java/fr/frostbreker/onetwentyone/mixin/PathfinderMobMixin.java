package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.ghast.HappyGhast;
import fr.frostbreker.onetwentyone.leash.LeashWalker;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.PanicGoal;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreatureEntity.class)
public abstract class PathfinderMobMixin extends MobEntity implements LeashWalker {
    /** Any length over six blocks tells the animal that its leash is tight. */
    @Unique
    private static final float ONETWENTYONE_TIGHT = 7.0F;

    private PathfinderMobMixin(EntityType<? extends MobEntity> type, World level) {
        super(type, level);
    }

    @Shadow
    protected abstract double followLeashSpeed();

    @Shadow
    protected abstract void onLeashDistance(float distance);

    /** The rest of the method is the leash of the old versions. */
    @Inject(method = "tickLeash", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/CreatureEntity;getLeashHolder()Lnet/minecraft/entity/Entity;"), cancellable = true)
    private void onetwentyone$newLeash(CallbackInfo info) {
        info.cancel();
    }

    @Override
    public void onetwentyone$followHolder(Entity holder) {
        boolean sitting = (Object) this instanceof TameableEntity pet && pet.isInSittingPose();
        if (!sitting && !((Object) this instanceof HappyGhast) && this.goalSelector.getRunningGoals().noneMatch(goal -> goal.getGoal() instanceof PanicGoal)) {
            this.goalSelector.enableControlFlag(Goal.Flag.MOVE);
            Vector3d step = holder.position().subtract(this.position()).normalize().scale(Math.max(this.distanceTo(holder) - 2.0F, 0.0F));
            this.getNavigation().moveTo(this.getX() + step.x, this.getY() + step.y, this.getZ() + step.z, this.followLeashSpeed());
        }
    }

    @Override
    public void onetwentyone$leashPulled() {
        this.onLeashDistance(ONETWENTYONE_TIGHT);
        if ((Object) this instanceof HappyGhast ghast) {
            ghast.stopFlight();
        }
    }

    @Override
    public void onetwentyone$leashSnapped() {
        this.goalSelector.disableControlFlag(Goal.Flag.MOVE);
    }
}
