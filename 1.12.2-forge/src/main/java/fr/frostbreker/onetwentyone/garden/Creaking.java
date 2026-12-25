package fr.frostbreker.onetwentyone.garden;

import com.google.common.base.Optional;
import fr.frostbreker.onetwentyone.common.compat.AttributeModifierMap;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.EntityPredicate;
import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.entity.AnimationState;
import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityBodyHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWanderAvoidWater;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.EntityJumpHelper;
import net.minecraft.entity.ai.EntityLookHelper;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.pathfinding.WalkNodeProcessor;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.Constants;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.List;

/** The creaking: it walks only when nobody looks at it, and only the death of its heart ends it. */
public class Creaking extends EntityMob {
    public static final int ORANGE = 16545810;
    public static final int GRAY = 6250335;
    private static final byte ATTACK_EVENT = 4;
    private static final byte INVULNERABLE_EVENT = 66;
    private static final int ATTACK_TICKS = 15;
    private static final int INVULNERABLE_TICKS = 8;
    private static final int DEATH_TICKS = 45;
    private static final int STUCK_LIMIT = 4;
    private static final DataParameter<Boolean> CAN_MOVE = EntityDataManager.createKey(Creaking.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> ACTIVE = EntityDataManager.createKey(Creaking.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> TEARING_DOWN = EntityDataManager.createKey(Creaking.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Optional<BlockPos>> HOME = EntityDataManager.createKey(Creaking.class, DataSerializers.OPTIONAL_BLOCK_POS);

    public final AnimationState attackAnimation = new AnimationState();
    public final AnimationState invulnerableAnimation = new AnimationState();
    public final AnimationState deathAnimation = new AnimationState();
    private int attackTicks;
    private int invulnerableTicks;
    private boolean eyesGlowing;
    private int nextFlicker;
    private int stuckTicks;

    public Creaking(World level) {
        super(level);
        Later.setLookHelper(this, new EntityLookHelper(this) {
            @Override
            public void onUpdateLook() {
                if (Creaking.this.canMove()) {
                    super.onUpdateLook();
                }
            }
        });
        this.moveHelper = new EntityMoveHelper(this) {
            @Override
            public void onUpdateMoveHelper() {
                if (Creaking.this.canMove()) {
                    super.onUpdateMoveHelper();
                }
            }
        };
        this.jumpHelper = new EntityJumpHelper(this) {
            @Override
            public void doJump() {
                if (Creaking.this.canMove()) {
                    super.doJump();
                } else {
                    Creaking.this.setJumping(false);
                }
            }
        };
        ((PathNavigateGround) this.getNavigator()).setCanSwim(true);
        this.setSize(0.9F, 2.7F);
        this.isImmuneToFire = true;
        this.stepHeight = 1.0625F;
        this.experienceValue = 0;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return new AttributeModifierMap.MutableAttribute()
                .add(SharedMonsterAttributes.MAX_HEALTH, 1.0D)
                .add(SharedMonsterAttributes.MOVEMENT_SPEED, 0.4D)
                .add(SharedMonsterAttributes.ATTACK_DAMAGE, 3.0D)
                .add(SharedMonsterAttributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        createAttributes().apply(this);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(CAN_MOVE, true);
        this.dataManager.register(ACTIVE, false);
        this.dataManager.register(TEARING_DOWN, false);
        this.dataManager.register(HOME, Optional.absent());
    }

    // --- heart --------------------------------------------------------------------------------------------------

    /** Makes the creaking belong to a heart: it stays near it and nothing else can kill it. */
    public void bindTo(BlockPos heart) {
        this.dataManager.set(HOME, Optional.of(heart));
        this.setPathPriority(PathNodeType.DAMAGE_OTHER, 8.0F);
        this.setPathPriority(PathNodeType.LAVA, 8.0F);
        this.setPathPriority(PathNodeType.DAMAGE_FIRE, 0.0F);
        this.setPathPriority(PathNodeType.DANGER_FIRE, 0.0F);
    }

    @Nullable
    public BlockPos getHome() {
        return this.dataManager.get(HOME).orNull();
    }

    public boolean isHeartBound() {
        return this.getHome() != null;
    }

    @Nullable
    private CreakingHeartBlockEntity getHeart() {
        BlockPos home = this.getHome();
        return home != null && this.world.getTileEntity(home) instanceof CreakingHeartBlockEntity heart && heart.isProtector(this) ? heart : null;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        BlockPos home = this.getHome();
        if (home != null) {
            tag.setTag("home_pos", NBTUtil.createPosTag(home));
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        if (tag.hasKey("home_pos", Constants.NBT.TAG_COMPOUND)) {
            this.bindTo(NBTUtil.getPosFromTag(tag.getCompoundTag("home_pos")));
        }
    }

    // --- brain --------------------------------------------------------------------------------------------------

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(0, new EntityAISwimming(this) {
            @Override
            public boolean shouldExecute() {
                return Creaking.this.canMove() && super.shouldExecute();
            }
        });
        this.tasks.addTask(1, new CreakingAttack(this));
        this.tasks.addTask(2, new EntityAIWanderAvoidWater(this, 0.3D) {
            @Override
            public boolean shouldExecute() {
                return Creaking.this.getAttackTarget() == null && super.shouldExecute();
            }
        });
        this.tasks.addTask(3, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
    }

    @Override
    protected void updateAITasks() {
        super.updateAITasks();
        if (this.isActive() && (this.getAttackTarget() == null || !this.canAttack(this.getAttackTarget()))) {
            this.setAttackTarget(this.playersNear().stream().filter(this::canAttack).findFirst().orElse(null));
        }
    }

    @Override
    public float getBlockPathWeight(BlockPos pos) {
        return 0.0F;
    }

    // --- looks --------------------------------------------------------------------------------------------------

    public boolean canMove() {
        return this.dataManager.get(CAN_MOVE);
    }

    public boolean isActive() {
        return this.dataManager.get(ACTIVE);
    }

    private List<EntityPlayer> playersNear() {
        double range = this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).getAttributeValue();
        List<EntityPlayer> players = this.world.getPlayers(EntityPlayer.class, player -> !player.isSpectator() && C.closerThan(this, player, range));
        players.sort(Comparator.comparingDouble(this::getDistanceSq));
        return players;
    }

    /** Whether the player is a prey: it can be seen and hurt. */
    private boolean canAttack(EntityLivingBase target) {
        EntityPredicate conditions = new EntityPredicate().range(this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).getAttributeValue());
        return target instanceof EntityPlayer && this.world.getDifficulty() != EnumDifficulty.PEACEFUL
                && (this.getAttackTarget() == target ? conditions.ignoreInvisibilityTesting() : conditions).test(this, target);
    }

    /** A look stops the creaking; the first look from less than twelve blocks also wakes its anger. */
    private boolean checkCanMove() {
        boolean active = this.isActive();
        boolean prey = false;
        for (EntityPlayer player : this.playersNear()) {
            if (!this.canAttack(player)) {
                continue;
            }
            prey = true;
            if (active && Later.is(player.getItemStackFromSlot(EntityEquipmentSlot.HEAD), Blocks.PUMPKIN) || !this.isSeenBy(player)) {
                continue;
            }
            if (active) {
                return false;
            }
            if (player.getDistanceSq(this) < 144.0D) {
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
    private boolean isSeenBy(EntityPlayer player) {
        Vec3d view = player.getLook(1.0F).normalize();
        for (double y : new double[]{C.getEyeY(this), this.posY + 0.5D, (C.getEyeY(this) + this.posY) / 2.0D}) {
            Vec3d to = new Vec3d(this.posX - player.posX, y - C.getEyeY(player), this.posZ - player.posZ);
            if (view.dotProduct(to.normalize()) > 0.5D) {
                Vec3d eye = player.getPositionEyes(1.0F);
                Vec3d end = new Vec3d(this.posX, y, this.posZ);
                if (end.squareDistanceTo(eye) <= 128.0D * 128.0D && !C.isBlocked(this.world, eye, end)) {
                    return true;
                }
            }
        }
        return false;
    }

    private void activate(EntityPlayer player) {
        this.setAttackTarget(player);
        GameEvent.post(this, GameEvent.RAVAGER_ROAR);
        this.say(ModSounds.CREAKING_ACTIVATE.get());
        this.dataManager.set(ACTIVE, true);
    }

    private void deactivate() {
        this.setAttackTarget(null);
        GameEvent.post(this, GameEvent.RAVAGER_ROAR);
        this.say(ModSounds.CREAKING_DEACTIVATE.get());
        this.dataManager.set(ACTIVE, false);
    }

    /** True after some ticks with the head of a player inside the still creaking. */
    public boolean isPlayerInside() {
        for (EntityPlayer player : this.playersNear()) {
            if (this.getEntityBoundingBox().contains(player.getPositionEyes(1.0F))) {
                return ++this.stuckTicks > STUCK_LIMIT;
            }
        }
        this.stuckTicks = 0;
        return false;
    }

    // --- ticks --------------------------------------------------------------------------------------------------

    @Override
    public void travel(float strafe, float up, float forward) {
        float swing = this.limbSwing;
        float amount = this.limbSwingAmount;
        super.travel(strafe, up, forward);
        this.limbSwing = swing;
        this.limbSwingAmount = amount;
        this.swingLimbs();
    }

    @Override
    public void onLivingUpdate() {
        if (this.invulnerableTicks > 0) {
            this.invulnerableTicks--;
        }
        if (this.attackTicks > 0) {
            this.attackTicks--;
        }
        if (!this.world.isRemote) {
            boolean could = this.canMove();
            boolean can = this.checkCanMove();
            if (can != could) {
                GameEvent.post(this, GameEvent.RAVAGER_ROAR);
                if (can) {
                    this.say(ModSounds.CREAKING_UNFREEZE.get());
                } else {
                    this.getNavigator().clearPath();
                    this.setMoveStrafing(0.0F);
                    this.setMoveVertical(0.0F);
                    this.setAIMoveSpeed(0.0F);
                    C.setDeltaMovement(this, 0.0D, 0.0D, 0.0D);
                    this.say(ModSounds.CREAKING_FREEZE.get());
                }
            }
            this.dataManager.set(CAN_MOVE, can);
        }
        super.onLivingUpdate();
    }

    @Override
    public void onUpdate() {
        if (!this.world.isRemote && this.isHeartBound() && this.getHeart() == null) {
            this.setHealth(0.0F);
        }
        super.onUpdate();
        if (this.world.isRemote) {
            Later.animateWhen(this.attackAnimation, this.attackTicks > 0, this.ticksExisted);
            Later.animateWhen(this.invulnerableAnimation, this.invulnerableTicks > 0, this.ticksExisted);
            Later.animateWhen(this.deathAnimation, this.isTearingDown(), this.ticksExisted);
            this.flicker();
        }
    }

    private void flicker() {
        if (this.deathTime > this.nextFlicker) {
            this.nextFlicker = this.deathTime + (this.eyesGlowing ? MathHelper.getInt(this.rand, 2, 8) : MathHelper.getInt(this.rand, this.deathTime / 4, this.deathTime / 2));
            this.eyesGlowing = !this.eyesGlowing;
        }
    }

    /** The eyes of an angry creaking shine, those of a dying one flicker. */
    public boolean hasGlowingEyes() {
        return this.isTearingDown() ? this.eyesGlowing : this.isActive();
    }

    /** Its long legs move faster than those of others. */
    private void swingLimbs() {
        this.prevLimbSwingAmount = this.limbSwingAmount;
        double x = this.posX - this.prevPosX;
        double z = this.posZ - this.prevPosZ;
        this.limbSwingAmount += (Math.min((float) Math.sqrt(x * x + z * z) * 25.0F, 3.0F) - this.limbSwingAmount) * 0.4F;
        this.limbSwing += this.limbSwingAmount;
    }

    // --- fight --------------------------------------------------------------------------------------------------

    public boolean isWithinMeleeAttackRange(EntityLivingBase target) {
        return this.getEntityBoundingBox().grow(0.83D, 0.0D, 0.83D).intersects(target.getEntityBoundingBox());
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        if (!(target instanceof EntityLivingBase)) {
            return false;
        }
        this.attackTicks = ATTACK_TICKS;
        this.world.setEntityState(this, ATTACK_EVENT);
        return super.attackEntityAsMob(target);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (this.world.isRemote || !this.isHeartBound() || source.canHarmInCreative()) {
            return super.attackEntityFrom(source, amount);
        }
        if (this.isEntityInvulnerable(source) || this.invulnerableTicks > 0 || (this.getHealth() <= 0.0F)) {
            return false;
        }
        EntityPlayer player = this.blame(source);
        if (!(source.getImmediateSource() instanceof EntityLivingBase) && !(source.getImmediateSource() instanceof IProjectile) && player == null) {
            return false;
        }
        this.invulnerableTicks = INVULNERABLE_TICKS;
        this.world.setEntityState(this, INVULNERABLE_EVENT);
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
    private EntityPlayer blame(DamageSource source) {
        Entity attacker = source.getTrueSource();
        if (attacker instanceof EntityLivingBase living) {
            this.setRevengeTarget(living);
        }
        EntityPlayer player = attacker instanceof EntityPlayer human ? human
                : attacker instanceof EntityTameable pet && pet.isTamed() && pet.getOwner() instanceof EntityPlayer owner ? owner : null;
        if (player != null) {
            this.attackingPlayer = player;
            this.recentlyHit = 100;
        }
        return player;
    }

    @Override
    public boolean canBePushed() {
        return super.canBePushed() && this.canMove();
    }

    @Override
    public void addVelocity(double x, double y, double z) {
        if (this.canMove()) {
            super.addVelocity(x, y, z);
        }
    }

    @Override
    public void knockBack(Entity attacker, float strength, double x, double z) {
        if (this.canMove()) {
            super.knockBack(attacker, strength, x, z);
        }
    }

    @Override
    public boolean isNonBoss() {
        return !this.isHeartBound() && super.isNonBoss();
    }

    // --- death --------------------------------------------------------------------------------------------------

    public boolean isTearingDown() {
        return this.dataManager.get(TEARING_DOWN);
    }

    /** The heart was broken: the creaking twitches, then falls into pieces. */
    public void startDeath(DamageSource source) {
        this.blame(source);
        this.onDeath(source);
        this.say(ModSounds.CREAKING_TWITCH.get());
        this.dataManager.set(TEARING_DOWN, true);
        this.setHealth(0.0F);
    }

    @Override
    protected void onDeathUpdate() {
        if (!this.isHeartBound() || !this.isTearingDown()) {
            super.onDeathUpdate();
            return;
        }
        this.deathTime++;
        if (!this.world.isRemote && this.deathTime > DEATH_TICKS && !this.isDead) {
            this.crumble();
        }
    }

    public void crumble() {
        if (this.world instanceof WorldServer server) {
            AxisAlignedBB box = this.getEntityBoundingBox();
            Vec3d center = box.getCenter();
            IBlockState heart = PaleGarden.CREAKING_HEART.get().getDefaultState().withProperty(CreakingHeartBlock.STATE, CreakingHeartState.AWAKE);
            C.sendParticles(server, ModParticles.of(ModParticles.BLOCK_CRUMBLE, PaleGarden.PALE_OAK_WOOD.get().getDefaultState()),
                    center.x, center.y, center.z, 100, (box.maxX - box.minX) * 0.3D, (box.maxY - box.minY) * 0.3D, (box.maxZ - box.minZ) * 0.3D, 0.0D);
            C.sendParticles(server, ModParticles.of(ModParticles.BLOCK_CRUMBLE, heart),
                    center.x, center.y, center.z, 10, (box.maxX - box.minX) * 0.3D, (box.maxY - box.minY) * 0.3D, (box.maxZ - box.minZ) * 0.3D, 0.0D);
        }
        this.say(this.getDeathSound());
        this.setDead();
    }

    // --- sounds -------------------------------------------------------------------------------------------------

    public void say(SoundEvent sound) {
        this.playSound(sound, this.getSoundVolume(), this.getSoundPitch());
    }

    @Override
    public void handleStatusUpdate(byte event) {
        if (event == INVULNERABLE_EVENT) {
            this.invulnerableTicks = INVULNERABLE_TICKS;
            this.playHurtSound(DamageSource.GENERIC);
        } else if (event == ATTACK_EVENT) {
            this.attackTicks = ATTACK_TICKS;
            this.say(ModSounds.CREAKING_ATTACK.get());
        } else {
            super.handleStatusUpdate(event);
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
    protected void playStepSound(BlockPos pos, Block block) {
        this.playSound(ModSounds.CREAKING_STEP.get(), 0.15F, 1.0F);
    }

    // --- movement -----------------------------------------------------------------------------------------------

    @Override
    protected EntityBodyHelper createBodyHelper() {
        return new EntityBodyHelper(this) {
            @Override
            public void updateRenderAngles() {
                if (Creaking.this.canMove()) {
                    super.updateRenderAngles();
                }
            }
        };
    }

    @Override
    protected PathNavigate createNavigator(World level) {
        return new PathNavigateGround(this, level) {
            @Override
            public void onUpdateNavigation() {
                if (Creaking.this.canMove()) {
                    super.onUpdateNavigation();
                }
            }

            @Override
            protected PathFinder getPathFinder() {
                this.nodeProcessor = new NearHome();
                this.nodeProcessor.setCanEnterDoors(true);
                return new PathFinder(this.nodeProcessor);
            }
        };
    }

    /** No way leads more than 32 blocks from the heart, except to come back. */
    private class NearHome extends WalkNodeProcessor {
        @Override
        public PathNodeType getPathNodeType(IBlockAccess level, int x, int y, int z) {
            BlockPos home = Creaking.this.getHome();
            if (home != null) {
                double distance = home.distanceSq(new Vec3i(x, y, z));
                if (distance > 1024.0D && distance >= home.distanceSq(Creaking.this.getPosition())) {
                    return PathNodeType.BLOCKED;
                }
            }
            return super.getPathNodeType(level, x, y, z);
        }
    }
}
