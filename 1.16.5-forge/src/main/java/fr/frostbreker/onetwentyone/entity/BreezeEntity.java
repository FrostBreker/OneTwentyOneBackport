package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.entity.AnimationState;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.command.arguments.EntityAnchorArgument;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.potion.Effects;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Direction;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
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
public class BreezeEntity extends MonsterEntity {
    private boolean flying;
    /** What the Breeze does now. The client plays the animations and the particles from it. */
    public enum Action {
        STANDING, SLIDING, SHOOTING, INHALING, LONG_JUMPING
    }

    private static final DataParameter<Byte> ACTION = EntityDataManager.defineId(BreezeEntity.class, DataSerializers.BYTE);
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

    public BreezeEntity(EntityType<? extends MonsterEntity> type, World level) {
        super(type, level);
        this.setPathfindingMalus(PathNodeType.TRAPDOOR, -1.0F);
        this.setPathfindingMalus(PathNodeType.DAMAGE_FIRE, -1.0F);
        this.xpReward = 10;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MobEntity.createMobAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.63D)
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.FOLLOW_RANGE, AGGRO_RANGE)
                .add(Attributes.ATTACK_DAMAGE, 3.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolemEntity.class, true));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ACTION, (byte) 0);
    }

    public Action getAction() {
        return Action.values()[this.entityData.get(ACTION)];
    }

    private void setAction(Action action) {
        this.entityData.set(ACTION, (byte) action.ordinal());
        this.actionTicks = 0;
    }

    // --- thoughts -----------------------------------------------------------------------------------------------

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.wantsToShoot = Math.max(0, this.wantsToShoot - 1);
        this.shootCooldown = Math.max(0, this.shootCooldown - 1);
        this.jumpCooldown = Math.max(0, this.jumpCooldown - 1);
        this.actionTicks++;
        LivingEntity target = this.getTarget();
        if (target != null && !this.canAttack(target)) {
            this.setTarget(null);
            target = null;
        }
        switch (this.getAction()) {
            case STANDING -> this.choose(target);
            case SLIDING -> {
                if (this.actionTicks > this.slideLimit || this.getNavigation().isDone()) {
                    this.getNavigation().stop();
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

    private void choose(@Nullable LivingEntity target) {
        if (target == null) {
            this.idle();
            return;
        }
        this.getLookControl().setLookAt(target, this.getHeadRotSpeed(), this.getMaxHeadXRot());
        if (this.wantsToShoot > 0 && this.shootCooldown == 0) {
            double distance = this.distanceToSqr(target);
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
            this.level.playSound(null, this, ModSounds.BREEZE_CHARGE.get(), SoundCategory.HOSTILE, 1.0F, 1.0F);
            this.lookAt(EntityAnchorArgument.Type.EYES, Vector3d.atCenterOf(this.jumpTarget));
        } else if (this.isPassenger() || this.isInWater() || this.hasEffect(Effects.LEVITATION)) {
            this.wantsToShoot = 60;
        } else if (this.isOnGround() && this.jumpCooldown == 0 && this.getTarget() != null) {
            this.slideTo(this.pointAround(target));
        }
    }

    private void idle() {
        if (this.restTicks > 0) {
            this.restTicks--;
            return;
        }
        if (this.random.nextInt(3) == 0) {
            this.restTicks = 20 + this.random.nextInt(80);
            return;
        }
        Vector3d stroll = RandomPositionGenerator.getPos(this, 10, 7);
        if (stroll != null) {
            this.slideTo(stroll);
        }
    }

    // --- slide --------------------------------------------------------------------------------------------------

    private void slideTo(Vector3d place) {
        if (this.getNavigation().moveTo(place.x, place.y, place.z, 0.6D)) {
            this.slideLimit = 20 + this.random.nextInt(20);
            this.setAction(Action.SLIDING);
            this.playSound(ModSounds.BREEZE_SLIDE.get(), 1.0F, 1.0F);
        } else if (this.getTarget() != null) {
            this.wantsToShoot = 60;
        }
    }

    /** Away from a target that is too near, else behind it or to the middle circle around it. */
    private Vector3d pointAround(LivingEntity target) {
        Vector3d here = Vector3d.atCenterOf(this.blockPosition());
        Vector3d there = target.position();
        if (Later.square(there.x - here.x) + Later.square(there.z - here.z) < 16.0D && Math.abs(there.y - here.y) < 10.0D) {
            Vector3d away = RandomPositionGenerator.getPosAvoid(this, 5, 5, there);
            if (away != null && this.sees(away) && target.distanceToSqr(away) > target.distanceToSqr(this)) {
                return away;
            }
        }
        if (this.random.nextBoolean()) {
            return this.pointBehind(target);
        }
        Vector3d way = there.subtract(this.position());
        return this.position().add(way.normalize().scale(way.length() - MathHelper.lerp(this.random.nextDouble(), 8.0D, 4.0D)));
    }

    private Vector3d pointBehind(LivingEntity target) {
        float yaw = target.yHeadRot + 180.0F + (float) this.random.nextGaussian() * 45.0F;
        return target.position().add(Vector3d.directionFromRotation(0.0F, yaw).scale(MathHelper.lerp(this.random.nextFloat(), 4.0F, 8.0F)));
    }

    private boolean sees(Vector3d place) {
        return place.distanceTo(this.position()) <= 50.0D && this.level.clip(new RayTraceContext(this.position(), place,
                RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, this)).getType() == RayTraceResult.Type.MISS;
    }

    // --- shot ---------------------------------------------------------------------------------------------------

    private void tickShooting(@Nullable LivingEntity target) {
        if (target == null || this.actionTicks > SHOOT_DELAY + 1 + SHOOT_RECOVERY) {
            this.setAction(Action.STANDING);
            this.shootCooldown = 10;
            this.wantsToShoot = 0;
            return;
        }
        this.lookAt(EntityAnchorArgument.Type.EYES, target.position());
        if (this.actionTicks == SHOOT_DELAY && this.getViewVector(1.0F).dot(target.position().subtract(this.position()).normalize()) > 0.5D) {
            BreezeWindCharge charge = new BreezeWindCharge(this);
            this.playSound(ModSounds.BREEZE_SHOOT.get(), 1.5F, 1.0F);
            charge.shoot(target.getX() - this.getX(), target.getY(target.isPassenger() ? 0.8D : 0.3D) - this.getY(0.5D), target.getZ() - this.getZ(),
                    0.7F, 5 - this.level.getDifficulty().getId() * 4);
            this.level.addFreshEntity(charge);
        }
    }

    // --- leap ---------------------------------------------------------------------------------------------------

    private boolean findJump(LivingEntity target) {
        if (!this.isOnGround() && !this.isInWater() || this.isInWater() && this.getFluidHeight(FluidTags.WATER) > this.getFluidJumpThreshold() || this.isInLava()) {
            return false;
        }
        if (!target.closerThan(this, AGGRO_RANGE)) {
            this.setTarget(null);
            return false;
        }
        if (target.distanceTo(this) <= 4.0F) {
            return false;
        }
        for (int i = 1; i <= 4; i++) {
            BlockPos above = this.blockPosition().above(i);
            if (!this.level.getBlockState(above).isAir() && !this.level.getFluidState(above).is(FluidTags.WATER)) {
                return false;
            }
        }
        BlockPos place = this.surfaceNear(this.pointBehind(target));
        if (place == null || this.getType().isBlockDangerous(this.level.getBlockState(place.below()))
                || !this.sees(Vector3d.atCenterOf(place)) && !this.sees(Vector3d.atCenterOf(place.above(4)))) {
            return false;
        }
        this.jumpTarget = place;
        return true;
    }

    @Nullable
    private BlockPos surfaceNear(Vector3d place) {
        for (Direction way : new Direction[]{Direction.DOWN, Direction.UP}) {
            RayTraceResult hit = this.level.clip(new RayTraceContext(place, Later.relative(place, way, 10.0D), RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, this));
            if (hit.getType() == RayTraceResult.Type.BLOCK) {
                return new BlockPos(hit.getLocation()).above();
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
            Vector3d jump = this.jumpTarget == null ? null : this.jumpVector(Vector3d.atBottomCenterOf(this.jumpTarget));
            if (jump == null) {
                this.endJump();
                return;
            }
            this.leavingWater = wet;
            this.playSound(ModSounds.BREEZE_JUMP.get(), 1.0F, 1.0F);
            this.setAction(Action.LONG_JUMPING);
            this.yRot = this.yBodyRot;
            this.flying = true;
            this.setDeltaMovement(jump);
        } else if (this.isOnGround() || wet && !this.leavingWater) {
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
    public void travel(Vector3d input) {
        if (this.flying && this.isEffectiveAi() && !this.isInWater() && !this.isInLava()) {
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().subtract(0.0D, 0.08D, 0.0D));
        } else {
            super.travel(input);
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
    private Vector3d jumpVector(Vector3d place) {
        List<Integer> angles = new ArrayList<>(Arrays.asList(JUMP_ANGLES));
        Collections.shuffle(angles);
        Vector3d flat = new Vector3d(place.x - this.getX(), 0.0D, place.z - this.getZ()).normalize().scale(0.5D);
        Vector3d way = place.subtract(flat).subtract(this.position());
        double yaw = Math.atan2(way.z, way.x);
        double distance = Later.horizontalDistance(way);
        for (int angle : angles) {
            double pitch = Math.toRadians(angle);
            double squared = distance * distance * 0.08D / (distance * Math.sin(2.0D * pitch) - 2.0D * way.y * Later.square(Math.cos(pitch)));
            if (squared >= 0.0D && Math.sqrt(squared) <= MAX_JUMP_VELOCITY) {
                double speed = Math.sqrt(squared);
                double forward = speed * Math.cos(pitch);
                return new Vector3d(forward * Math.cos(yaw), speed * Math.sin(pitch), forward * Math.sin(yaw)).scale(0.95D);
            }
        }
        return null;
    }

    // --- looks and sounds ---------------------------------------------------------------------------------------

    @Override
    public void onSyncedDataUpdated(DataParameter<?> key) {
        if (ACTION.equals(key) && this.level.isClientSide) {
            this.shoot.stop();
            this.longJump.stop();
            switch (this.getAction()) {
                case SHOOTING -> this.shoot.startIfStopped(this.tickCount);
                case INHALING -> this.longJump.startIfStopped(this.tickCount);
                case SLIDING -> this.slide.startIfStopped(this.tickCount);
                default -> {
                }
            }
        }
        super.onSyncedDataUpdated(key);
    }

    @Override
    public void tick() {
        Action action = this.getAction();
        if (this.level.isClientSide) {
            if (action == Action.LONG_JUMPING) {
                this.jumpTrail();
            } else {
                this.trailTicks = 0;
                this.groundParticles(action == Action.SLIDING ? 20 : 1);
            }
            if (action != Action.SLIDING && this.slide.isStarted()) {
                this.slideBack.start(this.tickCount);
                this.slide.stop();
            }
            this.whirlTicks = this.whirlTicks == 0 ? 1 + this.random.nextInt(80) : this.whirlTicks - 1;
            if (this.whirlTicks == 0) {
                this.playHere(ModSounds.BREEZE_WHIRL.get(), 0.8F + 0.2F * this.random.nextFloat(), 0.7F + 0.4F * this.random.nextFloat());
            }
        }
        super.tick();
    }

    private void playHere(SoundEvent sound, float volume, float pitch) {
        this.level.playLocalSound(this.getX(), this.getY(), this.getZ(), sound, this.getSoundSource(), volume, pitch, false);
    }

    private BlockState groundState() {
        return this.getFeetBlockState().isAir() ? this.getBlockStateOn() : this.getFeetBlockState();
    }

    private void jumpTrail() {
        if (++this.trailTicks > 5) {
            return;
        }
        Vector3d at = this.position().add(this.getDeltaMovement()).add(0.0D, 0.1D, 0.0D);
        for (int i = 0; i < 3; i++) {
            this.level.addParticle(new BlockParticleData(ParticleTypes.BLOCK, this.groundState()), at.x, at.y, at.z, 0.0D, 0.0D, 0.0D);
        }
    }

    private void groundParticles(int amount) {
        BlockState ground = this.groundState();
        if (this.isPassenger() || ground.getRenderShape() == BlockRenderType.INVISIBLE) {
            return;
        }
        Vector3d center = this.getBoundingBox().getCenter();
        for (int i = 0; i < amount; i++) {
            this.level.addParticle(new BlockParticleData(ParticleTypes.BLOCK, ground), center.x, this.getY(), center.z, 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    public void playAmbientSound() {
        if (this.getTarget() == null || !this.isOnGround()) {
            this.playHere(this.getAmbientSound(), 1.0F, 1.0F);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isOnGround() ? ModSounds.BREEZE_IDLE_GROUND.get() : ModSounds.BREEZE_IDLE_AIR.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.BREEZE_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.BREEZE_DEATH.get();
    }

    @Override
    protected boolean isMovementNoisy() {
        return false;
    }

    // --- body ---------------------------------------------------------------------------------------------------

    public double getSnoutY() {
        return this.getEyeY() - 0.4D;
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntitySize dimensions) {
        return 1.3452F;
    }

    @Override
    public boolean canAttackType(EntityType<?> type) {
        return type == EntityType.PLAYER || type == EntityType.IRON_GOLEM;
    }

    @Override
    public int getMaxHeadYRot() {
        return 30;
    }

    @Override
    public int getHeadRotSpeed() {
        return 25;
    }

    @Override
    public double getFluidJumpThreshold() {
        return this.getEyeHeight();
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return source.getEntity() instanceof BreezeEntity || super.isInvulnerableTo(source);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier) {
        if (distance > 3.0F) {
            this.playSound(ModSounds.BREEZE_LAND.get(), 1.0F, 1.0F);
        }
        return false;
    }
}
