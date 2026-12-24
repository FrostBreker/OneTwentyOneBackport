package fr.frostbreker.onetwentyone.garden;

import com.mojang.serialization.Dynamic;
import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.entity.AnimationState;
import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.memory.MemoryModuleType;
import net.minecraft.entity.ai.controller.BodyController;
import net.minecraft.entity.ai.controller.JumpController;
import net.minecraft.entity.ai.controller.LookController;
import net.minecraft.entity.ai.controller.MovementController;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.pathfinding.GroundPathNavigator;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.pathfinding.WalkNodeProcessor;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.vector.Vector3i;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.util.Constants;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/** The creaking: it walks only when nobody looks at it, and only the death of its heart ends it. */
public class Creaking extends MonsterEntity {
    public static final int ORANGE = 16545810;
    public static final int GRAY = 6250335;
    private static final byte ATTACK_EVENT = 4;
    private static final byte INVULNERABLE_EVENT = 66;
    private static final int ATTACK_TICKS = 15;
    private static final int INVULNERABLE_TICKS = 8;
    private static final int DEATH_TICKS = 45;
    private static final int STUCK_LIMIT = 4;
    private static final DataParameter<Boolean> CAN_MOVE = EntityDataManager.defineId(Creaking.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> ACTIVE = EntityDataManager.defineId(Creaking.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> TEARING_DOWN = EntityDataManager.defineId(Creaking.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Optional<BlockPos>> HOME = EntityDataManager.defineId(Creaking.class, DataSerializers.OPTIONAL_BLOCK_POS);

    public final AnimationState attackAnimation = new AnimationState();
    public final AnimationState invulnerableAnimation = new AnimationState();
    public final AnimationState deathAnimation = new AnimationState();
    private int attackTicks;
    private int invulnerableTicks;
    private boolean eyesGlowing;
    private int nextFlicker;
    private int stuckTicks;

    public Creaking(EntityType<? extends Creaking> type, World level) {
        super(type, level);
        this.lookControl = new LookController(this) {
            @Override
            public void tick() {
                if (Creaking.this.canMove()) {
                    super.tick();
                }
            }
        };
        this.moveControl = new MovementController(this) {
            @Override
            public void tick() {
                if (Creaking.this.canMove()) {
                    super.tick();
                }
            }
        };
        this.jumpControl = new JumpController(this) {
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

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MonsterEntity.createMonsterAttributes()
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
        this.setPathfindingMalus(PathNodeType.DAMAGE_OTHER, 8.0F);
        this.setPathfindingMalus(PathNodeType.LAVA, 8.0F);
        this.setPathfindingMalus(PathNodeType.DAMAGE_FIRE, 0.0F);
        this.setPathfindingMalus(PathNodeType.DANGER_FIRE, 0.0F);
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
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        BlockPos home = this.getHome();
        if (home != null) {
            tag.put("home_pos", NBTUtil.writeBlockPos(home));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("home_pos", Constants.NBT.TAG_COMPOUND)) {
            this.bindTo(NBTUtil.readBlockPos(tag.getCompound("home_pos")));
        }
    }

    // --- brain --------------------------------------------------------------------------------------------------

    @Override
    protected Brain.BrainCodec<Creaking> brainProvider() {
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
        this.getBrain().tick((ServerWorld) this.level, this);
        CreakingAi.updateActivity(this);
    }

    @Nullable
    @Override
    public LivingEntity getTarget() {
        return this.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, IWorldReader level) {
        return 0.0F;
    }

    // --- looks --------------------------------------------------------------------------------------------------

    public boolean canMove() {
        return this.entityData.get(CAN_MOVE);
    }

    public boolean isActive() {
        return this.entityData.get(ACTIVE);
    }

    private List<PlayerEntity> playersNear() {
        return this.getBrain().getMemory(MemoryModuleType.NEAREST_PLAYERS).orElse(Collections.emptyList());
    }

    /** A look stops the creaking; the first look from less than twelve blocks also wakes its anger. */
    private boolean checkCanMove() {
        boolean active = this.isActive();
        boolean prey = false;
        for (PlayerEntity player : this.playersNear()) {
            if (!this.canAttack(player) || this.isAlliedTo(player)) {
                continue;
            }
            prey = true;
            if (active && Later.is(player.getItemBySlot(EquipmentSlotType.HEAD), Items.CARVED_PUMPKIN) || !this.isSeenBy(player)) {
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
    private boolean isSeenBy(PlayerEntity player) {
        Vector3d view = player.getViewVector(1.0F).normalize();
        for (double y : new double[]{this.getEyeY(), this.getY() + 0.5D * this.getScale(), (this.getEyeY() + this.getY()) / 2.0D}) {
            Vector3d to = new Vector3d(this.getX() - player.getX(), y - player.getEyeY(), this.getZ() - player.getZ());
            if (view.dot(to.normalize()) > 0.5D) {
                Vector3d eye = player.getEyePosition(1.0F);
                Vector3d end = new Vector3d(this.getX(), y, this.getZ());
                if (end.distanceToSqr(eye) <= 128.0D * 128.0D && this.level.clip(new RayTraceContext(eye, end, RayTraceContext.BlockMode.VISUAL, RayTraceContext.FluidMode.NONE, player))
                        .getType() == RayTraceResult.Type.MISS) {
                    return true;
                }
            }
        }
        return false;
    }

    private void activate(PlayerEntity player) {
        this.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, player);
        GameEvent.post(this, GameEvent.RAVAGER_ROAR);
        this.say(ModSounds.CREAKING_ACTIVATE.get());
        this.entityData.set(ACTIVE, true);
    }

    private void deactivate() {
        this.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
        GameEvent.post(this, GameEvent.RAVAGER_ROAR);
        this.say(ModSounds.CREAKING_DEACTIVATE.get());
        this.entityData.set(ACTIVE, false);
    }

    /** True after some ticks with the head of a player inside the still creaking. */
    public boolean isPlayerInside() {
        for (PlayerEntity player : this.playersNear()) {
            if (this.getBoundingBox().contains(player.getEyePosition(1.0F))) {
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
                GameEvent.post(this, GameEvent.RAVAGER_ROAR);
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
            this.nextFlicker = this.deathTime + (this.eyesGlowing ? MathHelper.nextInt(this.random, 2, 8) : MathHelper.nextInt(this.random, this.deathTime / 4, this.deathTime / 2));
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
        PlayerEntity player = this.blame(source);
        if (!(source.getDirectEntity() instanceof LivingEntity) && !(source.getDirectEntity() instanceof ProjectileEntity) && player == null) {
            return false;
        }
        this.invulnerableTicks = INVULNERABLE_TICKS;
        this.level.broadcastEntityEvent(this, INVULNERABLE_EVENT);
        GameEvent.post(this, GameEvent.RAVAGER_ROAR);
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
    private PlayerEntity blame(DamageSource source) {
        Entity attacker = source.getEntity();
        if (attacker instanceof LivingEntity living) {
            this.setLastHurtByMob(living);
        }
        PlayerEntity player = attacker instanceof PlayerEntity human ? human
                : attacker instanceof TameableEntity pet && pet.isTame() && pet.getOwner() instanceof PlayerEntity owner ? owner : null;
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
    public void knockback(float strength, double x, double z) {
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
        if (!this.level.isClientSide && this.deathTime > DEATH_TICKS && !this.removed) {
            this.crumble();
        }
    }

    public void crumble() {
        if (this.level instanceof ServerWorld server) {
            AxisAlignedBB box = this.getBoundingBox();
            Vector3d center = box.getCenter();
            BlockState heart = PaleGarden.CREAKING_HEART.get().defaultBlockState().setValue(CreakingHeartBlock.STATE, CreakingHeartState.AWAKE);
            server.sendParticles(new BlockParticleData(ModParticles.BLOCK_CRUMBLE.get(), PaleGarden.PALE_OAK_WOOD.get().defaultBlockState()),
                    center.x, center.y, center.z, 100, box.getXsize() * 0.3D, box.getYsize() * 0.3D, box.getZsize() * 0.3D, 0.0D);
            server.sendParticles(new BlockParticleData(ModParticles.BLOCK_CRUMBLE.get(), heart),
                    center.x, center.y, center.z, 10, box.getXsize() * 0.3D, box.getYsize() * 0.3D, box.getZsize() * 0.3D, 0.0D);
        }
        this.say(this.getDeathSound());
        this.remove();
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
    protected BodyController createBodyControl() {
        return new BodyController(this) {
            @Override
            public void clientTick() {
                if (Creaking.this.canMove()) {
                    super.clientTick();
                }
            }
        };
    }

    @Override
    protected PathNavigator createNavigation(World level) {
        return new GroundPathNavigator(this, level) {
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
    private class NearHome extends WalkNodeProcessor {
        @Override
        public PathNodeType getBlockPathType(IBlockReader level, int x, int y, int z) {
            BlockPos home = Creaking.this.getHome();
            if (home != null) {
                double distance = home.distSqr(new Vector3i(x, y, z));
                if (distance > 1024.0D && distance >= home.distSqr(Creaking.this.blockPosition())) {
                    return PathNodeType.BLOCKED;
                }
            }
            return super.getBlockPathType(level, x, y, z);
        }
    }
}
