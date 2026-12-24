package fr.frostbreker.onetwentyone.garden;

import com.mojang.serialization.Dynamic;
import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.JumpControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;

/** The creaking: it walks only when nobody looks at it, and only the death of its heart ends it. */
public class Creaking extends Monster {
    public static final int ORANGE = 16545810;
    public static final int GRAY = 6250335;
    private static final byte ATTACK_EVENT = 4;
    private static final byte INVULNERABLE_EVENT = 66;
    private static final int ATTACK_TICKS = 15;
    private static final int INVULNERABLE_TICKS = 8;
    private static final int DEATH_TICKS = 45;
    private static final int STUCK_LIMIT = 4;
    private static final EntityDataAccessor<Boolean> CAN_MOVE = SynchedEntityData.defineId(Creaking.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> ACTIVE = SynchedEntityData.defineId(Creaking.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> TEARING_DOWN = SynchedEntityData.defineId(Creaking.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Optional<BlockPos>> HOME = SynchedEntityData.defineId(Creaking.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);

    public final AnimationState attackAnimation = new AnimationState();
    public final AnimationState invulnerableAnimation = new AnimationState();
    public final AnimationState deathAnimation = new AnimationState();
    private int attackTicks;
    private int invulnerableTicks;
    private boolean eyesGlowing;
    private int nextFlicker;
    private int stuckTicks;

    public Creaking(EntityType<? extends Creaking> type, Level level) {
        super(type, level);
        this.lookControl = new LookControl(this) {
            @Override
            public void tick() {
                if (Creaking.this.canMove()) {
                    super.tick();
                }
            }
        };
        this.moveControl = new MoveControl(this) {
            @Override
            public void tick() {
                if (Creaking.this.canMove()) {
                    super.tick();
                }
            }
        };
        this.jumpControl = new JumpControl(this) {
            @Override
            public void tick() {
                if (Creaking.this.canMove()) {
                    super.tick();
                } else {
                    Creaking.this.setJumping(false);
                }
            }
        };
        this.getNavigation().setCanFloat(true);
        this.maxUpStep = (1.0625F);
        this.xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.4D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(CAN_MOVE, true);
        this.entityData.define(ACTIVE, false);
        this.entityData.define(TEARING_DOWN, false);
        this.entityData.define(HOME, Optional.empty());
    }

    // --- heart --------------------------------------------------------------------------------------------------

    /** Makes the creaking belong to a heart: it stays near it and nothing else can kill it. */
    public void bindTo(BlockPos heart) {
        this.entityData.set(HOME, Optional.of(heart));
        this.setPathfindingMalus(BlockPathTypes.DAMAGE_OTHER, 8.0F);
        this.setPathfindingMalus(BlockPathTypes.POWDER_SNOW, 8.0F);
        this.setPathfindingMalus(BlockPathTypes.LAVA, 8.0F);
        this.setPathfindingMalus(BlockPathTypes.DAMAGE_FIRE, 0.0F);
        this.setPathfindingMalus(BlockPathTypes.DANGER_FIRE, 0.0F);
    }

    @Nullable
    public BlockPos getHome() {
        return this.entityData.get(HOME).orElse(null);
    }

    public boolean isHeartBound() {
        return this.getHome() != null;
    }

    @Nullable
    private CreakingHeartBlockEntity getHeart() {
        BlockPos home = this.getHome();
        return home != null && this.level.getBlockEntity(home) instanceof CreakingHeartBlockEntity heart && heart.isProtector(this) ? heart : null;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        BlockPos home = this.getHome();
        if (home != null) {
            tag.put("home_pos", NbtUtils.writeBlockPos(home));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("home_pos", Tag.TAG_COMPOUND)) {
            this.bindTo(NbtUtils.readBlockPos(tag.getCompound("home_pos")));
        }
    }

    // --- brain --------------------------------------------------------------------------------------------------

    @Override
    protected Brain.Provider<Creaking> brainProvider() {
        return CreakingAi.brainProvider();
    }

    @Override
    protected Brain<?> makeBrain(Dynamic<?> data) {
        return CreakingAi.makeBrain(this, this.brainProvider().makeBrain(data));
    }

    @Override
    @SuppressWarnings("unchecked")
    public Brain<Creaking> getBrain() {
        return (Brain<Creaking>) super.getBrain();
    }

    @Override
    protected void customServerAiStep() {
        this.getBrain().tick((ServerLevel) this.level, this);
        CreakingAi.updateActivity(this);
    }

    @Nullable
    @Override
    public LivingEntity getTarget() {
        return this.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return 0.0F;
    }

    // --- looks --------------------------------------------------------------------------------------------------

    public boolean canMove() {
        return this.entityData.get(CAN_MOVE);
    }

    public boolean isActive() {
        return this.entityData.get(ACTIVE);
    }

    private List<Player> playersNear() {
        return this.getBrain().getMemory(MemoryModuleType.NEAREST_PLAYERS).orElse(List.of());
    }

    /** A look stops the creaking; the first look from less than twelve blocks also wakes its anger. */
    private boolean checkCanMove() {
        boolean active = this.isActive();
        boolean prey = false;
        for (Player player : this.playersNear()) {
            if (!this.canAttack(player) || this.isAlliedTo(player)) {
                continue;
            }
            prey = true;
            if (active && player.getItemBySlot(EquipmentSlot.HEAD).is(Items.CARVED_PUMPKIN) || !this.isSeenBy(player)) {
                continue;
            }
            if (active) {
                return false;
            }
            if (player.distanceToSqr(this) < 144.0D) {
                this.activate(player);
                return false;
            }
        }
        if (!prey && active) {
            this.deactivate();
        }
        return true;
    }

    /** True when the eyes, the feet or the middle of the creaking are in the sight of the player. */
    private boolean isSeenBy(Player player) {
        Vec3 view = player.getViewVector(1.0F).normalize();
        for (double y : new double[]{this.getEyeY(), this.getY() + 0.5D * this.getScale(), (this.getEyeY() + this.getY()) / 2.0D}) {
            Vec3 to = new Vec3(this.getX() - player.getX(), y - player.getEyeY(), this.getZ() - player.getZ());
            if (view.dot(to.normalize()) > 0.5D) {
                Vec3 eye = player.getEyePosition();
                Vec3 end = new Vec3(this.getX(), y, this.getZ());
                if (end.distanceToSqr(eye) <= 128.0D * 128.0D && this.level.clip(new ClipContext(eye, end, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player))
                        .getType() == HitResult.Type.MISS) {
                    return true;
                }
            }
        }
        return false;
    }

    private void activate(Player player) {
        this.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, player);
        this.gameEvent(GameEvent.ENTITY_ROAR);
        this.say(ModSounds.CREAKING_ACTIVATE.get());
        this.entityData.set(ACTIVE, true);
    }

    private void deactivate() {
        this.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
        this.gameEvent(GameEvent.ENTITY_ROAR);
        this.say(ModSounds.CREAKING_DEACTIVATE.get());
        this.entityData.set(ACTIVE, false);
    }

    /** True after some ticks with the head of a player inside the still creaking. */
    public boolean isPlayerInside() {
        for (Player player : this.playersNear()) {
            if (this.getBoundingBox().contains(player.getEyePosition())) {
                return ++this.stuckTicks > STUCK_LIMIT;
            }
        }
        this.stuckTicks = 0;
        return false;
    }

    // --- ticks --------------------------------------------------------------------------------------------------

    @Override
    public void aiStep() {
        if (this.invulnerableTicks > 0) {
            this.invulnerableTicks--;
        }
        if (this.attackTicks > 0) {
            this.attackTicks--;
        }
        if (!this.level.isClientSide) {
            boolean could = this.canMove();
            boolean can = this.checkCanMove();
            if (can != could) {
                this.gameEvent(GameEvent.ENTITY_ROAR);
                if (can) {
                    this.say(ModSounds.CREAKING_UNFREEZE.get());
                } else {
                    this.getNavigation().stop();
                    this.setXxa(0.0F);
                    this.setYya(0.0F);
                    this.setSpeed(0.0F);
                    this.setDeltaMovement(0.0D, 0.0D, 0.0D);
                    this.say(ModSounds.CREAKING_FREEZE.get());
                }
            }
            this.entityData.set(CAN_MOVE, can);
        }
        super.aiStep();
    }

    @Override
    public void tick() {
        if (!this.level.isClientSide && this.isHeartBound() && this.getHeart() == null) {
            this.setHealth(0.0F);
        }
        super.tick();
        if (this.level.isClientSide) {
            Later.animateWhen(this.attackAnimation, this.attackTicks > 0, this.tickCount);
            Later.animateWhen(this.invulnerableAnimation, this.invulnerableTicks > 0, this.tickCount);
            Later.animateWhen(this.deathAnimation, this.isTearingDown(), this.tickCount);
            this.flicker();
        }
    }

    private void flicker() {
        if (this.deathTime > this.nextFlicker) {
            this.nextFlicker = this.deathTime + (this.eyesGlowing ? Mth.nextInt(this.random, 2, 8) : Mth.nextInt(this.random, this.deathTime / 4, this.deathTime / 2));
            this.eyesGlowing = !this.eyesGlowing;
        }
    }

    /** The eyes of an angry creaking shine, those of a dying one flicker. */
    public boolean hasGlowingEyes() {
        return this.isTearingDown() ? this.eyesGlowing : this.isActive();
    }

    @Override
    public void calculateEntityAnimation(LivingEntity entity, boolean flying) {
        this.animationSpeedOld = this.animationSpeed;
        double x = this.getX() - this.xo;
        double z = this.getZ() - this.zo;
        this.animationSpeed += (Math.min((float) Math.sqrt(x * x + z * z) * 25.0F, 3.0F) - this.animationSpeed) * 0.4F;
        this.animationPosition += this.animationSpeed;
    }

    // --- fight --------------------------------------------------------------------------------------------------

    @Override
    public boolean isWithinMeleeAttackRange(LivingEntity target) {
        return this.getBoundingBox().inflate(0.83D, 0.0D, 0.83D).intersects(target.getBoundingBox());
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!(target instanceof LivingEntity)) {
            return false;
        }
        this.attackTicks = ATTACK_TICKS;
        this.level.broadcastEntityEvent(this, ATTACK_EVENT);
        return super.doHurtTarget(target);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level.isClientSide || !this.isHeartBound() || source.isBypassInvul()) {
            return super.hurt(source, amount);
        }
        if (this.isInvulnerableTo(source) || this.invulnerableTicks > 0 || this.isDeadOrDying()) {
            return false;
        }
        Player player = this.blame(source);
        if (!(source.getDirectEntity() instanceof LivingEntity) && !(source.getDirectEntity() instanceof Projectile) && player == null) {
            return false;
        }
        this.invulnerableTicks = INVULNERABLE_TICKS;
        this.level.broadcastEntityEvent(this, INVULNERABLE_EVENT);
        this.gameEvent(GameEvent.ENTITY_ROAR);
        CreakingHeartBlockEntity heart = this.getHeart();
        if (heart != null) {
            if (player != null) {
                heart.creakingHurt();
            }
            this.playHurtSound(source);
        }
        return true;
    }

