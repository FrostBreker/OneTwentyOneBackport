package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.AttributeModifierMap;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.ParticleTypes;
import fr.frostbreker.onetwentyone.common.compat.RayTraceContext;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.MobEffects;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The Breeze. It slides around its target, takes a deep breath, leaps behind it and shoots a wind charge at each landing.
 * Projectiles bounce off it (see {@code ProjectileDeflectionEvents}).
 */
public class BreezeEntity extends EntityMob {
    private boolean flying;
    /** What the Breeze does now. The client plays the animations and the particles from it. */
    public enum Action {
        STANDING, SLIDING, SHOOTING, INHALING, LONG_JUMPING
    }

    private static final DataParameter<Byte> ACTION = EntityDataManager.createKey(BreezeEntity.class, DataSerializers.BYTE);
    private static final Integer[] JUMP_ANGLES = {40, 55, 60, 75, 80};
    private static final float MAX_JUMP_VELOCITY = 1.4F;
    private static final double AGGRO_RANGE = 24.0D;
    private static final int SHOOT_DELAY = 15;
    private static final int SHOOT_RECOVERY = 4;

    public final AnimationState slide = new AnimationState();
    public final AnimationState slideBack = new AnimationState();
    public final AnimationState longJump = new AnimationState();
    public final AnimationState shoot = new AnimationState();

    private int trailTicks;
    private int whirlTicks;

    /** Ticks since the action began. */
    private int actionTicks;
    /** For so many ticks the Breeze still wants to shoot. */
    private int wantsToShoot;
    private int shootCooldown;
    private int jumpCooldown;
    private int slideLimit;
    private int restTicks;
    private boolean leavingWater;
    @Nullable
    private BlockPos jumpTarget;

