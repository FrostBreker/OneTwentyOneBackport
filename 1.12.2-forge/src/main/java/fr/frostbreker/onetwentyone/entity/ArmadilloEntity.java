package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.advancement.Progress;
import fr.frostbreker.onetwentyone.common.compat.AttributeModifierMap;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.compat.ai.TemptGoal;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.init.ModTags;
import fr.frostbreker.onetwentyone.util.Later;
import fr.frostbreker.onetwentyone.util.Siblings;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityBodyHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIFollowParent;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Locale;

/**
 * The armadillo of 1.21. It rolls up while something that frightens it is near, looks out from time to time, and rolls
 * out four seconds after the last danger.
 */
public class ArmadilloEntity extends EntityAnimal {
    private static final DataParameter<Integer> STATE = EntityDataManager.createKey(ArmadilloEntity.class, DataSerializers.VARINT);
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

    public ArmadilloEntity(World level) {
        super(level);
        this.setSize(0.7F, 0.65F);
        ((PathNavigateGround) this.getNavigator()).setCanSwim(true);
        this.scuteTime = this.nextScuteTime();
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return new AttributeModifierMap.MutableAttribute()
                .add(SharedMonsterAttributes.MAX_HEALTH, 12.0D)
                .add(SharedMonsterAttributes.MOVEMENT_SPEED, 0.14D);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        createAttributes().apply(this);
    }

    @Override
    public boolean getCanSpawnHere() {
        BlockPos pos = new BlockPos(this);
        return C.is(this.world.getBlockState(pos.down()), ModTags.ARMADILLO_SPAWNABLE_ON) && this.world.getLight(pos) > 8 && this.getBlockPathWeight(pos) >= 0.0F;
    }

    /** The badlands and the savanna are home, not only grass. */
    @Override
    public float getBlockPathWeight(BlockPos pos) {
        return C.is(this.world.getBlockState(pos.down()), ModTags.ARMADILLO_SPAWNABLE_ON) ? 10.0F : super.getBlockPathWeight(pos);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(STATE, State.IDLE.ordinal());
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(1, new FleeHazardGoal());
        this.tasks.addTask(2, new BallUpGoal());
        this.tasks.addTask(3, new EntityAIMate(this, 1.0D));
        this.tasks.addTask(4, new TemptGoal(this, 1.25D, ModTags.ARMADILLO_FOOD));
        this.tasks.addTask(5, new EntityAIFollowParent(this, 1.25D));
        this.tasks.addTask(6, new EntityAIWander(this, 1.0D));
        this.tasks.addTask(7, new EntityAIWatchClosest(this, EntityPlayer.class, 6.0F));
        this.tasks.addTask(8, new EntityAILookIdle(this));
    }

    public State getState() {
        return State.values()[MathHelper.clamp(this.dataManager.get(STATE), 0, State.values().length - 1)];
    }

