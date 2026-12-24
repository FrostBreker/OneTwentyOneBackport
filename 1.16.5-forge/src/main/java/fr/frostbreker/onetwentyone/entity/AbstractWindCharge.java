package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModTags;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.ProjectileHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.network.IPacket;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IndirectEntityDamageSource;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.fml.network.NetworkHooks;

/** A ball of wind: it flies straight on, is sent back by a blow and bursts on the first thing it meets. */
public abstract class AbstractWindCharge extends ProjectileEntity {

    protected AbstractWindCharge(EntityType<? extends AbstractWindCharge> type, World level) {
        super(type, level);
    }

    protected abstract void burst(Vector3d at);

    /** Whether a blow can send this wind charge another way now. */
    protected boolean canBeDeflected() {
        return true;
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    public void tick() {
        World level = this.level;
        if (!level.isClientSide && this.blockPosition().getY() > level.getMaxBuildHeight() + 30) {
            this.burst(this.position());
            this.remove();
            return;
        }
        Entity owner = this.getOwner();
        if (!level.isClientSide && (owner != null && owner.removed || !level.hasChunkAt(this.blockPosition()))) {
            this.remove();
            return;
        }
        super.tick();
        RayTraceResult hit = ProjectileHelper.getHitResult(this, this::canHitEntity);
        if (hit.getType() != RayTraceResult.Type.MISS && !ForgeEventFactory.onProjectileImpact(this, hit)) {
            this.onHit(hit);
        }
        this.checkInsideBlocks();
        Vector3d next = this.position().add(this.getDeltaMovement());
        this.setPos(next.x, next.y, next.z);
        ProjectileHelper.rotateTowardsMovement(this, 0.2F);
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
    protected void onHitEntity(EntityRayTraceResult result) {
        super.onHitEntity(result);
        if (this.level.isClientSide) {
            return;
        }
        LivingEntity owner = this.getOwner() instanceof LivingEntity living ? living : null;
        Entity hit = result.getEntity();
        if (owner != null) {
            owner.setLastHurtMob(hit);
        }
        LivingEntity target = hit instanceof LivingEntity living ? living : null;
        LivingEntity enemy = target == null ? null : target.getLastHurtByMob();
        DamageSource source = new IndirectEntityDamageSource("wind_charge", this, owner);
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
    protected void onHitBlock(BlockRayTraceResult result) {
        super.onHitBlock(result);
        if (!this.level.isClientSide) {
            this.burst(result.getLocation().add(Vector3d.atLowerCornerOf(result.getDirection().getNormal()).scale(0.25D)));
        }
    }

    @Override
    protected void onHit(RayTraceResult result) {
        super.onHit(result);
        if (!this.level.isClientSide) {
            this.remove();
        }
    }

    /** A blow sends the wind charge where the attacker looks. */
    @Override
    public boolean skipAttackInteraction(Entity attacker) {
        if (!this.canBeDeflected()) {
            return false;
        }
        if (!this.level.isClientSide) {
            this.setDeltaMovement(attacker.getLookAngle().normalize());
            this.hasImpulse = true;
            this.setOwner(attacker);
        }
        if (attacker instanceof PlayerEntity player) {
            this.level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_NODAMAGE, player.getSoundSource(), 1.0F, 1.0F);
        }
        return true;
    }

    @Override
    public void setPos(double x, double y, double z) {
        super.setPos(x, y, z);
        // The middle of the charge is a little above its place.
        double half = this.getType().getDimensions().width / 2.0D;
        double bottom = y - 0.15D;
        this.setBoundingBox(new AxisAlignedBB(x - half, bottom, z - half, x + half, bottom + this.getType().getDimensions().height, z + half));
    }

    @Override
    public IPacket<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    protected float getEyeHeight(net.minecraft.entity.Pose pose, net.minecraft.entity.EntitySize dimensions) {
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
    public float getBrightness() {
        return 1.0F;
    }

    @Override
    public ItemStack getPickedResult(RayTraceResult target) {
        return new ItemStack(ModItems.WIND_CHARGE.get());
    }
}
