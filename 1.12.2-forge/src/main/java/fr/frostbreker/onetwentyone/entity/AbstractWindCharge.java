package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModTags;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.ProjectileHelper;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.UUID;

/** A ball of wind: it flies straight on, is sent back by a blow and bursts on the first thing it meets. */
public abstract class AbstractWindCharge extends Entity implements IProjectile {
    private static final float SIZE = 0.3125F;
    private @Nullable Entity owner;
    private @Nullable UUID ownerId;
    private boolean hasLeftOwner;

    protected AbstractWindCharge(World level) {
        super(level);
        this.setSize(SIZE, SIZE);
    }

    protected abstract void burst(Vec3d at);

    /** Whether a blow can send this wind charge another way now. */
    protected boolean canBeDeflected() {
        return true;
    }

    public @Nullable Entity getOwner() {
        if (this.owner == null && this.ownerId != null && this.world instanceof WorldServer level) {
            this.owner = level.getEntityFromUuid(this.ownerId);
        }
        return this.owner;
    }

    public void setOwner(@Nullable Entity owner) {
        this.owner = owner;
        this.ownerId = owner == null ? null : owner.getUniqueID();
        this.hasLeftOwner = false;
    }

    @Override
    protected void entityInit() {
    }

    @Override
    public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
        double spread = 0.0075D * inaccuracy;
        Vec3d way = new Vec3d(x, y, z).normalize().add(this.rand.nextGaussian() * spread, this.rand.nextGaussian() * spread, this.rand.nextGaussian() * spread).scale(velocity);
        C.setDeltaMovement(this, way);
        this.rotationYaw = this.prevRotationYaw = (float) (MathHelper.atan2(way.x, way.z) * Later.RAD_TO_DEG);
        this.rotationPitch = this.prevRotationPitch = (float) (MathHelper.atan2(way.y, Later.horizontalDistance(way)) * Later.RAD_TO_DEG);
    }

    /** Shoots where the shooter looks, and adds the speed of the shooter. */
    public void shoot(Entity shooter, float pitch, float yaw, float velocity, float inaccuracy) {
        float x = -MathHelper.sin(yaw * Later.DEG_TO_RAD) * MathHelper.cos(pitch * Later.DEG_TO_RAD);
        float y = -MathHelper.sin(pitch * Later.DEG_TO_RAD);
        float z = MathHelper.cos(yaw * Later.DEG_TO_RAD) * MathHelper.cos(pitch * Later.DEG_TO_RAD);
        this.shoot(x, y, z, velocity, inaccuracy);
        C.push(this, shooter.motionX, shooter.onGround ? 0.0D : shooter.motionY, shooter.motionZ);
    }

    @Override
    public void onUpdate() {
        World level = this.world;
        if (!level.isRemote && this.posY > level.getHeight() + 30) {
            this.burst(this.getPositionVector());
            this.setDead();
            return;
        }
        Entity shooter = this.getOwner();
        if (!level.isRemote && (shooter != null && shooter.isDead || !level.isBlockLoaded(this.getPosition()))) {
            this.setDead();
            return;
        }
        super.onUpdate();
        if (!this.hasLeftOwner) {
            this.hasLeftOwner = shooter == null || !this.getEntityBoundingBox().expand(this.motionX, this.motionY, this.motionZ).grow(1.0D).intersects(shooter.getEntityBoundingBox());
        }
        RayTraceResult hit = this.findHit();
        if (hit != null && !ForgeEventFactory.onProjectileImpact(this, hit) && !this.isDead) {
            this.onImpact(hit);
        }
        this.doBlockCollisions();
        this.setPosition(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
        ProjectileHelper.rotateTowardsMovement(this, 0.2F);
    }

    private @Nullable RayTraceResult findHit() {
        Vec3d from = this.getPositionVector();
        Vec3d to = from.add(C.getDeltaMovement(this));
        RayTraceResult hit = this.world.rayTraceBlocks(from, to, false, true, false);
        if (hit != null) {
            to = hit.hitVec;
        }
        double nearest = Double.MAX_VALUE;
        for (Entity entity : this.world.getEntitiesWithinAABBExcludingEntity(this, this.getEntityBoundingBox().expand(this.motionX, this.motionY, this.motionZ).grow(1.0D))) {
            RayTraceResult touch = this.canHitEntity(entity) ? entity.getEntityBoundingBox().grow(0.3D).calculateIntercept(from, to) : null;
            if (touch != null && from.squareDistanceTo(touch.hitVec) < nearest) {
                nearest = from.squareDistanceTo(touch.hitVec);
                hit = new RayTraceResult(entity, touch.hitVec);
            }
        }
        return hit;
    }

    protected boolean canHitEntity(Entity entity) {
        if (entity instanceof AbstractWindCharge || entity instanceof EntityEnderCrystal || !entity.isEntityAlive() || !entity.canBeCollidedWith()
                || entity instanceof EntityPlayer player && player.isSpectator()) {
            return false;
        }
        Entity shooter = this.getOwner();
        return shooter == null || this.hasLeftOwner || !shooter.isRidingSameEntity(entity) && shooter != entity;
    }

    protected void onImpact(RayTraceResult result) {
        if (this.world.isRemote) {
            return;
        }
        if (result.entityHit != null) {
            this.hit(result.entityHit);
        } else {
            this.burst(result.hitVec.add(new Vec3d(result.sideHit.getDirectionVec()).scale(0.25D)));
        }
        this.setDead();
    }

    private void hit(Entity entity) {
        EntityLivingBase shooter = this.getOwner() instanceof EntityLivingBase living ? living : null;
        if (shooter != null) {
            shooter.setLastAttackedEntity(entity);
        }
        EntityLivingBase target = entity instanceof EntityLivingBase living ? living : null;
        EntityLivingBase enemy = target == null ? null : target.getRevengeTarget();
        if (entity.attackEntityFrom(new EntityDamageSourceIndirect("wind_charge", this, shooter).setProjectile(), 1.0F) && target != null) {
            if (C.is(target, ModTags.NO_ANGER_FROM_WIND_CHARGE)) {
                target.setRevengeTarget(enemy);
            }
            if (shooter != null) {
                this.applyEnchantments(shooter, target);
            }
        }
        this.burst(this.getPositionVector());
    }

    /** A blow sends the wind charge where the attacker looks. */
    @Override
    public boolean hitByEntity(Entity attacker) {
        if (!this.canBeDeflected()) {
            return false;
        }
        if (!this.world.isRemote) {
            C.setDeltaMovement(this, attacker.getLookVec().normalize());
            this.velocityChanged = true;
            this.setOwner(attacker);
        }
        if (attacker instanceof EntityPlayer player) {
            this.world.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.ENTITY_PLAYER_ATTACK_NODAMAGE, player.getSoundCategory(), 1.0F, 1.0F);
        }
        return true;
    }

    /** The middle of the charge is a little above its place. */
    @Override
    public void setPosition(double x, double y, double z) {
        super.setPosition(x, y, z);
        this.setEntityBoundingBox(this.getEntityBoundingBox().offset(0.0D, -0.15D, 0.0D));
    }

    @Override
    public float getEyeHeight() {
        return 0.0F;
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public float getCollisionBorderSize() {
        return 1.0F;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean isInRangeToRenderDist(double distance) {
        double size = this.getEntityBoundingBox().getAverageEdgeLength() * 4.0D;
        size = (Double.isNaN(size) ? 4.0D : size) * 64.0D;
        return distance < size * size;
    }

    @Override
    public void addVelocity(double x, double y, double z) {
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return false;
    }

    @Override
    public float getBrightness() {
        return 1.0F;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getBrightnessForRender() {
        return Later.FULL_BRIGHT;
    }

    @Override
    public ItemStack getPickedResult(RayTraceResult target) {
        return new ItemStack(ModItems.WIND_CHARGE.get());
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        if (this.ownerId != null) {
            tag.setUniqueId("Owner", this.ownerId);
        }
        tag.setBoolean("LeftOwner", this.hasLeftOwner);
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        this.ownerId = tag.hasUniqueId("Owner") ? tag.getUniqueId("Owner") : null;
        this.owner = null;
        this.hasLeftOwner = tag.getBoolean("LeftOwner");
    }
}