    /** Remembers who did it, as a hit that hurts would do. */
    @Nullable
    private Player blame(DamageSource source) {
        Entity attacker = source.getEntity();
        if (attacker instanceof LivingEntity living && !source.isNoAggro()) {
            this.setLastHurtByMob(living);
        }
        Player player = attacker instanceof Player human ? human
                : attacker instanceof TamableAnimal pet && pet.isTame() && pet.getOwner() instanceof Player owner ? owner : null;
        if (player != null) {
            this.setLastHurtByPlayer(player);
        }
        return player;
    }

    @Override
    public boolean isPushable() {
        return super.isPushable() && this.canMove();
    }

    @Override
    public void push(double x, double y, double z) {
        if (this.canMove()) {
            super.push(x, y, z);
        }
    }

    @Override
    public void knockback(double strength, double x, double z) {
        if (this.canMove()) {
            super.knockback(strength, x, z);
        }
    }

    @Override
    public boolean fireImmune() {
        return this.isHeartBound() || super.fireImmune();
    }

    @Override
    public boolean canChangeDimensions() {
        return !this.isHeartBound() && super.canChangeDimensions();
    }

    // --- death --------------------------------------------------------------------------------------------------

    public boolean isTearingDown() {
        return this.entityData.get(TEARING_DOWN);
    }

