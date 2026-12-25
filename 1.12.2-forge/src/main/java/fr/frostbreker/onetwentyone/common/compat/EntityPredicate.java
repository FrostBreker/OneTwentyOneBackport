package fr.frostbreker.onetwentyone.common.compat;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

/** Which entities a mob notices. */
public final class EntityPredicate {
    private double range = -1.0D;
    private boolean unseen;
    private boolean invisible;
    private boolean invulnerable;
    private boolean sameTeam;
    private boolean nonAttackable;
    private Predicate<EntityLivingBase> selector = entity -> true;

    public EntityPredicate range(double value) {
        this.range = value;
        return this;
    }

    public EntityPredicate allowUnseeable() {
        this.unseen = true;
        return this;
    }

    public EntityPredicate ignoreInvisibilityTesting() {
        this.invisible = true;
        return this;
    }

    public EntityPredicate allowInvulnerable() {
        this.invulnerable = true;
        return this;
    }

    public EntityPredicate allowSameTeam() {
        this.sameTeam = true;
        return this;
    }

    public EntityPredicate allowNonAttackable() {
        this.nonAttackable = true;
        return this;
    }

    public EntityPredicate selector(Predicate<EntityLivingBase> value) {
        this.selector = value;
        return this;
    }

    public boolean test(@Nullable EntityLivingBase seeker, EntityLivingBase target) {
        if (seeker == target || !target.isEntityAlive() || target instanceof EntityPlayer player && player.isSpectator()) {
            return false;
        }
        if (!this.invulnerable && (target.getIsInvulnerable() || target instanceof EntityPlayer player && player.capabilities.disableDamage) || !this.selector.test(target)) {
            return false;
        }
        if (seeker == null) {
            return true;
        }
        if (!this.nonAttackable && !seeker.canEntityBeSeen(target) && !this.unseen || !this.sameTeam && seeker.isOnSameTeam(target)) {
            return false;
        }
        if (this.range > 0.0D) {
            double seen = 1.0D;
            if (target.isSneaking()) {
                seen *= 0.8D;
            }
            if (target.isInvisible() && !this.invisible) {
                seen *= 0.07D;
            }
            double reach = Math.max(this.range * seen, 2.0D);
            if (seeker.getDistanceSq(target) > reach * reach) {
                return false;
            }
        }
        return this.unseen || !(seeker instanceof EntityLiving mob) || mob.getEntitySenses().canSee(target);
    }

    public @Nullable EntityPlayer nearestPlayer(EntityLivingBase seeker) {
        return nearest(seeker, seeker.world.playerEntities);
    }

    public <T extends EntityLivingBase> @Nullable T nearest(EntityLivingBase seeker, List<T> among) {
        return among.stream().filter(one -> this.test(seeker, one)).min(Comparator.comparingDouble(seeker::getDistanceSq)).orElse(null);
    }
}
