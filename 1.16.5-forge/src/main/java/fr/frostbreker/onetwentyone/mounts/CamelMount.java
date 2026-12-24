package fr.frostbreker.onetwentyone.mounts;

import fr.frostbreker.onetwentyone.entity.AnimationState;
import fr.frostbreker.onetwentyone.mounts.IdleGoal;
import fr.frostbreker.onetwentyone.mounts.PanicAwhileGoal;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.controller.BodyController;
import net.minecraft.entity.ai.controller.MovementController;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.horse.AbstractHorseEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.potion.Effects;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.UUID;

/** What every camel does: it carries two riders, sits down and stands up, and dashes forward instead of jumping. */
public abstract class CamelMount extends AbstractHorseEntity {
    public static final int DASH_COOLDOWN = 55;
    private static final int SIT_DOWN_TICKS = 40;
    private static final int STAND_UP_TICKS = 52;
    private static final float SITTING_HEIGHT_DIFFERENCE = 1.43F;
    private static final UUID SPRINT_ID = UUID.fromString("5b0f3a2e-6c1d-4a49-9a3d-7f1f2b7c0c11");
    private static final DataParameter<Boolean> DATA_DASHING = EntityDataManager.defineId(CamelMount.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> DATA_SITTING = EntityDataManager.defineId(CamelMount.class, DataSerializers.BOOLEAN);
    /** The game time of the last change of pose, as an int: only differences count. */
    private static final DataParameter<Integer> DATA_POSE_CHANGE_TICK = EntityDataManager.defineId(CamelMount.class, DataSerializers.INT);

    public final AnimationState sitAnimationState = new AnimationState();
    public final AnimationState sitPoseAnimationState = new AnimationState();
    public final AnimationState sitUpAnimationState = new AnimationState();
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState dashAnimationState = new AnimationState();
    private int dashCooldown;
    protected boolean steeredByMob;
    private int idleAnimationTimeout;
    private PanicAwhileGoal panicGoal;

    protected CamelMount(EntityType<? extends AbstractHorseEntity> type, World level) {
        super(type, level);
        this.maxUpStep = 1.5F;
        this.moveControl = new CamelMoveControl();
        this.getNavigation().setCanFloat(true);
        this.setPathfindingMalus(PathNodeType.FENCE, 0.0F);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return createBaseHorseAttributes()
                .add(Attributes.MAX_HEALTH, 32.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.09D)
                .add(Attributes.JUMP_STRENGTH, 0.42D);
    }

    @Override
    protected void registerGoals() {
        this.panicGoal = new PanicAwhileGoal(this, 4.0D) {
            @Override
            public void start() {
                CamelMount.this.standUpInstantly();
                super.start();
            }
        };
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, this.panicGoal);
        this.goalSelector.addGoal(3, new TemptGoal(this, 2.5D, this.temptingFood(), false));
        this.goalSelector.addGoal(5, new CamelIdleGoal());
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_DASHING, false);
        this.entityData.define(DATA_SITTING, false);
        this.entityData.define(DATA_POSE_CHANGE_TICK, 0);
    }

    @Override
    public void onSyncedDataUpdated(DataParameter<?> key) {
        if (DATA_SITTING.equals(key)) {
            this.refreshDimensions();
        } else if (DATA_DASHING.equals(key) && !this.firstTick && this.dashCooldown == 0) {
            this.dashCooldown = DASH_COOLDOWN;
        }
        super.onSyncedDataUpdated(key);
    }

    @Nullable
    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld level, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data, @Nullable CompoundNBT tag) {
        this.setPoseChange(false, STAND_UP_TICKS + 1);
        return super.finalizeSpawn(level, difficulty, reason, data, tag);
    }

    @Override
    protected void randomizeAttributes() {
    }

    // --- sitting and standing ---

    private int gameTime() {
        return (int) this.level.getGameTime();
    }

    private void setPoseChange(boolean sitting, int ticksAgo) {
        this.entityData.set(DATA_SITTING, sitting);
        this.entityData.set(DATA_POSE_CHANGE_TICK, this.gameTime() - ticksAgo);
    }

    /** Ticks since the camel began to sit down or to stand up. */
    public int getPoseTime() {
        return this.gameTime() - this.entityData.get(DATA_POSE_CHANGE_TICK);
    }

    public boolean isCamelSitting() {
        return this.entityData.get(DATA_SITTING);
    }

    /** The client may receive a pose that begins in its future: the camel still shows the pose before. */
    public boolean isCamelVisuallySitting() {
        return this.getPoseTime() < 0 != this.isCamelSitting();
    }

    public boolean isInPoseTransition() {
        return this.getPoseTime() < (this.isCamelSitting() ? SIT_DOWN_TICKS : STAND_UP_TICKS);
    }

    /** A camel that sits, or that changes its pose, does not walk. */
    public boolean refuseToMove() {
        return this.isCamelSitting() || this.isInPoseTransition();
    }

    public void sitDown() {
        if (!this.isCamelSitting()) {
            this.playSound(this.sitSound(), 1.0F, 1.0F);
            this.setPoseChange(true, 0);
        }
    }

    public void standUp() {
        if (this.isCamelSitting()) {
            this.playSound(this.standSound(), 1.0F, 1.0F);
            this.setPoseChange(false, 0);
        }
    }

    public void standUpInstantly() {
        this.setPoseChange(false, STAND_UP_TICKS + 1);
    }

    @Override
    public EntitySize getDimensions(Pose pose) {
        EntitySize size = super.getDimensions(pose);
        return this.isCamelSitting() ? EntitySize.scalable(size.width, size.height - SITTING_HEIGHT_DIFFERENCE * this.getScale()) : size;
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntitySize size) {
        return size.height - 0.1F;
    }

    @Override
    protected void actuallyHurt(DamageSource source, float amount) {
        this.standUpInstantly();
        super.actuallyHurt(source, amount);
    }

    @Override
    protected void onLeashDistance(float distance) {
        if (distance > 6.0F && this.isCamelSitting() && !this.isInPoseTransition()) {
            this.standUp();
        }
    }

    // --- tick ---

    @Override
    public void tick() {
        super.tick();
        if (this.isDashing() && this.dashCooldown < 50 && (this.isOnGround() || this.isInWater() || this.isPassenger())) {
            this.setDashing(false);
        }
        if (this.dashCooldown > 0 && --this.dashCooldown == 0) {
            this.level.playSound(null, this.blockPosition(), this.dashReadySound(), SoundCategory.NEUTRAL, 1.0F, 1.0F);
        }
        if (this.level.isClientSide) {
            this.updateAnimations();
        }
        if (this.refuseToMove()) {
            this.keepHeadInFront(30.0F);
        }
        if (this.isCamelSitting() && this.isInWater()) {
            this.standUpInstantly();
        }
    }

    private void keepHeadInFront(float maxAngle) {
        float angle = MathHelper.wrapDegrees(this.yBodyRot - this.getYHeadRot());
        this.setYHeadRot(this.getYHeadRot() + angle - MathHelper.clamp(angle, -maxAngle, maxAngle));
    }

    private void updateAnimations() {
        if (this.idleAnimationTimeout <= 0) {
            this.idleAnimationTimeout = this.random.nextInt(40) + 80;
            this.idleAnimationState.start(this.tickCount);
        } else {
            this.idleAnimationTimeout--;
        }
        boolean sitting = this.isCamelVisuallySitting();
        boolean sittingDown = this.isCamelSitting() && this.getPoseTime() >= 0 && this.getPoseTime() < SIT_DOWN_TICKS;
        this.animateWhen(this.sitAnimationState, sitting && sittingDown);
        this.animateWhen(this.sitPoseAnimationState, sitting && !sittingDown);
        this.animateWhen(this.sitUpAnimationState, !sitting && this.isInPoseTransition() && this.getPoseTime() >= 0);
        this.animateWhen(this.dashAnimationState, !sitting && this.isDashing());
    }

    private void animateWhen(AnimationState animation, boolean active) {
        if (active) {
            animation.startIfStopped(this.tickCount);
        } else {
            animation.stop();
        }
    }

    @Override
    public void calculateEntityAnimation(LivingEntity entity, boolean flying) {
        this.animationSpeedOld = this.animationSpeed;
        double x = this.getX() - this.xo;
        double z = this.getZ() - this.zo;
        float speed = this.isCamelSitting() || this.dashAnimationState.isStarted() ? 0.0F : Math.min((float) Math.sqrt(x * x + z * z) * 6.0F, 1.0F);
        this.animationSpeed += (speed - this.animationSpeed) * 0.2F;
        this.animationPosition += this.animationSpeed;
    }

    // --- riding ---

    @Nullable
    @Override
    public Entity getControllingPassenger() {
        return this.steeredByMob ? null : super.getControllingPassenger();
    }

    @Override
    public void travel(Vector3d input) {
        Entity rider = this.getControllingPassenger();
        if (!(rider instanceof PlayerEntity) || !this.isSaddled()) {
            if (this.refuseToMove() && this.isOnGround()) {
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.0D, 1.0D, 0.0D));
                input = input.multiply(0.0D, 1.0D, 0.0D);
            }
            // The horse of this version only listens to the keys of its rider. A mob steers the camel with the path of the camel instead.
            this.steeredByMob = rider instanceof MobEntity;
            super.travel(input);
            this.steeredByMob = false;
            return;
        }
        this.updateSprint((LivingEntity) rider);
        if (this.playerJumpPendingScale > 0.0F && this.isOnGround()) {
            this.dash(this.playerJumpPendingScale);
        }
        this.playerJumpPendingScale = 0.0F;
        if (!this.refuseToMove()) {
            super.travel(input);
            return;
        }
        // The horse turns and walks where its rider looks. A camel that refuses to move keeps its direction.
        LivingEntity living = (LivingEntity) rider;
        if (living.zza > 0.0F && this.isCamelSitting() && !this.isInPoseTransition()) {
            this.standUp();
        }
        float forward = living.zza;
        float side = living.xxa;
        float yaw = living.yRot;
        float pitch = living.xRot;
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.0D, 1.0D, 0.0D));
        living.zza = 0.0F;
        living.xxa = 0.0F;
        living.yRot = this.yRot;
        living.xRot = this.xRot * 2.0F;
        float head = this.getYHeadRot();
        super.travel(input);
        this.setYHeadRot(head);
        living.zza = forward;
        living.xxa = side;
        living.yRot = yaw;
        living.xRot = pitch;
    }

    /** A ridden camel gets +0.1 speed while its rider sprints, except after a dash. */
    private void updateSprint(LivingEntity rider) {
        ModifiableAttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }
        boolean sprint = rider instanceof PlayerEntity && rider.isSprinting() && this.dashCooldown == 0;
        if (sprint == (speed.getModifier(SPRINT_ID) != null)) {
            return;
        }
        if (sprint) {
            speed.addTransientModifier(new AttributeModifier(SPRINT_ID, "Camel sprint", 0.1D, AttributeModifier.Operation.ADDITION));
        } else {
            speed.removeModifier(SPRINT_ID);
        }
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        ModifiableAttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && speed.getModifier(SPRINT_ID) != null) {
            speed.removeModifier(SPRINT_ID);
        }
    }

    private void dash(float power) {
        ModifiableAttributeInstance attribute = this.getAttribute(Attributes.MOVEMENT_SPEED);
        attribute.removeModifier(SPRINT_ID);
        double speed = attribute.getValue();
        double jump = this.getCustomJump() * this.getBlockJumpFactor() + (this.hasEffect(Effects.JUMP) ? 0.1D * (this.getEffect(Effects.JUMP).getAmplifier() + 1) : 0.0D);
        Vector3d forward = this.getLookAngle().multiply(1.0D, 0.0D, 1.0D).normalize()
                .scale(22.2222F * power * speed * this.getBlockSpeedFactor());
        this.setDeltaMovement(this.getDeltaMovement().add(forward.x, 1.4285F * power * jump, forward.z));
        this.dashCooldown = DASH_COOLDOWN;
        this.setDashing(true);
        this.hasImpulse = true;
    }

    public boolean isDashing() {
        return this.entityData.get(DATA_DASHING);
    }

    private void setDashing(boolean dashing) {
        this.entityData.set(DATA_DASHING, dashing);
    }

    public int getDashCooldown() {
        return this.dashCooldown;
    }

    @Override
    public boolean canJump() {
        return !this.refuseToMove() && this.dashCooldown <= 0 && super.canJump();
    }

    @Override
    public void onPlayerJump(int power) {
        if (this.isSaddled() && this.dashCooldown <= 0 && this.isOnGround()) {
            this.playerJumpPendingScale = power >= 90 ? 1.0F : 0.4F + 0.4F * Math.max(0, power) / 90.0F;
        }
    }

    @Override
    public void handleStartJump(int power) {
        if (this.dashCooldown > 0) {
            return;
        }
        this.playSound(this.dashSound(), 1.0F, 1.0F);
        this.setDashing(true);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().size() < 2;
    }

    @Override
    public void positionRider(Entity passenger) {
        int seat = this.getPassengers().indexOf(passenger);
        if (seat < 0) {
            return;
        }
        float front = 0.5F;
        if (this.getPassengers().size() > 1) {
            front = seat == 0 ? 0.5F : -0.7F;
            if (passenger instanceof AnimalEntity) {
                front += 0.2F;
            }
        }
        Vector3d offset = new Vector3d(0.0D, 0.0D, front).yRot(-this.yBodyRot * Later.DEG_TO_RAD);
        passenger.setPos(this.getX() + offset.x, this.getY() + this.getSeatHeight(seat == 0, 0.0F) + passenger.getMyRidingOffset(), this.getZ() + offset.z);
        this.clampRotation(passenger);
    }

    @Override
    public double getPassengersRidingOffset() {
        return this.getDimensions(this.getPose()).height - (this.isBaby() ? 0.35F : 0.6F);
    }

    /** The front of a camel that sits down goes down before its back. It stands up in the reverse order. */
    private double getSeatHeight(boolean front, float partialTick) {
        double height = this.getPassengersRidingOffset();
        float whole = this.getScale() * SITTING_HEIGHT_DIFFERENCE;
        float down = whole - this.getScale() * 0.2F;
        float rest = whole - down;
        boolean sitting = this.isCamelSitting();
        if (!this.isInPoseTransition()) {
            return sitting ? height + rest : height;
        }
        int total = sitting ? SIT_DOWN_TICKS : STAND_UP_TICKS;
        int half = sitting ? 28 : front ? 24 : 32;
        float part = sitting ? (front ? 0.5F : 0.1F) : (front ? 0.6F : 0.35F);
        float time = MathHelper.clamp(this.getPoseTime() + partialTick, 0.0F, total);
        boolean firstHalf = time < half;
        float progress = firstHalf ? time / half : (time - half) / (total - half);
        float middle = whole - part * down;
        if (sitting) {
            return height + MathHelper.lerp(progress, firstHalf ? whole : middle, firstHalf ? middle : rest);
        }
        return height + MathHelper.lerp(progress, firstHalf ? rest - whole : rest - middle, firstHalf ? rest - middle : 0.0F);
    }

    @Override
    public void onPassengerTurned(Entity passenger) {
        if (this.getControllingPassenger() != passenger) {
            this.clampRotation(passenger);
        }
    }

    private void clampRotation(Entity passenger) {
        passenger.setYBodyRot(this.yRot);
        float yaw = passenger.yRot;
        float angle = MathHelper.wrapDegrees(yaw - this.yRot);
        float allowed = MathHelper.clamp(angle, -160.0F, 160.0F);
        passenger.yRotO += allowed - angle;
        passenger.yRot = yaw + allowed - angle;
        passenger.setYHeadRot(yaw + allowed - angle);
    }

    @Override
    public Vector3d getLeashOffset() {
        return new Vector3d(0.0D, this.getSeatHeight(true, 0.0F) - 0.2F * this.getScale(), this.getBbWidth() * 0.56F);
    }

    @Override
    public int getMaxHeadYRot() {
        return 30;
    }

    // --- an animal like the others ---

    @Override
    public boolean isTamed() {
        return true;
    }

    @Override
    public ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isSecondaryUseActive() && !this.isBaby()) {
            if (!this.level.isClientSide) {
                player.openHorseInventory(this, this.inventory);
            }
            return ActionResultType.sidedSuccess(this.level.isClientSide);
        }
        ActionResultType result = stack.interactLivingEntity(player, this, hand);
        if (result.consumesAction()) {
            return result;
        }
        if (this.isFood(stack)) {
            return this.fedFood(player, stack);
        }
        if (this.getPassengers().size() < 2 && !this.isBaby()) {
            this.doPlayerRide(player);
        }
        return ActionResultType.sidedSuccess(this.level.isClientSide);
    }

    @Override
    protected boolean handleEating(PlayerEntity player, ItemStack stack) {
        if (!this.isFood(stack)) {
            return false;
        }
        boolean hurt = this.getHealth() < this.getMaxHealth();
        if (hurt) {
            this.heal(2.0F);
        }
        boolean ready = this.getAge() == 0 && this.canFallInLove();
        if (ready) {
            this.setInLove(player);
        }
        if (this.isBaby()) {
            this.level.addParticle(ParticleTypes.HAPPY_VILLAGER, this.getRandomX(1.0D), this.getRandomY() + 0.5D, this.getRandomZ(1.0D), 0.0D, 0.0D, 0.0D);
            if (!this.level.isClientSide) {
                this.ageUp(10);
            }
        }
        if (!hurt && !ready && !this.isBaby()) {
            return false;
        }
        if (!this.isSilent()) {
            this.level.playSound(null, this.getX(), this.getY(), this.getZ(), this.getEatingSound(), this.getSoundSource(), 1.0F,
                    1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F);
        }
        return true;
    }

    @Override
    public void equipSaddle(@Nullable SoundCategory source) {
        super.equipSaddle(null);
        if (source != null) {
            this.level.playSound(null, this, this.getSaddleSoundEvent(), source, 0.5F, 1.0F);
        }
    }

    @Override
    public void containerChanged(IInventory container) {
        boolean saddled = this.isSaddled();
        this.updateContainerEquipment();
        if (this.tickCount > 20 && !saddled && this.isSaddled()) {
            this.playSound(this.getSaddleSoundEvent(), 0.5F, 1.0F);
        }
    }

    protected abstract Ingredient temptingFood();

    @Override
    protected abstract SoundEvent getEatingSound();

    protected abstract SoundEvent getSaddleSoundEvent();

    protected abstract SoundEvent sitSound();

    protected abstract SoundEvent standSound();

    protected abstract SoundEvent dashSound();

    protected abstract SoundEvent dashReadySound();

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("CamelSitting", this.isCamelSitting());
        tag.putInt("PoseTime", Math.max(0, this.getPoseTime()));
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        this.setPoseChange(tag.getBoolean("CamelSitting"), tag.contains("PoseTime") ? tag.getInt("PoseTime") : STAND_UP_TICKS + 1);
    }

    @Override
    protected BodyController createBodyControl() {
        return new BodyController(this) {
            @Override
            public void clientTick() {
                if (!CamelMount.this.refuseToMove()) {
                    super.clientTick();
                }
            }
        };
    }

    /** A sitting camel that wants to go somewhere stands up first. */
    private final class CamelMoveControl extends MovementController {
        private CamelMoveControl() {
            super(CamelMount.this);
        }

        @Override
        public void tick() {
            if (this.operation == MovementController.Action.MOVE_TO && !CamelMount.this.isLeashed() && CamelMount.this.isCamelSitting()
                    && !CamelMount.this.isInPoseTransition()) {
                CamelMount.this.standUp();
            }
            super.tick();
        }
    }

    /** Walks around, looks around, and changes its pose at most every 20 seconds. */
    private final class CamelIdleGoal extends IdleGoal {
        private CamelIdleGoal() {
            super(CamelMount.this, 2.0D);
            this.addStroll(1).addWalkToLookTarget(1).addNothing(1, 30, 60).addLookAtPlayer(1).addLookAround(1);
            this.add(1, new Activity(0, 0) {
                @Override
                public boolean start() {
                    CamelMount camel = CamelMount.this;
                    if (CamelIdleGoal.this.isWalking() || camel.isInWater() || camel.getPoseTime() < 400 || camel.isLeashed()
                            || !camel.isOnGround() || camel.isVehicle()) {
                        return false;
                    }
                    if (camel.isCamelSitting()) {
                        camel.standUp();
                    } else {
                        camel.sitDown();
                    }
                    return true;
                }
            });
        }

        @Override
        protected boolean canWalk() {
            return !CamelMount.this.refuseToMove();
        }
    }
}
