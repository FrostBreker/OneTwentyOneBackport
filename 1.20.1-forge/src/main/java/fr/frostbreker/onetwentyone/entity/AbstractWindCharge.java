package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.init.ModTags;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;

import javax.annotation.Nullable;

/** A ball of wind: it flies straight on, is sent back by a blow and bursts on the first thing it meets. */
public abstract class AbstractWindCharge extends Projectile {
    public static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, OneTwentyOneMod.id("wind_charge"));

    protected AbstractWindCharge(EntityType<? extends AbstractWindCharge> type, Level level) {
        super(type, level);
    }

    protected abstract void burst(Vec3 at);

    /** Whether a blow can send this wind charge another way now. */
    protected boolean canBeDeflected() {
        return true;
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    public void tick() {
        Level level = this.level();
        if (!level.isClientSide && this.getBlockY() > level.getMaxBuildHeight() + 30) {
            this.burst(this.position());
            this.discard();
            return;
        }
        Entity owner = this.getOwner();
        if (!level.isClientSide && (owner != null && owner.isRemoved() || !level.hasChunkAt(this.blockPosition()))) {
            this.discard();
            return;
        }
        super.tick();
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hit.getType() != HitResult.Type.MISS && !ForgeEventFactory.onProjectileImpact(this, hit)) {
            this.onHit(hit);
        }
        this.checkInsideBlocks();
        this.setPos(this.position().add(this.getDeltaMovement()));
        ProjectileUtil.rotateTowardsMovement(this, 0.2F);
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return !(entity instanceof AbstractWindCharge) && entity.getType() != EntityType.END_CRYSTAL && super.canHitEntity(entity);
    }

    @Override
    public boolean canCollideWith(Entity entity) {
        return !(entity instanceof AbstractWindCharge) && super.canCollideWith(entity);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (this.level().isClientSide) {
            return;
        }
        LivingEntity owner = this.getOwner() instanceof LivingEntity living ? living : null;
        Entity hit = result.getEntity();
        if (owner != null) {
            owner.setLastHurtMob(hit);
        }
        LivingEntity target = hit instanceof LivingEntity living ? living : null;
        LivingEntity enemy = target == null ? null : target.getLastHurtByMob();
        DamageSource source = new DamageSource(this.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DAMAGE), this, owner);
        if (hit.hurt(source, 1.0F) && target != null) {
            if (target.getType().is(ModTags.NO_ANGER_FROM_WIND_CHARGE)) {
                target.setLastHurtByMob(enemy);
            }
            if (owner != null) {
                this.doEnchantDamageEffects(owner, target);
            }
        }
        this.burst(this.position());
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide) {
            this.burst(result.getLocation().add(Vec3.atLowerCornerOf(result.getDirection().getNormal()).scale(0.25D)));
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            this.discard();
        }
    }

    /** A blow sends the wind charge where the attacker looks. */
    @Override
    public boolean skipAttackInteraction(Entity attacker) {
        if (!this.canBeDeflected()) {
            return false;
        }
        if (!this.level().isClientSide) {
            this.setDeltaMovement(attacker.getLookAngle().normalize());
            this.hasImpulse = true;
            this.setOwner(attacker);
        }
        if (attacker instanceof Player player) {
            this.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_NODAMAGE, player.getSoundSource(), 1.0F, 1.0F);
        }
        return true;
    }

    @Override
    protected AABB makeBoundingBox() {
        double half = this.getType().getDimensions().width / 2.0D;
        double bottom = this.getY() - 0.15D;
        return new AABB(this.getX() - half, bottom, this.getZ() - half, this.getX() + half, bottom + this.getType().getDimensions().height, this.getZ() + half);
    }

    @Override
    protected float getEyeHeight(net.minecraft.world.entity.Pose pose, net.minecraft.world.entity.EntityDimensions dimensions) {
        return 0.0F;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public float getPickRadius() {
        return 1.0F;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        double size = this.getBoundingBox().getSize() * 4.0D;
        size = (Double.isNaN(size) ? 4.0D : size) * 64.0D;
        return distance < size * size;
    }

    @Override
    public void push(double x, double y, double z) {
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public float getLightLevelDependentMagicValue() {
        return 1.0F;
    }

    @Nullable
    @Override
    public net.minecraft.world.item.ItemStack getPickResult() {
        return new net.minecraft.world.item.ItemStack(fr.frostbreker.onetwentyone.init.ModItems.WIND_CHARGE.get());
    }
}
