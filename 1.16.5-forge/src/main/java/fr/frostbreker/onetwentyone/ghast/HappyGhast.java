package fr.frostbreker.onetwentyone.ghast;

import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.leash.LeashHolder;
import fr.frostbreker.onetwentyone.mixin.GoalSelectorAccessor;
import fr.frostbreker.onetwentyone.mixin.LivingEntityAccessor;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockState;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.controller.BodyController;
import net.minecraft.entity.ai.controller.FlyingMovementController;
import net.minecraft.entity.ai.controller.LookController;
import net.minecraft.entity.ai.goal.PanicGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.play.server.SEntityTeleportPacket;
import net.minecraft.pathfinding.FlyingPathNavigator;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.ArrayList;

/** A gentle ghast. The little one walks the air behind players and animals, the grown one carries four players with a harness. */
public class HappyGhast extends AnimalEntity implements LeashHolder {
    public static final float BABY_SCALE = 0.2375F;
    private static final int STILL_TICKS = 10;
    private static final int LOAD_GRACE_TICKS = 60;
    private static final int FAST_HEALING = 20;
    private static final int SLOW_HEALING = 600;
    private static final int CLOUD_BOTTOM = 192;
    private static final float TURN = 0.08F;
    private static final double[][] SEATS = {{0.0D, 1.7D}, {-1.7D, 0.0D}, {0.0D, -1.7D}, {1.7D, 0.0D}};
    private static final DataParameter<Boolean> HOLDS_ROPES = EntityDataManager.defineId(HappyGhast.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> STILL = EntityDataManager.defineId(HappyGhast.class, DataSerializers.BOOLEAN);
    private static final DataParameter<ItemStack> HARNESS = EntityDataManager.defineId(HappyGhast.class, DataSerializers.ITEM_STACK);
    private int ropeTicks;
    private int stillTicks;

    public HappyGhast(EntityType<? extends HappyGhast> type, World level) {
        super(type, level);
        this.moveControl = new GhastMoveControl(this);
        this.lookControl = new GhastLookControl();
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MobEntity.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0D).add(Attributes.FLYING_SPEED, 0.05D).add(Attributes.MOVEMENT_SPEED, 0.05D)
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
            this.goalSelector.addGoal(0, new SwimGoal(this));
            this.goalSelector.addGoal(1, new PanicGoal(this, 2.0D));
            this.goalSelector.addGoal(2, new GhastlingGoals.Tempt(this));
            this.goalSelector.addGoal(3, new GhastlingGoals.Follow(this));
            this.goalSelector.addGoal(4, new WaterAvoidingRandomFlyingGoal(this, 1.0D));
        } else {
            this.goalSelector.addGoal(3, new SwimGoal(this) {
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
        this.moveControl = baby ? new FlyingMovementController(this, 180, true) : new GhastMoveControl(this);
        this.lookControl = baby ? new LookController(this) : new GhastLookControl();
        this.navigation = this.createNavigation(this.level);
        this.setNoGravity(false);
        if (!this.level.isClientSide) {
            if (baby) {
                this.setStillTicks(0);
            }
            new ArrayList<>(((GoalSelectorAccessor) this.goalSelector).onetwentyone$getGoals()).forEach(goal -> this.goalSelector.removeGoal(goal.getGoal()));
            this.registerGoals();
        }
        super.ageBoundaryReached();
    }

    @Override
    protected PathNavigator createNavigation(World level) {
        if (!this.isBaby()) {
            return super.createNavigation(level);
        }
        FlyingPathNavigator navigation = new FlyingPathNavigator(this, level) {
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
    protected BodyController createBodyControl() {
        return new BodyController(this) {
            @Override
            public void clientTick() {
                if (HappyGhast.this.isVehicle()) {
                    HappyGhast.this.yHeadRot = HappyGhast.this.yRot;
                    HappyGhast.this.yBodyRot = HappyGhast.this.yHeadRot;
                }
                super.clientTick();
            }
        };
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, IWorldReader level) {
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
        AxisAlignedBB box = this.getBoundingBox();
        return this.level.dimensionType().natural() && box.maxY >= CLOUD_BOTTOM && box.minY <= CLOUD_BOTTOM + 4;
    }

    private boolean isUnderRainOrSnow() {
        BlockPos pos = this.blockPosition();
        return this.level.isRaining() && this.level.canSeeSky(pos) && this.level.getHeightmapPos(Heightmap.Type.MOTION_BLOCKING, pos).getY() <= pos.getY()
                && this.level.getBiome(pos).getPrecipitation() != Biome.RainType.NONE;
    }

    // ---- standing still under a player ----

    private void setStillTicks(int ticks) {
        if (this.stillTicks <= 0 && ticks > 0 && this.level instanceof ServerWorld level) {
            level.getChunkSource().broadcast(this, new SEntityTeleportPacket(this));
        }
        this.stillTicks = ticks;
        this.entityData.set(STILL, ticks > 0);
    }

    public boolean isHeldStill() {
        return this.entityData.get(STILL) || this.stillTicks > 0;
    }

    private boolean isPlayerOnTop() {
        AxisAlignedBB box = this.getBoundingBox();
        AxisAlignedBB top = new AxisAlignedBB(box.minX - 1.0D, box.maxY - 1.0E-5D, box.minZ - 1.0D, box.maxX + 1.0D, box.maxY + box.getYsize() / 2.0D, box.maxZ + 1.0D);
        for (PlayerEntity player : this.level.players()) {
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
    public void travel(Vector3d way) {
        if (this.getControllingPassenger() instanceof PlayerEntity player && this.isAlive()) {
            Vector3d input = this.getRiddenInput(player);
            this.tickRidden(player);
            if (this.isControlledByLocalInstance()) {
                this.fly(input);
            } else {
                this.calculateEntityAnimation(this, false);
                this.setDeltaMovement(Vector3d.ZERO);
                this.checkInsideBlocks();
            }
        } else {
            this.fly(way);
        }
    }

    private void fly(Vector3d input) {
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
    public boolean causeFallDamage(float distance, float multiplier) {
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
    public ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        if (!this.isBaby() && !player.getItemInHand(hand).isEmpty()) {
            ActionResultType result = player.getItemInHand(hand).interactLivingEntity(player, this, hand);
            if (result.consumesAction()) {
                return result;
            }
        }
        if (this.hasHarness() && !player.isSecondaryUseActive()) {
            if (!this.level.isClientSide) {
                player.startRiding(this);
            }
            return ActionResultType.sidedSuccess(this.level.isClientSide);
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
            Later.clearRestriction(this);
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
            Vector3d offset = new Vector3d(place[0], 0.0D, place[1]).scale(this.getScale()).yRot(-this.yBodyRot * Later.DEG_TO_RAD);
            passenger.setPos(this.getX() + offset.x, this.getY() + this.getBbHeight() + passenger.getMyRidingOffset() - 0.25D, this.getZ() + offset.z);
        }
    }

    @Override
    public boolean canBeControlledByRider() {
        return this.getControllingPassenger() instanceof PlayerEntity;
    }

    @Nullable
    @Override
    public Entity getControllingPassenger() {
        return this.hasHarness() && !this.isHeldStill() && Later.firstPassenger(this) instanceof PlayerEntity player ? player : super.getControllingPassenger();
    }

    private Vector3d getRiddenInput(PlayerEntity player) {
        double forward = 0.0D;
        double up = 0.0D;
        if (player.zza != 0.0F) {
            float pitch = player.xRot * Later.DEG_TO_RAD;
            double way = player.zza < 0.0F ? -0.5D : 1.0D;
            forward = MathHelper.cos(pitch) * way;
            up = -MathHelper.sin(pitch) * way;
        }
        if (((LivingEntityAccessor) player).isJumping()) {
            up += 0.5D;
        }
        return new Vector3d(player.xxa, up, forward).scale(3.9D * this.getAttributeValue(Attributes.FLYING_SPEED));
    }

    private void tickRidden(PlayerEntity player) {
        float yaw = this.yRot + MathHelper.wrapDegrees(player.yRot - this.yRot) * TURN;
        this.setRot(yaw, player.xRot * 0.5F);
        this.yRotO = this.yBodyRot = this.yHeadRot = yaw;
    }

    @Override
    public Vector3d getDismountLocationForPassenger(LivingEntity passenger) {
        return new Vector3d(this.getX(), this.getBoundingBox().maxY, this.getZ());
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
    public Vector3d getLeashOffset() {
        return Vector3d.ZERO;
    }

    // ---- the rest ----

    @Override
    public boolean isFood(ItemStack stack) {
        return Later.is(stack, ChaseTheSkies.GHAST_FOOD);
    }

    @Override
    public boolean canFallInLove() {
        return false;
    }

    @Nullable
    @Override
    public AgeableEntity getBreedOffspring(ServerWorld level, AgeableEntity other) {
        return ChaseTheSkies.HAPPY_GHAST.get().create(level);
    }

    @Override
    public float getScale() {
        return this.isBaby() ? BABY_SCALE : 1.0F;
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntitySize dimensions) {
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
    public SoundCategory getSoundSource() {
        return SoundCategory.NEUTRAL;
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
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("still_timeout", this.stillTicks);
        if (this.hasHarness()) {
            tag.put("body_armor_item", this.getHarness().save(new CompoundNBT()));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        this.setHarness(ItemStack.of(tag.getCompound("body_armor_item")));
        this.setStillTicks(tag.getInt("still_timeout"));
    }

    /** Looks where it flies, and turns to the nearest quarter while a player stands on it. */
    private final class GhastLookControl extends LookController {
        private GhastLookControl() {
            super(HappyGhast.this);
        }

        @Override
        public void tick() {
            HappyGhast ghast = HappyGhast.this;
            if (ghast.isHeldStill()) {
                ghast.yRot = Math.round(ghast.yRot / 90.0F) * 90.0F;
                ghast.setYHeadRot(ghast.yRot);
            } else if (this.hasWanted) {
                this.hasWanted = false;
                this.face(this.wantedX - ghast.getX(), this.wantedZ - ghast.getZ());
                ghast.yHeadRot = ghast.yBodyRot;
            } else {
                this.face(ghast.getDeltaMovement().x, ghast.getDeltaMovement().z);
            }
        }

        private void face(double x, double z) {
            HappyGhast.this.yRot = -((float) MathHelper.atan2(x, z)) * Later.RAD_TO_DEG;
            HappyGhast.this.yBodyRot = HappyGhast.this.yRot;
        }
    }
}