    public BreezeEntity(World level) {
        super(level);
        this.setSize(0.6F, 1.77F);
        this.setPathPriority(PathNodeType.TRAPDOOR, -1.0F);
        this.setPathPriority(PathNodeType.DAMAGE_FIRE, -1.0F);
        this.experienceValue = 10;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return new AttributeModifierMap.MutableAttribute()
                .add(SharedMonsterAttributes.MOVEMENT_SPEED, 0.63D)
                .add(SharedMonsterAttributes.MAX_HEALTH, 30.0D)
                .add(SharedMonsterAttributes.FOLLOW_RANGE, AGGRO_RANGE)
                .add(SharedMonsterAttributes.ATTACK_DAMAGE, 3.0D);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        createAttributes().apply(this);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, true));
        this.targetTasks.addTask(3, new EntityAINearestAttackableTarget<>(this, EntityIronGolem.class, true));
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(ACTION, (byte) 0);
    }

    public Action getAction() {
        return Action.values()[this.dataManager.get(ACTION)];
    }

    private void setAction(Action action) {
        this.dataManager.set(ACTION, (byte) action.ordinal());
        this.actionTicks = 0;
    }

    // --- thoughts -----------------------------------------------------------------------------------------------

    @Override
    protected void updateAITasks() {
        super.updateAITasks();
        this.wantsToShoot = Math.max(0, this.wantsToShoot - 1);
        this.shootCooldown = Math.max(0, this.shootCooldown - 1);
        this.jumpCooldown = Math.max(0, this.jumpCooldown - 1);
        this.actionTicks++;
        EntityLivingBase target = this.getAttackTarget();
        if (target != null && !isPrey(target)) {
            this.setAttackTarget(null);
            target = null;
        }
        switch (this.getAction()) {
            case STANDING -> this.choose(target);
            case SLIDING -> {
                if (this.actionTicks > this.slideLimit || this.getNavigator().noPath()) {
                    this.getNavigator().clearPath();
                    this.setAction(Action.STANDING);
                    if (target != null) {
                        this.wantsToShoot = 60;
                    }
                }
            }
            case SHOOTING -> this.tickShooting(target);
            case INHALING, LONG_JUMPING -> this.tickJump();
        }
    }

    private void choose(@Nullable EntityLivingBase target) {
        if (target == null) {
            this.idle();
            return;
        }
        this.getLookHelper().setLookPositionWithEntity(target, this.getHeadRotSpeed(), this.getVerticalFaceSpeed());
        if (this.wantsToShoot > 0 && this.shootCooldown == 0) {
            double distance = this.getDistanceSq(target);
            if (distance > 4.0D && distance < 256.0D) {
                this.setAction(Action.SHOOTING);
                this.playSound(ModSounds.BREEZE_INHALE.get(), 1.0F, 1.0F);
                return;
            }
            this.wantsToShoot = 0;
        }
        if (this.wantsToShoot > 0) {
            return;
        }
        if (this.jumpCooldown == 0 && this.findJump(target)) {
            this.setAction(Action.INHALING);
            this.world.playSound(null, this.posX, this.posY, this.posZ, ModSounds.BREEZE_CHARGE.get(), SoundCategory.HOSTILE, 1.0F, 1.0F);
            this.lookAt(C.atCenterOf(this.jumpTarget));
        } else if (this.isRiding() || this.isInWater() || this.isPotionActive(MobEffects.LEVITATION)) {
            this.wantsToShoot = 60;
        } else if (this.onGround && this.jumpCooldown == 0 && this.getAttackTarget() != null) {
            this.slideTo(this.pointAround(target));
        }
    }

    private void idle() {
        if (this.restTicks > 0) {
            this.restTicks--;
            return;
        }
        if (this.rand.nextInt(3) == 0) {
            this.restTicks = 20 + this.rand.nextInt(80);
            return;
        }
        Vec3d stroll = RandomPositionGenerator.findRandomTarget(this, 10, 7);
        if (stroll != null) {
            this.slideTo(stroll);
        }
    }

    // --- slide --------------------------------------------------------------------------------------------------

    private void slideTo(Vec3d place) {
        if (this.getNavigator().tryMoveToXYZ(place.x, place.y, place.z, 0.6D)) {
            this.slideLimit = 20 + this.rand.nextInt(20);
            this.setAction(Action.SLIDING);
            this.playSound(ModSounds.BREEZE_SLIDE.get(), 1.0F, 1.0F);
        } else if (this.getAttackTarget() != null) {
            this.wantsToShoot = 60;
        }
    }

    /** Away from a target that is too near, else behind it or to the middle circle around it. */
    private Vec3d pointAround(EntityLivingBase target) {
        Vec3d here = C.atCenterOf(this.getPosition());
        Vec3d there = target.getPositionVector();
        if (Later.square(there.x - here.x) + Later.square(there.z - here.z) < 16.0D && Math.abs(there.y - here.y) < 10.0D) {
            Vec3d away = RandomPositionGenerator.findRandomTargetBlockAwayFrom(this, 5, 5, there);
            if (away != null && this.sees(away) && C.distanceToSqr(target, away) > target.getDistanceSq(this)) {
                return away;
            }
        }
        if (this.rand.nextBoolean()) {
            return this.pointBehind(target);
        }
        Vec3d way = there.subtract(this.getPositionVector());
        return this.getPositionVector().add(way.normalize().scale(way.length() - C.lerp(this.rand.nextDouble(), 8.0D, 4.0D)));
    }

    private Vec3d pointBehind(EntityLivingBase target) {
        float yaw = target.rotationYawHead + 180.0F + (float) this.rand.nextGaussian() * 45.0F;
        return target.getPositionVector().add(Vec3d.fromPitchYaw(0.0F, yaw).scale(C.lerp(this.rand.nextFloat(), 4.0F, 8.0F)));
    }

    private boolean sees(Vec3d place) {
        return place.distanceTo(this.getPositionVector()) <= 50.0D && RayTraceContext.clip(this.world, new RayTraceContext(this.getPositionVector(), place,
                RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, this)).typeOfHit == RayTraceResult.Type.MISS;
    }

    // --- shot ---------------------------------------------------------------------------------------------------

    private void tickShooting(@Nullable EntityLivingBase target) {
        if (target == null || this.actionTicks > SHOOT_DELAY + 1 + SHOOT_RECOVERY) {
            this.setAction(Action.STANDING);
            this.shootCooldown = 10;
            this.wantsToShoot = 0;
            return;
        }
        this.lookAt(target.getPositionVector());
        if (this.actionTicks == SHOOT_DELAY && this.getLook(1.0F).dotProduct(target.getPositionVector().subtract(this.getPositionVector()).normalize()) > 0.5D) {
            BreezeWindCharge charge = new BreezeWindCharge(this);
            this.playSound(ModSounds.BREEZE_SHOOT.get(), 1.5F, 1.0F);
            charge.shoot(target.posX - this.posX, C.getY(target, target.isRiding() ? 0.8D : 0.3D) - C.getY(this, 0.5D), target.posZ - this.posZ,
                    0.7F, 5 - this.world.getDifficulty().getId() * 4);
            this.world.spawnEntity(charge);
        }
    }

    // --- leap ---------------------------------------------------------------------------------------------------

    private boolean findJump(EntityLivingBase target) {
        if (!this.onGround && !this.isInWater() || this.isInWater() && C.getFluidHeight(this, Material.WATER) > this.getEyeHeight() || this.isInLava()) {
            return false;
        }
        if (!C.closerThan(target, this, AGGRO_RANGE)) {
            this.setAttackTarget(null);
            return false;
        }
        if (target.getDistance(this) <= 4.0F) {
            return false;
        }
        for (int i = 1; i <= 4; i++) {
            BlockPos above = this.getPosition().up(i);
            if (this.world.getBlockState(above).getMaterial() != Material.AIR && this.world.getBlockState(above).getMaterial() != Material.WATER) {
                return false;
            }
        }
        BlockPos place = this.surfaceNear(this.pointBehind(target));
        if (place == null || isDangerous(this.world.getBlockState(place.down()).getBlock())
                || !this.sees(C.atCenterOf(place)) && !this.sees(C.atCenterOf(place.up(4)))) {
            return false;
        }
        this.jumpTarget = place;
        return true;
    }

    @Nullable
    private BlockPos surfaceNear(Vec3d place) {
        for (EnumFacing way : new EnumFacing[]{EnumFacing.DOWN, EnumFacing.UP}) {
            RayTraceResult hit = RayTraceContext.clip(this.world, new RayTraceContext(place, Later.offset(place, way, 10.0D), RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, this));
            if (hit.typeOfHit == RayTraceResult.Type.BLOCK) {
                return new BlockPos(hit.hitVec).up();
            }
        }
        return null;
    }

    private void tickJump() {
        boolean wet = this.isInWater();
        if (!wet) {
            this.leavingWater = false;
        }
        if (this.getAction() == Action.INHALING) {
            if (this.actionTicks < 10) {
                return;
            }
            Vec3d jump = this.jumpTarget == null ? null : this.jumpVector(C.atBottomCenterOf(this.jumpTarget));
            if (jump == null) {
                this.endJump();
                return;
            }
            this.leavingWater = wet;
            this.playSound(ModSounds.BREEZE_JUMP.get(), 1.0F, 1.0F);
            this.setAction(Action.LONG_JUMPING);
            this.rotationYaw = this.renderYawOffset;
            this.flying = true;
            C.setDeltaMovement(this, jump);
        } else if (this.onGround || wet && !this.leavingWater) {
            this.playSound(ModSounds.BREEZE_LAND.get(), 1.0F, 1.0F);
            this.endJump();
            this.jumpCooldown = this.getLastDamageSource() != null ? 2 : 10;
            this.wantsToShoot = 100;
        } else if (this.actionTicks > 200) {
            this.endJump();
        }
    }

    /** The air does not slow a long jump. */
    @Override
    public void travel(float strafe, float vertical, float forward) {
        if (this.flying && this.isServerWorld() && !this.isInWater() && !this.isInLava()) {
            this.move(MoverType.SELF, this.motionX, this.motionY, this.motionZ);
            C.setDeltaMovement(this, C.getDeltaMovement(this).subtract(0.0D, 0.08D, 0.0D));
        } else {
            super.travel(strafe, vertical, forward);
        }
    }

    private void endJump() {
        this.setAction(Action.STANDING);
        this.flying = false;
        this.jumpTarget = null;
        this.leavingWater = false;
    }

    /** The push that lands on the place, from one of a few angles; null when it is too far for all of them. */
    @Nullable
    private Vec3d jumpVector(Vec3d place) {
        List<Integer> angles = new ArrayList<>(Arrays.asList(JUMP_ANGLES));
        Collections.shuffle(angles);
        Vec3d flat = new Vec3d(place.x - this.posX, 0.0D, place.z - this.posZ).normalize().scale(0.5D);
        Vec3d way = place.subtract(flat).subtract(this.getPositionVector());
        double yaw = Math.atan2(way.z, way.x);
        double distance = Later.horizontalDistance(way);
        for (int angle : angles) {
            double pitch = Math.toRadians(angle);
            double squared = distance * distance * 0.08D / (distance * Math.sin(2.0D * pitch) - 2.0D * way.y * Later.square(Math.cos(pitch)));
            if (squared >= 0.0D && Math.sqrt(squared) <= MAX_JUMP_VELOCITY) {
                double landMovementFactor = Math.sqrt(squared);
                double forward = landMovementFactor * Math.cos(pitch);
                return new Vec3d(forward * Math.cos(yaw), landMovementFactor * Math.sin(pitch), forward * Math.sin(yaw)).scale(0.95D);
            }
        }
        return null;
    }

    // --- looks and sounds ---------------------------------------------------------------------------------------

    @Override
    public void notifyDataManagerChange(DataParameter<?> key) {
        if (ACTION.equals(key) && this.world.isRemote) {
            this.shoot.stop();
            this.longJump.stop();
            switch (this.getAction()) {
                case SHOOTING -> this.shoot.startIfStopped(this.ticksExisted);
                case INHALING -> this.longJump.startIfStopped(this.ticksExisted);
                case SLIDING -> this.slide.startIfStopped(this.ticksExisted);
                default -> {
                }
            }
        }
        super.notifyDataManagerChange(key);
    }

    @Override
    public void onUpdate() {
        Action action = this.getAction();
        if (this.world.isRemote) {
            if (action == Action.LONG_JUMPING) {
                this.jumpTrail();
            } else {
                this.trailTicks = 0;
                this.groundParticles(action == Action.SLIDING ? 20 : 1);
            }
            if (action != Action.SLIDING && this.slide.isStarted()) {
                this.slideBack.start(this.ticksExisted);
                this.slide.stop();
            }
            this.whirlTicks = this.whirlTicks == 0 ? 1 + this.rand.nextInt(80) : this.whirlTicks - 1;
            if (this.whirlTicks == 0) {
                this.playHere(ModSounds.BREEZE_WHIRL.get(), 0.8F + 0.2F * this.rand.nextFloat(), 0.7F + 0.4F * this.rand.nextFloat());
            }
        }
        super.onUpdate();
    }

    private void playHere(SoundEvent sound, float volume, float pitch) {
        this.world.playSound(this.posX, this.posY, this.posZ, sound, this.getSoundCategory(), volume, pitch, false);
    }

    private IBlockState groundState() {
        IBlockState feet = this.world.getBlockState(new BlockPos(this));
        return feet.getMaterial() == Material.AIR ? this.world.getBlockState(Later.onPos(this)) : feet;
    }

    private void jumpTrail() {
        if (++this.trailTicks > 5) {
            return;
        }
        Vec3d at = this.getPositionVector().add(C.getDeltaMovement(this)).add(0.0D, 0.1D, 0.0D);
        for (int i = 0; i < 3; i++) {
            C.addParticle(this.world, ParticleTypes.block(this.groundState()), at.x, at.y, at.z, 0.0D, 0.0D, 0.0D);
        }
    }

    private void groundParticles(int amount) {
        IBlockState ground = this.groundState();
        if (this.isRiding() || ground.getRenderType() == EnumBlockRenderType.INVISIBLE) {
            return;
        }
        Vec3d center = this.getEntityBoundingBox().getCenter();
        for (int i = 0; i < amount; i++) {
            C.addParticle(this.world, ParticleTypes.block(ground), center.x, this.posY, center.z, 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    public void playLivingSound() {
        if (this.getAttackTarget() == null || !this.onGround) {
            this.playHere(this.getAmbientSound(), 1.0F, 1.0F);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.onGround ? ModSounds.BREEZE_IDLE_GROUND.get() : ModSounds.BREEZE_IDLE_AIR.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.BREEZE_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.BREEZE_DEATH.get();
    }

    /** Its steps have no sound. */
    @Override
    protected void playStepSound(BlockPos pos, Block block) {
    }

    // --- body ---------------------------------------------------------------------------------------------------

    public double getSnoutY() {
        return C.getEyeY(this) - 0.4D;
    }

    @Override
    public float getEyeHeight() {
        return 1.3452F;
    }

    private static boolean isPrey(EntityLivingBase target) {
        return target.isEntityAlive() && (target instanceof EntityPlayer player && !player.isSpectator() && !player.isCreative() || target instanceof EntityIronGolem);
    }

    private static boolean isDangerous(Block block) {
        return block == Blocks.CACTUS || block == Blocks.MAGMA || block == Blocks.FIRE || block == Blocks.LAVA || block == Blocks.FLOWING_LAVA;
    }

    private void lookAt(Vec3d place) {
        double x = place.x - this.posX;
        double y = place.y - C.getEyeY(this);
        double z = place.z - this.posZ;
        this.rotationPitch = MathHelper.wrapDegrees((float) -(MathHelper.atan2(y, Math.sqrt(x * x + z * z)) * Later.RAD_TO_DEG));
        this.rotationYaw = MathHelper.wrapDegrees((float) (MathHelper.atan2(z, x) * Later.RAD_TO_DEG) - 90.0F);
        this.rotationYawHead = this.rotationYaw;
        this.renderYawOffset = this.rotationYaw;
    }

    @Override
    public int getHorizontalFaceSpeed() {
        return 30;
    }

    private int getHeadRotSpeed() {
        return 25;
    }

    @Override
    public boolean isEntityInvulnerable(DamageSource source) {
        return source.getTrueSource() instanceof BreezeEntity || super.isEntityInvulnerable(source);
    }

    @Override
    public void fall(float distance, float multiplier) {
        if (distance > 3.0F) {
            this.playSound(ModSounds.BREEZE_LAND.get(), 1.0F, 1.0F);
        }
    }

    @Override
    protected ResourceLocation getLootTable() {
        return OneTwentyOneMod.id("entities/breeze");
    }
}