    /** The heart was broken: the creaking twitches, then falls into pieces. */
    public void startDeath(DamageSource source) {
        this.blame(source);
        this.die(source);
        this.say(ModSounds.CREAKING_TWITCH.get());
        this.entityData.set(TEARING_DOWN, true);
        this.setHealth(0.0F);
    }

    @Override
    protected void tickDeath() {
        if (!this.isHeartBound() || !this.isTearingDown()) {
            super.tickDeath();
            return;
        }
        this.deathTime++;
        if (!this.level.isClientSide && this.deathTime > DEATH_TICKS && !this.isRemoved()) {
            this.crumble();
        }
    }

    public void crumble() {
        if (this.level instanceof ServerLevel server) {
            AABB box = this.getBoundingBox();
            Vec3 center = box.getCenter();
            BlockState heart = PaleGarden.CREAKING_HEART.get().defaultBlockState().setValue(CreakingHeartBlock.STATE, CreakingHeartState.AWAKE);
            server.sendParticles(new BlockParticleOption(ModParticles.BLOCK_CRUMBLE.get(), PaleGarden.PALE_OAK_WOOD.get().defaultBlockState()),
                    center.x, center.y, center.z, 100, box.getXsize() * 0.3D, box.getYsize() * 0.3D, box.getZsize() * 0.3D, 0.0D);
            server.sendParticles(new BlockParticleOption(ModParticles.BLOCK_CRUMBLE.get(), heart),
                    center.x, center.y, center.z, 10, box.getXsize() * 0.3D, box.getYsize() * 0.3D, box.getZsize() * 0.3D, 0.0D);
        }
        this.say(this.getDeathSound());
        this.discard();
    }

