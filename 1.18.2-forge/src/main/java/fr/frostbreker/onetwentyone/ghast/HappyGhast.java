package fr.frostbreker.onetwentyone.ghast;

import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.leash.LeashHolder;
import fr.frostbreker.onetwentyone.mixin.LivingEntityAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/** A gentle ghast. The little one walks the air behind players and animals, the grown one carries four players with a harness. */
public class HappyGhast extends Animal implements LeashHolder {
    public static final float BABY_SCALE = 0.2375F;
    private static final int STILL_TICKS = 10;
    private static final int LOAD_GRACE_TICKS = 60;
    private static final int FAST_HEALING = 20;
    private static final int SLOW_HEALING = 600;
    private static final int CLOUD_BOTTOM = 192;
    private static final float TURN = 0.08F;
    private static final double[][] SEATS = {{0.0D, 1.7D}, {-1.7D, 0.0D}, {0.0D, -1.7D}, {1.7D, 0.0D}};
    private static final EntityDataAccessor<Boolean> HOLDS_ROPES = SynchedEntityData.defineId(HappyGhast.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> STILL = SynchedEntityData.defineId(HappyGhast.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<ItemStack> HARNESS = SynchedEntityData.defineId(HappyGhast.class, EntityDataSerializers.ITEM_STACK);
    private int ropeTicks;
    private int stillTicks;

    public HappyGhast(EntityType<? extends HappyGhast> type, Level level) {
        super(type, level);
        this.moveControl = new GhastMoveControl(this);
        this.lookControl = new GhastLookControl();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0D).add(Attributes.FLYING_SPEED, 0.05D).add(Attributes.MOVEMENT_SPEED, 0.05D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(HOLDS_ROPES, false);
        this.entityData.define(STILL, false);
        this.entityData.define(HARNESS, ItemStack.EMPTY);
    }

    // ---- behavior ----

    @Override
    protected void registerGoals() {
        if (this.isBaby()) {
            this.goalSelector.addGoal(0, new FloatGoal(this));
            this.goalSelector.addGoal(1, new PanicGoal(this, 2.0D));
            this.goalSelector.addGoal(2, new GhastlingGoals.Tempt(this));
            this.goalSelector.addGoal(3, new GhastlingGoals.Follow(this));
            this.goalSelector.addGoal(4, new WaterAvoidingRandomFlyingGoal(this, 1.0D));
        } else {
            this.goalSelector.addGoal(3, new FloatGoal(this) {
                @Override
                public boolean canUse() {
                    return !HappyGhast.this.isHeldStill() && super.canUse();
                }
            });
            this.goalSelector.addGoal(4, new GhastFlightGoals.Tempt(this));
            this.goalSelector.addGoal(5, new GhastFlightGoals.Wander(this));
        }
    }

    @Override
    protected void ageBoundaryReached() {
        boolean baby = this.isBaby();
        this.moveControl = baby ? new FlyingMoveControl(this, 180, true) : new GhastMoveControl(this);
        this.lookControl = baby ? new LookControl(this) : new GhastLookControl();
        this.navigation = this.createNavigation(this.level);
        this.setNoGravity(false);
        if (!this.level.isClientSide) {
            if (baby) {
                this.setStillTicks(0);
            }
            this.goalSelector.removeAllGoals();
            this.registerGoals();
        }
        super.ageBoundaryReached();
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        if (!this.isBaby()) {
            return super.createNavigation(level);
        }
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level) {
            /** The game measures from the corner of a mob of this width, and would never leave the exact middle of a block. */
            @Override
            protected void followThePath() {
                if (this.mob.position().distanceToSqr(this.path.getNextEntityPos(this.mob)) < 0.01D) {
                    this.path.advance();
                }
                if (!this.path.isDone()) {
                    super.followThePath();
                }
            }
        };
        navigation.setCanOpenDoors(false);
        navigation.setCanFloat(true);
        return navigation;
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
                if (HappyGhast.this.isVehicle()) {
                    HappyGhast.this.yHeadRot = HappyGhast.this.getYRot();
                    HappyGhast.this.yBodyRot = HappyGhast.this.yHeadRot;
                }
                super.clientTick();
            }
        };
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return !level.isEmptyBlock(pos) ? 0.0F : level.isEmptyBlock(pos.below()) && !level.isEmptyBlock(pos.below(2)) ? 10.0F : 5.0F;
    }

    @Override
    protected void customServerAiStep() {
        if (!this.isLeashed() && !this.isVehicle()) {
            int radius = !this.isBaby() && !this.hasHarness() ? 64 : 32;
            if (!this.hasRestriction() || !this.getRestrictCenter().closerThan(this.blockPosition(), radius + 16) || radius != this.getRestrictRadius()) {
                this.restrictTo(this.blockPosition(), radius);
            }
        }
        super.customServerAiStep();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level.isClientSide) {
            return;
        }
        if (this.ropeTicks > 0) {
            this.ropeTicks--;
        }
        this.entityData.set(HOLDS_ROPES, this.ropeTicks > 0);
        if (this.stillTicks > 0) {
            this.setStillTicks(this.tickCount > LOAD_GRACE_TICKS ? this.stillTicks - 1 : this.stillTicks);
        }
        if (this.isPlayerOnTop()) {
            this.setStillTicks(STILL_TICKS);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level.isClientSide && this.isAlive() && this.getHealth() < this.getMaxHealth()
                && this.tickCount % (this.isInClouds() || this.isUnderRainOrSnow() ? FAST_HEALING : SLOW_HEALING) == 0) {
            this.heal(1.0F);
        }
    }

    private boolean isInClouds() {
        AABB box = this.getBoundingBox();
        return this.level.dimensionType().natural() && box.maxY >= CLOUD_BOTTOM && box.minY <= CLOUD_BOTTOM + 4;
    }

    private boolean isUnderRainOrSnow() {
        BlockPos pos = this.blockPosition();
        return this.level.isRaining() && this.level.canSeeSky(pos) && this.level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos).getY() <= pos.getY()
                && this.level.getBiome(pos).value().getPrecipitation() != Biome.Precipitation.NONE;
    }

    // ---- standing still under a player ----

    private void setStillTicks(int ticks) {
        if (this.stillTicks <= 0 && ticks > 0 && this.level instanceof ServerLevel level) {
            level.getChunkSource().broadcast(this, new ClientboundTeleportEntityPacket(this));
        }
        this.stillTicks = ticks;
        this.entityData.set(STILL, ticks > 0);
    }

    public boolean isHeldStill() {
        return this.entityData.get(STILL) || this.stillTicks > 0;
    }

    private boolean isPlayerOnTop() {
        AABB box = this.getBoundingBox();
        AABB top = new AABB(box.minX - 1.0D, box.maxY - 1.0E-5D, box.minZ - 1.0D, box.maxX + 1.0D, box.maxY + box.getYsize() / 2.0D, box.maxZ + 1.0D);
        for (Player player : this.level.players()) {
            if (!player.isSpectator() && !(player.getRootVehicle() instanceof HappyGhast) && top.contains(player.getRootVehicle().position())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return !this.isBaby() && this.isAlive() && (this.isHeldStill() || this.level.isClientSide && GhastClientHelper.isLocalPlayerAbove(this));
    }

    @Override
    public boolean canCollideWith(Entity other) {
        return other instanceof HappyGhast ghast && !ghast.isBaby() && ghast.isAlive() && ghast.isVehicle() && !this.isPassengerOfSameVehicle(ghast) || super.canCollideWith(other);
    }

    // ---- flight ----

    @Override
    public void travel(Vec3 way) {
        if (this.getControllingPassenger() instanceof Player player && this.isAlive()) {
            Vec3 input = this.getRiddenInput(player);
            this.tickRidden(player);
            if (this.isControlledByLocalInstance()) {
                this.fly(input);
            } else {
                this.calculateEntityAnimation(this, false);
                this.setDeltaMovement(Vec3.ZERO);
                this.tryCheckInsideBlocks();
            }
        } else {
            this.fly(way);
        }
    }

    private void fly(Vec3 input) {
        float speed = (float) this.getAttributeValue(Attributes.FLYING_SPEED) * 5.0F / 3.0F;
        if (this.isEffectiveAi() || this.isControlledByLocalInstance()) {
            this.moveRelative(speed, input);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(this.isInWater() ? 0.8D : this.isInLava() ? 0.5D : 0.91D));
        }
        this.calculateEntityAnimation(this, false);
    }

    /** The server would take a rider for a cheater if this vehicle had gravity. */
    @Override
    public boolean isNoGravity() {
        return !this.isBaby() || super.isNoGravity();
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean onClimbable() {
        return false;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return this.isBaby() || super.canBreatheUnderwater();
    }

    // ---- riding ----

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!this.isBaby() && !player.getItemInHand(hand).isEmpty()) {
            InteractionResult result = player.getItemInHand(hand).interactLivingEntity(player, this, hand);
            if (result.consumesAction()) {
                return result;
            }
        }
        if (this.hasHarness() && !player.isSecondaryUseActive()) {
            if (!this.level.isClientSide) {
                player.startRiding(this);
            }
            return InteractionResult.sidedSuccess(this.level.isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    protected void addPassenger(Entity passenger) {
        if (!this.isVehicle()) {
            this.playForAll(ModSounds.HAPPY_GHAST_HARNESS_GOGGLES_DOWN.get());
        }
        super.addPassenger(passenger);
        if (!this.level.isClientSide) {
            this.setStillTicks(this.isPlayerOnTop() ? Math.min(this.stillTicks, STILL_TICKS) : 0);
        }
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!this.level.isClientSide) {
            this.setStillTicks(STILL_TICKS);
        }
        if (!this.isVehicle()) {
            this.clearRestriction();
            this.playForAll(ModSounds.HAPPY_GHAST_HARNESS_GOGGLES_UP.get());
        }
    }

    private void playForAll(SoundEvent sound) {
        this.level.playSound(null, this.getX(), this.getY(), this.getZ(), sound, this.getSoundSource(), 1.0F, 1.0F);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().size() < SEATS.length;
    }

    @Override
    public void positionRider(Entity passenger) {
        int seat = this.getPassengers().indexOf(passenger);
        if (seat >= 0) {
            double[] place = SEATS[Math.min(seat, SEATS.length - 1)];
            Vec3 offset = new Vec3(place[0], 0.0D, place[1]).scale(this.getScale()).yRot(-this.yBodyRot * Mth.DEG_TO_RAD);
            passenger.setPos(this.getX() + offset.x, this.getY() + this.getBbHeight() + passenger.getMyRidingOffset() - 0.25D, this.getZ() + offset.z);
        }
    }

    @Override
    public boolean canBeControlledByRider() {
        return this.getControllingPassenger() instanceof Player;
    }

    @Nullable
    @Override
    public Entity getControllingPassenger() {
        return this.hasHarness() && !this.isHeldStill() && this.getFirstPassenger() instanceof Player player ? player : super.getControllingPassenger();
    }

    private Vec3 getRiddenInput(Player player) {
        double forward = 0.0D;
        double up = 0.0D;
        if (player.zza != 0.0F) {
            float pitch = player.getXRot() * Mth.DEG_TO_RAD;
            double way = player.zza < 0.0F ? -0.5D : 1.0D;
            forward = Mth.cos(pitch) * way;
            up = -Mth.sin(pitch) * way;
        }
        if (((LivingEntityAccessor) player).isJumping()) {
            up += 0.5D;
        }
        return new Vec3(player.xxa, up, forward).scale(3.9D * this.getAttributeValue(Attributes.FLYING_SPEED));
    }

    private void tickRidden(Player player) {
        float yaw = this.getYRot() + Mth.wrapDegrees(player.getYRot() - this.getYRot()) * TURN;
        this.setRot(yaw, player.getXRot() * 0.5F);
        this.yRotO = this.yBodyRot = this.yHeadRot = yaw;
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        return new Vec3(this.getX(), this.getBoundingBox().maxY, this.getZ());
    }

    // ---- harness and ropes ----

    public ItemStack getHarness() {
        return this.entityData.get(HARNESS);
    }

    public void setHarness(ItemStack harness) {
        this.entityData.set(HARNESS, harness);
    }

    public boolean hasHarness() {
        return !this.getHarness().isEmpty();
    }

    @Override
    protected void dropEquipment() {
        super.dropEquipment();
        if (this.hasHarness()) {
            this.spawnAtLocation(this.getHarness());
            this.setHarness(ItemStack.EMPTY);
        }
    }

    @Override
    public void holdFourRopes() {
        this.ropeTicks = 5;
    }

    public boolean holdsRopes() {
        return this.entityData.get(HOLDS_ROPES);
    }

    /** Called when a leash pulls this ghast. */
    public void stopFlight() {
        if (this.moveControl instanceof GhastMoveControl control) {
            control.halt();
        }
    }

    @Override
    public Vec3 getLeashOffset() {
        return Vec3.ZERO;
    }

    // ---- the rest ----

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ChaseTheSkies.GHAST_FOOD);
    }

    @Override
    public boolean canFallInLove() {
        return false;
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
        return ChaseTheSkies.HAPPY_GHAST.get().create(level);
    }

    @Override
    public float getScale() {
        return this.isBaby() ? BABY_SCALE : 1.0F;
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return dimensions.height * 0.65F;
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 1;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }

    @Override
    public float getVoicePitch() {
        return 1.0F;
    }

    @Override
    public SoundSource getSoundSource() {
        return SoundSource.NEUTRAL;
    }

    @Override
    public int getAmbientSoundInterval() {
        return super.getAmbientSoundInterval() * (this.isVehicle() ? 6 : 1);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isBaby() ? ModSounds.GHASTLING_AMBIENT.get() : ModSounds.HAPPY_GHAST_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.GHASTLING_HURT.get() : ModSounds.HAPPY_GHAST_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return this.isBaby() ? ModSounds.GHASTLING_DEATH.get() : ModSounds.HAPPY_GHAST_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 1.0F : 4.0F;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("still_timeout", this.stillTicks);
        if (this.hasHarness()) {
            tag.put("body_armor_item", this.getHarness().save(new CompoundTag()));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setHarness(ItemStack.of(tag.getCompound("body_armor_item")));
        this.setStillTicks(tag.getInt("still_timeout"));
    }

    /** Looks where it flies, and turns to the nearest quarter while a player stands on it. */
    private final class GhastLookControl extends LookControl {
        private GhastLookControl() {
            super(HappyGhast.this);
        }

        @Override
        public void tick() {
            HappyGhast ghast = HappyGhast.this;
            if (ghast.isHeldStill()) {
                ghast.setYRot(Math.round(ghast.getYRot() / 90.0F) * 90.0F);
                ghast.setYHeadRot(ghast.getYRot());
            } else if (this.lookAtCooldown > 0) {
                this.lookAtCooldown--;
                this.face(this.wantedX - ghast.getX(), this.wantedZ - ghast.getZ());
                ghast.yHeadRot = ghast.yBodyRot;
            } else {
                this.face(ghast.getDeltaMovement().x, ghast.getDeltaMovement().z);
            }
        }

        private void face(double x, double z) {
            HappyGhast.this.setYRot(-((float) Mth.atan2(x, z)) * Mth.RAD_TO_DEG);
            HappyGhast.this.yBodyRot = HappyGhast.this.getYRot();
        }
    }
}
