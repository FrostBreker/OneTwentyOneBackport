package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.ghast.HappyGhast;
import fr.frostbreker.onetwentyone.leash.LeashWalker;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PathfinderMob.class)
public abstract class PathfinderMobMixin extends Mob implements LeashWalker {
    /** Any length over six blocks tells the animal that its leash is tight. */
    @Unique
    private static final float ONETWENTYONE_TIGHT = 7.0F;

    private PathfinderMobMixin(EntityType<? extends Mob> type, Level level) {
        super(type, level);
    }

    @Shadow
    protected abstract boolean shouldStayCloseToLeashHolder();

    @Shadow
    protected abstract double followLeashSpeed();

    @Shadow
    protected abstract void onLeashDistance(float distance);

    /** The rest of the method is the leash of the old versions. */
    @Inject(method = "tickLeash", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/PathfinderMob;getLeashHolder()Lnet/minecraft/world/entity/Entity;"), cancellable = true)
    private void onetwentyone$newLeash(CallbackInfo info) {
        info.cancel();
    }

    @Override
    public void onetwentyone$followHolder(Entity holder) {
        boolean sitting = (Object) this instanceof TamableAnimal pet && pet.isInSittingPose();
        if (!sitting && this.shouldStayCloseToLeashHolder() && this.goalSelector.getRunningGoals().noneMatch(goal -> goal.getGoal() instanceof PanicGoal)) {
            this.goalSelector.enableControlFlag(Goal.Flag.MOVE);
            Vec3 step = holder.position().subtract(this.position()).normalize().scale(Math.max(this.distanceTo(holder) - 2.0F, 0.0F));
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