    // --- sounds -------------------------------------------------------------------------------------------------

    public void say(SoundEvent sound) {
        this.playSound(sound, this.getSoundVolume(), this.getVoicePitch());
    }

    @Override
    public void handleEntityEvent(byte event) {
        if (event == INVULNERABLE_EVENT) {
            this.invulnerableTicks = INVULNERABLE_TICKS;
            this.playHurtSound(DamageSource.GENERIC);
        } else if (event == ATTACK_EVENT) {
            this.attackTicks = ATTACK_TICKS;
            this.say(ModSounds.CREAKING_ATTACK.get());
        } else {
            super.handleEntityEvent(event);
        }
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return this.isActive() ? null : ModSounds.CREAKING_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isHeartBound() ? ModSounds.CREAKING_SWAY.get() : super.getHurtSound(source);
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CREAKING_DEATH.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(ModSounds.CREAKING_STEP.get(), 0.15F, 1.0F);
    }

    // --- movement -----------------------------------------------------------------------------------------------

    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
                if (Creaking.this.canMove()) {
                    super.clientTick();
                }
            }
        };
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new GroundPathNavigation(this, level) {
            @Override
            public void tick() {
                if (Creaking.this.canMove()) {
                    super.tick();
                }
            }

            @Override
            protected PathFinder createPathFinder(int maxNodes) {
                this.nodeEvaluator = new NearHome();
                this.nodeEvaluator.setCanPassDoors(true);
                return new PathFinder(this.nodeEvaluator, maxNodes);
            }
        };
    }

    /** No way leads more than 32 blocks from the heart, except to come back. */
    private class NearHome extends WalkNodeEvaluator {
        @Override
        public BlockPathTypes getBlockPathType(BlockGetter level, int x, int y, int z) {
            BlockPos home = Creaking.this.getHome();
            if (home != null) {
                double distance = home.distSqr(new Vec3i(x, y, z));
                if (distance > 1024.0D && distance >= home.distSqr(Creaking.this.blockPosition())) {
                    return BlockPathTypes.BLOCKED;
                }
            }
            return super.getBlockPathType(level, x, y, z);
        }
    }
}