    public void switchToState(State state) {
        this.dataManager.set(STATE, state.ordinal());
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
    public void notifyDataManagerChange(DataParameter<?> key) {
        if (STATE.equals(key)) {
            this.ticksInState = 0L;
        }
        super.notifyDataManagerChange(key);
    }

    @Override
    protected void updateAITasks() {
        super.updateAITasks();
        if (this.panicTicks > 0) {
            this.panicTicks--;
        }
        if (this.dangerTicks > 0) {
            this.dangerTicks--;
        }
        if ((this.ticksExisted + this.getEntityId()) % 5 == 0) {
            if (!this.canStayRolledUp()) {
                this.dangerTicks = 0;
            } else if (!this.world.getEntitiesWithinAABB(EntityLivingBase.class, this.getEntityBoundingBox().grow(7.0D, 2.0D, 7.0D), this::isScaredBy).isEmpty()) {
                this.dangerTicks = DANGER_TICKS;
            }
        }
        if (this.dangerTicks == 0 && this.isScared()) {
            this.rollOut();
        }
        if (this.isEntityAlive() && !this.isChild() && --this.scuteTime <= 0) {
            this.playSound(ModSounds.ARMADILLO_SCUTE_DROP.get(), 1.0F, (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 1.0F);
            this.dropItem(ModItems.ARMADILLO_SCUTE.get(), 1);
            GameEvent.post(this, GameEvent.ENTITY_PLACE);
            this.scuteTime = this.nextScuteTime();
        }
    }

    private int nextScuteTime() {
        return this.rand.nextInt(6000) + 6000;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.world.isRemote) {
            this.animate();
        }
        if (this.isScared()) {
            float turn = MathHelper.wrapDegrees(this.renderYawOffset - this.getRotationYawHead());
            this.setRotationYawHead(this.getRotationYawHead() + turn);
        }
        this.ticksInState++;
    }

    private void animate() {
        State state = this.getState();
        if (state != State.UNROLLING) {
            this.rollOutAnimation.stop();
        } else {
            this.rollOutAnimation.startIfStopped(this.ticksExisted);
        }
        if (state != State.ROLLING) {
            this.rollUpAnimation.stop();
        } else {
            this.rollUpAnimation.startIfStopped(this.ticksExisted);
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
            this.peekAnimation.start(this.ticksExisted - State.SCARED.duration);
        } else {
            this.peekAnimation.startIfStopped(this.ticksExisted);
        }
    }

    @Override
    public void handleStatusUpdate(byte entityId) {
        if (entityId == PEEK_EVENT) {
            this.peekReceived = true;
            this.world.playSound(this.posX, this.posY, this.posZ, ModSounds.ARMADILLO_PEEK.get(), this.getSoundCategory(), 1.0F, 1.0F, false);
        } else {
            super.handleStatusUpdate(entityId);
        }
    }

    public boolean isScaredBy(EntityLivingBase entity) {
        if (entity == this || !entity.isEntityAlive()) {
            return false;
        }
        if (entity.getCreatureAttribute() == EnumCreatureAttribute.UNDEAD || this.getRevengeTarget() == entity) {
            return true;
        }
        return entity instanceof EntityPlayer player && !player.isSpectator() && (player.isSprinting() || player.isRiding());
    }

    public boolean canStayRolledUp() {
        return this.panicTicks == 0 && !this.isInWater() && !this.isInLava() && !this.getLeashed() && !this.isRiding() && !this.isBeingRidden();
    }

    public void rollUp() {
        if (!this.isScared()) {
            this.getNavigator().clearPath();
            this.setMoveStrafing(0.0F);
            this.setMoveVertical(0.0F);
            this.setAIMoveSpeed(0.0F);
            C.setDeltaMovement(this, 0.0D, C.getDeltaMovement(this).y, 0.0D);
            this.resetInLove();
            GameEvent.post(this, GameEvent.MOB_INTERACT);
            this.playSound(ModSounds.ARMADILLO_ROLL.get(), this.getSoundVolume(), this.getSoundPitch());
            this.switchToState(State.ROLLING);
        }
    }

    public void rollOut() {
        if (this.isScared()) {
            GameEvent.post(this, GameEvent.MOB_INTERACT);
            this.playSound(ModSounds.ARMADILLO_UNROLL_FINISH.get(), this.getSoundVolume(), this.getSoundPitch());
            this.switchToState(State.IDLE);
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return super.attackEntityFrom(source, this.isScared() ? (amount - 1.0F) / 2.0F : amount);
    }

    @Override
    protected void damageEntity(DamageSource source, float amount) {
        super.damageEntity(source, amount);
        if (!this.isAIDisabled() && !(this.getHealth() <= 0.0F)) {
            if (source.getTrueSource() instanceof EntityLivingBase) {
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
        return source == DamageSource.CACTUS || source.getDamageType().equals("freeze") || source == DamageSource.HOT_FLOOR || source == DamageSource.IN_FIRE
                || source == DamageSource.LAVA || source == DamageSource.LIGHTNING_BOLT || source == DamageSource.ON_FIRE;
    }

    @Override
    public boolean processInteract(EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (Siblings.isBrush(stack) && this.brushOffScute()) {
            if (!this.world.isRemote) {
                stack.damageItem(16, player);
                Progress.grant(player, "adventure/brush_armadillo");
            }
            return true;
        }
        return this.isScared() ? false : super.processInteract(player, hand);
    }

    public boolean brushOffScute() {
        if (this.isChild()) {
            return false;
        }
        if (!this.world.isRemote) {
            this.dropItem(ModItems.ARMADILLO_SCUTE.get(), 1);
        }
        GameEvent.post(this, GameEvent.MOB_INTERACT);
        this.playSound(ModSounds.ARMADILLO_BRUSH.get(), 1.0F, 1.0F);
        return true;
    }

    @Override
    public void ageUp(int seconds, boolean forced) {
        if (this.isChild() && forced) {
            this.playSound(ModSounds.ARMADILLO_EAT.get(), this.getSoundVolume(), this.getSoundPitch());
        }
        super.ageUp(seconds, forced);
    }

    @Override
    public void setInLove(@Nullable EntityPlayer player) {
        super.setInLove(player);
        this.playSound(ModSounds.ARMADILLO_EAT.get(), this.getSoundVolume(), this.getSoundPitch());
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return Later.is(stack, ModTags.ARMADILLO_FOOD);
    }

    @Nullable
    @Override
    public EntityAgeable createChild(EntityAgeable other) {
        return new ArmadilloEntity(this.world);
    }

    @Override
    public void setScaleForAge(boolean child) {
        this.setScale(child ? 0.6F : 1.0F);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setString("state", this.getState().name().toLowerCase(Locale.ROOT));
        tag.setInteger("scute_time", this.scuteTime);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        State saved = State.IDLE;
        for (State state : State.values()) {
            if (state.name().equalsIgnoreCase(tag.getString("state"))) {
                saved = state;
            }
        }
        this.switchToState(saved);
        if (tag.hasKey("scute_time")) {
            this.scuteTime = tag.getInteger("scute_time");
        }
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
    protected void playStepSound(BlockPos pos, Block block) {
        this.playSound(ModSounds.ARMADILLO_STEP.get(), 0.15F, 1.0F);
    }

    @Override
    public int getHorizontalFaceSpeed() {
        return this.isScared() ? 0 : 32;
    }

    @Override
    protected EntityBodyHelper createBodyHelper() {
        return new EntityBodyHelper(this) {
            @Override
            public void updateRenderAngles() {
                if (!ArmadilloEntity.this.isScared()) {
                    super.updateRenderAngles();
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
    private final class FleeHazardGoal extends EntityAIBase {
        private FleeHazardGoal() {
            this.setMutexBits(1);
        }

        @Override
        public boolean shouldExecute() {
            DamageSource last = ArmadilloEntity.this.getLastDamageSource();
            return last != null && isHazard(last);
        }

        @Override
        public boolean shouldContinueExecuting() {
            return ArmadilloEntity.this.panicTicks > 0;
        }

        @Override
        public void startExecuting() {
            ArmadilloEntity.this.panicTicks = 100 + ArmadilloEntity.this.rand.nextInt(20);
            ArmadilloEntity.this.rollOut();
            ArmadilloEntity.this.getNavigator().clearPath();
        }

        @Override
        public void updateTask() {
            if (ArmadilloEntity.this.getNavigator().noPath()) {
                Vec3d target = RandomPositionGenerator.findRandomTarget(ArmadilloEntity.this, 5, 4);
                if (target != null) {
                    ArmadilloEntity.this.getNavigator().tryMoveToXYZ(target.x, target.y, target.z, 2.0D);
                }
            }
        }
    }

    /** Stays rolled up while the danger lasts. */
    private final class BallUpGoal extends EntityAIBase {
        private int nextPeek;
        private boolean dangerWasNear;

        private BallUpGoal() {
            this.setMutexBits(7);
        }

        @Override
        public boolean shouldExecute() {
            return ArmadilloEntity.this.dangerTicks > 0 && ArmadilloEntity.this.onGround && ArmadilloEntity.this.canStayRolledUp();
        }

        @Override
        public boolean shouldContinueExecuting() {
            return ArmadilloEntity.this.isScared() && ArmadilloEntity.this.canStayRolledUp();
        }

        @Override
        public void startExecuting() {
            ArmadilloEntity.this.rollUp();
        }

        @Override
        public void resetTask() {
            if (!ArmadilloEntity.this.canStayRolledUp()) {
                ArmadilloEntity.this.rollOut();
            }
        }

        @Override
        public void updateTask() {
            ArmadilloEntity self = ArmadilloEntity.this;
            if (this.nextPeek > 0) {
                this.nextPeek--;
            }
            if (self.getState() == State.ROLLING && self.ticksInState > State.ROLLING.duration) {
                self.switchToState(State.SCARED);
                if (self.onGround) {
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
                if (this.nextPeek == 0 && self.onGround && near) {
                    self.world.setEntityState(self, PEEK_EVENT);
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
            return State.SCARED.duration + 100 + ArmadilloEntity.this.rand.nextInt(301);
        }
    }
}
