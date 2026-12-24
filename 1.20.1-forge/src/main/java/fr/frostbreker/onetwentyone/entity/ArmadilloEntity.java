package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.advancement.Progress;
import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.init.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.Locale;

/**
 * The armadillo of 1.21. It rolls up while something that frightens it is near, looks out from time to time, and rolls
 * out four seconds after the last danger.
 */
public class ArmadilloEntity extends Animal {
    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(ArmadilloEntity.class, EntityDataSerializers.INT);
    private static final int DANGER_TICKS = 80;
    private static final int DANGER_IS_NEAR = 75;
    private static final byte PEEK_EVENT = 64;

    public final AnimationState rollOutAnimation = new AnimationState();
    public final AnimationState rollUpAnimation = new AnimationState();
    public final AnimationState peekAnimation = new AnimationState();
    private long ticksInState;
    private int scuteTime;
    private int dangerTicks;
    private int panicTicks;
    private boolean peekReceived;

    public ArmadilloEntity(EntityType<? extends Animal> type, Level level) {
        super(type, level);
        this.getNavigation().setCanFloat(true);
        this.scuteTime = this.nextScuteTime();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 12.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.14D);
    }

    public static boolean checkSpawnRules(EntityType<ArmadilloEntity> type, LevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        return level.getBlockState(pos.below()).is(ModTags.ARMADILLO_SPAWNABLE_ON) && isBrightEnoughToSpawn(level, pos);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(STATE, State.IDLE.ordinal());
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new FleeHazardGoal());
        this.goalSelector.addGoal(2, new BallUpGoal());
        this.goalSelector.addGoal(3, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.25D, Ingredient.of(ModTags.ARMADILLO_FOOD), false));
        this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.25D));
        this.goalSelector.addGoal(6, new RandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    public State getState() {
        return State.values()[Mth.clamp(this.entityData.get(STATE), 0, State.values().length - 1)];
    }

    public void switchToState(State state) {
        this.entityData.set(STATE, state.ordinal());
    }

    public boolean isScared() {
        return this.getState() != State.IDLE;
    }

    public boolean shouldHideInShell() {
        return switch (this.getState()) {
            case IDLE -> false;
            case ROLLING -> this.ticksInState > 5L;
            case SCARED -> true;
            case UNROLLING -> this.ticksInState < 26L;
        };
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        if (STATE.equals(key)) {
            this.ticksInState = 0L;
        }
        super.onSyncedDataUpdated(key);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.panicTicks > 0) {
            this.panicTicks--;
        }
        if (this.dangerTicks > 0) {
            this.dangerTicks--;
        }
        if ((this.tickCount + this.getId()) % 5 == 0) {
            if (!this.canStayRolledUp()) {
                this.dangerTicks = 0;
            } else if (!this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(7.0D, 2.0D, 7.0D), this::isScaredBy).isEmpty()) {
                this.dangerTicks = DANGER_TICKS;
            }
        }
        if (this.dangerTicks == 0 && this.isScared()) {
            this.rollOut();
        }
        if (this.isAlive() && !this.isBaby() && --this.scuteTime <= 0) {
            this.playSound(ModSounds.ARMADILLO_SCUTE_DROP.get(), 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            this.spawnAtLocation(ModItems.ARMADILLO_SCUTE.get());
            this.gameEvent(GameEvent.ENTITY_PLACE);
            this.scuteTime = this.nextScuteTime();
        }
    }

    private int nextScuteTime() {
        return this.random.nextInt(6000) + 6000;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.animate();
        }
        if (this.isScared()) {
            float turn = Mth.wrapDegrees(this.yBodyRot - this.getYHeadRot());
            this.setYHeadRot(this.getYHeadRot() + turn);
        }
        this.ticksInState++;
    }

    private void animate() {
        State state = this.getState();
        if (state != State.UNROLLING) {
            this.rollOutAnimation.stop();
        } else {
            this.rollOutAnimation.startIfStopped(this.tickCount);
        }
        if (state != State.ROLLING) {
            this.rollUpAnimation.stop();
        } else {
            this.rollUpAnimation.startIfStopped(this.tickCount);
        }
        if (state != State.SCARED) {
            this.peekAnimation.stop();
            return;
        }
        if (this.peekReceived) {
            this.peekAnimation.stop();
            this.peekReceived = false;
        }
        if (this.ticksInState == 0L) {
            // The animation starts at its end: the armadillo looks out only when the server says so.
            this.peekAnimation.start(this.tickCount - State.SCARED.duration);
        } else {
            this.peekAnimation.startIfStopped(this.tickCount);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == PEEK_EVENT) {
            this.peekReceived = true;
            this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), ModSounds.ARMADILLO_PEEK.get(), this.getSoundSource(), 1.0F, 1.0F, false);
        } else {
            super.handleEntityEvent(id);
        }
    }

    public boolean isScaredBy(LivingEntity entity) {
        if (entity == this || !entity.isAlive()) {
            return false;
        }
        if (entity.getMobType() == MobType.UNDEAD || this.getLastHurtByMob() == entity) {
            return true;
        }
        return entity instanceof Player player && !player.isSpectator() && (player.isSprinting() || player.isPassenger());
    }

    public boolean canStayRolledUp() {
        return this.panicTicks == 0 && !this.isInWater() && !this.isInLava() && !this.isLeashed() && !this.isPassenger() && !this.isVehicle();
    }

    public void rollUp() {
        if (!this.isScared()) {
            this.getNavigation().stop();
            this.setXxa(0.0F);
            this.setYya(0.0F);
            this.setSpeed(0.0F);
            this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
            this.resetLove();
            this.gameEvent(GameEvent.ENTITY_INTERACT);
            this.playSound(ModSounds.ARMADILLO_ROLL.get(), this.getSoundVolume(), this.getVoicePitch());
            this.switchToState(State.ROLLING);
        }
    }

    public void rollOut() {
        if (this.isScared()) {
            this.gameEvent(GameEvent.ENTITY_INTERACT);
            this.playSound(ModSounds.ARMADILLO_UNROLL_FINISH.get(), this.getSoundVolume(), this.getVoicePitch());
            this.switchToState(State.IDLE);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return super.hurt(source, this.isScared() ? (amount - 1.0F) / 2.0F : amount);
    }

    @Override
    protected void actuallyHurt(DamageSource source, float amount) {
        super.actuallyHurt(source, amount);
        if (!this.isNoAi() && !this.isDeadOrDying()) {
            if (source.getEntity() instanceof LivingEntity) {
                this.dangerTicks = DANGER_TICKS;
                if (this.canStayRolledUp()) {
                    this.rollUp();
                }
            } else if (isHazard(source)) {
                this.rollOut();
            }
        }
    }

    /** The dangers from which rolling up does not help. */
    private static boolean isHazard(DamageSource source) {
        return source.is(DamageTypes.CACTUS) || source.is(DamageTypes.FREEZE) || source.is(DamageTypes.HOT_FLOOR) || source.is(DamageTypes.IN_FIRE)
                || source.is(DamageTypes.LAVA) || source.is(DamageTypes.LIGHTNING_BOLT) || source.is(DamageTypes.ON_FIRE);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.BRUSH) && this.brushOffScute()) {
            if (!this.level().isClientSide) {
                stack.hurtAndBreak(16, player, broken -> broken.broadcastBreakEvent(hand));
                Progress.grant(player, "adventure/brush_armadillo");
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return this.isScared() ? InteractionResult.FAIL : super.mobInteract(player, hand);
    }

    public boolean brushOffScute() {
        if (this.isBaby()) {
            return false;
        }
        if (!this.level().isClientSide) {
            this.spawnAtLocation(ModItems.ARMADILLO_SCUTE.get());
        }
        this.gameEvent(GameEvent.ENTITY_INTERACT);
        this.playSound(ModSounds.ARMADILLO_BRUSH.get(), 1.0F, 1.0F);
        return true;
    }

    @Override
    public void ageUp(int seconds, boolean forced) {
        if (this.isBaby() && forced) {
            this.playSound(ModSounds.ARMADILLO_EAT.get(), this.getSoundVolume(), this.getVoicePitch());
        }
        super.ageUp(seconds, forced);
    }

    @Override
    public void setInLove(@Nullable Player player) {
        super.setInLove(player);
        this.playSound(ModSounds.ARMADILLO_EAT.get(), this.getSoundVolume(), this.getVoicePitch());
    }

    @Override
    public boolean canFallInLove() {
        return super.canFallInLove() && !this.isScared();
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ModTags.ARMADILLO_FOOD);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
        return ModEntities.ARMADILLO.get().create(level);
    }

    @Override
    public float getScale() {
        return this.isBaby() ? 0.6F : 1.0F;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("state", this.getState().name().toLowerCase(Locale.ROOT));
        tag.putInt("scute_time", this.scuteTime);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        State saved = State.IDLE;
        for (State state : State.values()) {
            if (state.name().equalsIgnoreCase(tag.getString("state"))) {
                saved = state;
            }
        }
        this.switchToState(saved);
        if (tag.contains("scute_time")) {
            this.scuteTime = tag.getInt("scute_time");
        }
    }

    @Override
    public SoundEvent getEatingSound(ItemStack stack) {
        return ModSounds.ARMADILLO_EAT.get();
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return this.isScared() ? null : ModSounds.ARMADILLO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.ARMADILLO_DEATH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isScared() ? ModSounds.ARMADILLO_HURT_REDUCED.get() : ModSounds.ARMADILLO_HURT.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(ModSounds.ARMADILLO_STEP.get(), 0.15F, 1.0F);
    }

    @Override
    public int getMaxHeadYRot() {
        return this.isScared() ? 0 : 32;
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
                if (!ArmadilloEntity.this.isScared()) {
                    super.clientTick();
                }
            }
        };
    }

    public enum State {
        IDLE(0),
        ROLLING(10),
        SCARED(50),
        UNROLLING(30);

        private final int duration;

        State(int duration) {
            this.duration = duration;
        }
    }

    /** Runs away from fire, cactus, ice and lightning. */
    private final class FleeHazardGoal extends Goal {
        private FleeHazardGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            DamageSource last = ArmadilloEntity.this.getLastDamageSource();
            return last != null && isHazard(last);
        }

        @Override
        public boolean canContinueToUse() {
            return ArmadilloEntity.this.panicTicks > 0;
        }

        @Override
        public void start() {
            ArmadilloEntity.this.panicTicks = 100 + ArmadilloEntity.this.random.nextInt(20);
            ArmadilloEntity.this.rollOut();
            ArmadilloEntity.this.getNavigation().stop();
        }

        @Override
        public void tick() {
            if (ArmadilloEntity.this.getNavigation().isDone()) {
                Vec3 target = DefaultRandomPos.getPos(ArmadilloEntity.this, 5, 4);
                if (target != null) {
                    ArmadilloEntity.this.getNavigation().moveTo(target.x, target.y, target.z, 2.0D);
                }
            }
        }
    }

    /** Stays rolled up while the danger lasts. */
    private final class BallUpGoal extends Goal {
        private int nextPeek;
        private boolean dangerWasNear;

        private BallUpGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return ArmadilloEntity.this.dangerTicks > 0 && ArmadilloEntity.this.onGround() && ArmadilloEntity.this.canStayRolledUp();
        }

        @Override
        public boolean canContinueToUse() {
            return ArmadilloEntity.this.isScared() && ArmadilloEntity.this.canStayRolledUp();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            ArmadilloEntity.this.rollUp();
        }

        @Override
        public void stop() {
            if (!ArmadilloEntity.this.canStayRolledUp()) {
                ArmadilloEntity.this.rollOut();
            }
        }

        @Override
        public void tick() {
            ArmadilloEntity self = ArmadilloEntity.this;
            if (this.nextPeek > 0) {
                this.nextPeek--;
            }
            if (self.getState() == State.ROLLING && self.ticksInState > State.ROLLING.duration) {
                self.switchToState(State.SCARED);
                if (self.onGround()) {
                    self.playSound(ModSounds.ARMADILLO_LAND.get(), 1.0F, 1.0F);
                }
                return;
            }
            boolean near = self.dangerTicks > DANGER_IS_NEAR;
            if (near != this.dangerWasNear) {
                this.nextPeek = this.pickNextPeek();
            }
            this.dangerWasNear = near;
            if (self.getState() == State.SCARED) {
                if (this.nextPeek == 0 && self.onGround() && near) {
                    self.level().broadcastEntityEvent(self, PEEK_EVENT);
                    this.nextPeek = this.pickNextPeek();
                }
                if (self.dangerTicks < State.UNROLLING.duration) {
                    self.playSound(ModSounds.ARMADILLO_UNROLL_START.get(), 1.0F, 1.0F);
                    self.switchToState(State.UNROLLING);
                }
            } else if (self.getState() == State.UNROLLING && self.dangerTicks > State.UNROLLING.duration) {
                self.switchToState(State.SCARED);
            }
        }

        private int pickNextPeek() {
            return State.SCARED.duration + 100 + ArmadilloEntity.this.random.nextInt(301);
        }
    }
}
