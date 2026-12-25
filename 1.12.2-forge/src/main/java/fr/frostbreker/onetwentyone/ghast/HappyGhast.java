package fr.frostbreker.onetwentyone.ghast;

import fr.frostbreker.onetwentyone.common.compat.AttributeModifierMap;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.leash.LeashHolder;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityBodyHelper;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityFlyHelper;
import net.minecraft.entity.ai.EntityLookHelper;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.play.server.SPacketEntityTeleport;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathNavigateFlying;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import javax.annotation.Nullable;

/** A gentle ghast. The little one walks the air behind players and animals, the grown one carries four players with a harness. */
public class HappyGhast extends EntityAnimal implements LeashHolder {
    public static final float BABY_SCALE = 0.2375F;
    private static final float SIZE = 4.0F;
    private static final int STILL_TICKS = 10;
    private static final int LOAD_GRACE_TICKS = 60;
    private static final int FAST_HEALING = 20;
    private static final int SLOW_HEALING = 600;
    private static final int CLOUD_BOTTOM = 192;
    private static final float TURN = 0.08F;
    private static final double[][] SEATS = {{0.0D, 1.7D}, {-1.7D, 0.0D}, {0.0D, -1.7D}, {1.7D, 0.0D}};
    private static final DataParameter<Boolean> HOLDS_ROPES = EntityDataManager.createKey(HappyGhast.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> STILL = EntityDataManager.createKey(HappyGhast.class, DataSerializers.BOOLEAN);
    private static final DataParameter<ItemStack> HARNESS = EntityDataManager.createKey(HappyGhast.class, DataSerializers.ITEM_STACK);
    private int ropeTicks;
    private int stillTicks;
    /** For which age the controls are made. */
    private boolean isMadeForChild;

    public HappyGhast(World level) {
        super(level);
        this.setSize(SIZE, SIZE);
        this.moveHelper = new GhastMoveControl(this);
        Later.setLookHelper(this, new GhastLookControl());
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return new AttributeModifierMap.MutableAttribute().add(SharedMonsterAttributes.MAX_HEALTH, 20.0D).add(SharedMonsterAttributes.FLYING_SPEED, 0.05D).add(SharedMonsterAttributes.MOVEMENT_SPEED, 0.05D)
                .add(SharedMonsterAttributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        createAttributes().apply(this);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(HOLDS_ROPES, false);
        this.dataManager.register(STILL, false);
        this.dataManager.register(HARNESS, ItemStack.EMPTY);
    }

    // ---- behavior ----

    @Override
    protected void initEntityAI() {
        if (this.isChild()) {
            this.tasks.addTask(0, new EntityAISwimming(this));
            this.tasks.addTask(1, new EntityAIPanic(this, 2.0D));
            this.tasks.addTask(2, new GhastlingGoals.Tempt(this));
            this.tasks.addTask(3, new GhastlingGoals.Follow(this));
            this.tasks.addTask(4, new EntityAIWander(this, 1.0D));
        } else {
            this.tasks.addTask(3, new EntityAISwimming(this) {
                @Override
                public boolean shouldExecute() {
                    return !HappyGhast.this.isHeldStill() && super.shouldExecute();
                }
            });
            this.tasks.addTask(4, new GhastFlightGoals.Tempt(this));
            this.tasks.addTask(5, new GhastFlightGoals.Wander(this));
        }
    }

    /** The little one and the grown one fly, look and think in different ways. */
    private void adaptToAge() {
        boolean baby = this.isChild();
        if (baby == this.isMadeForChild) {
            return;
        }
        this.isMadeForChild = baby;
        this.moveHelper = baby ? new EntityFlyHelper(this) : new GhastMoveControl(this);
        Later.setLookHelper(this, baby ? new EntityLookHelper(this) : new GhastLookControl());
        this.navigator = this.createNavigator(this.world);
        this.setNoGravity(false);
        if (!this.world.isRemote) {
            if (baby) {
                this.setStillTicks(0);
            }
            C.removeGoals(this.tasks, goal -> true);
            this.initEntityAI();
        }
    }

    @Override
    public void setGrowingAge(int age) {
        super.setGrowingAge(age);
        if (this.dataManager != null && this.moveHelper != null) {
            this.adaptToAge();
        }
    }

    @Override
    public void setScaleForAge(boolean child) {
        this.setScale(this.getScale());
    }

    @Override
    protected PathNavigate createNavigator(World level) {
        if (!this.isChild()) {
            return super.createNavigator(level);
        }
        PathNavigateFlying navigation = new PathNavigateFlying(this, level) {
            /** The game measures from the corner of a mob of this width, and would never leave the exact middle of a block. */
            @Override
            protected void pathFollow() {
                if (C.distanceToSqr(this.entity, this.currentPath.getPosition(this.entity)) < 0.01D) {
                    this.currentPath.incrementPathIndex();
                }
                if (!this.currentPath.isFinished()) {
                    super.pathFollow();
                }
            }
        };
        navigation.setCanOpenDoors(false);
        navigation.setCanFloat(true);
        return navigation;
    }

    @Override
    protected EntityBodyHelper createBodyHelper() {
        return new EntityBodyHelper(this) {
            @Override
            public void updateRenderAngles() {
                if (HappyGhast.this.isBeingRidden()) {
                    HappyGhast.this.rotationYawHead = HappyGhast.this.rotationYaw;
                    HappyGhast.this.renderYawOffset = HappyGhast.this.rotationYawHead;
                }
                super.updateRenderAngles();
            }
        };
    }

    @Override
    public float getBlockPathWeight(BlockPos pos) {
        return !this.world.isAirBlock(pos) ? 0.0F : this.world.isAirBlock(pos.down()) && !this.world.isAirBlock(pos.down(2)) ? 10.0F : 5.0F;
    }

    @Override
    protected void updateAITasks() {
        if (!this.getLeashed() && !this.isBeingRidden()) {
            int radius = !this.isChild() && !this.hasHarness() ? 64 : 32;
            if (!this.hasHome() || !C.closerThan(this.getHomePosition(), this.getPosition(), radius + 16) || radius != this.getMaximumHomeDistance()) {
                this.setHomePosAndDistance(this.getPosition(), radius);
            }
        }
        super.updateAITasks();
    }

    @Override
    public void onUpdate() {
        this.adaptToAge();
        super.onUpdate();
        if (this.world.isRemote) {
            return;
        }
        Later.allowFloating(this);
        if (this.ropeTicks > 0) {
            this.ropeTicks--;
        }
        this.dataManager.set(HOLDS_ROPES, this.ropeTicks > 0);
        if (this.stillTicks > 0) {
            this.setStillTicks(this.ticksExisted > LOAD_GRACE_TICKS ? this.stillTicks - 1 : this.stillTicks);
        }
        if (this.isPlayerOnTop()) {
            this.setStillTicks(STILL_TICKS);
        }
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!this.world.isRemote && this.isEntityAlive() && this.getHealth() < this.getMaxHealth()
                && this.ticksExisted % (this.isInClouds() || this.isUnderRainOrSnow() ? FAST_HEALING : SLOW_HEALING) == 0) {
            this.heal(1.0F);
        }
    }

    private boolean isInClouds() {
        AxisAlignedBB box = this.getEntityBoundingBox();
        return this.world.provider.isSurfaceWorld() && box.maxY >= CLOUD_BOTTOM && box.minY <= CLOUD_BOTTOM + 4;
    }

    private boolean isUnderRainOrSnow() {
        BlockPos pos = this.getPosition();
        return this.world.isRaining() && this.world.canSeeSky(pos) && this.world.getPrecipitationHeight(pos).getY() <= pos.getY()
                && (this.world.getBiome(pos).canRain() || this.world.getBiome(pos).getEnableSnow());
    }

    // ---- standing still under a player ----

    private void setStillTicks(int ticks) {
        if (this.stillTicks <= 0 && ticks > 0 && this.world instanceof WorldServer level) {
            level.getEntityTracker().sendToTracking(this, new SPacketEntityTeleport(this));
        }
        this.stillTicks = ticks;
        this.dataManager.set(STILL, ticks > 0);
    }

    public boolean isHeldStill() {
        return this.dataManager.get(STILL) || this.stillTicks > 0;
    }

    private boolean isPlayerOnTop() {
        AxisAlignedBB box = this.getEntityBoundingBox();
        AxisAlignedBB top = new AxisAlignedBB(box.minX - 1.0D, box.maxY - 1.0E-5D, box.minZ - 1.0D, box.maxX + 1.0D, box.maxY + (box.maxY - box.minY) / 2.0D, box.maxZ + 1.0D);
        for (EntityPlayer player : C.players(this.world)) {
            if (!player.isSpectator() && !(player.getLowestRidingEntity() instanceof HappyGhast) && top.contains(player.getLowestRidingEntity().getPositionVector())) {
                return true;
            }
        }
        return false;
    }

    /** A player can stand on a ghast that holds still. */
    @Override
    public @Nullable AxisAlignedBB getCollisionBoundingBox() {
        return !this.isChild() && this.isEntityAlive() && (this.isHeldStill() || this.world.isRemote && GhastClientHelper.isLocalPlayerAbove(this)) ? this.getEntityBoundingBox() : null;
    }

    @Override
    public @Nullable AxisAlignedBB getCollisionBox(Entity other) {
        return other instanceof HappyGhast ghast && !ghast.isChild() && ghast.isEntityAlive() && ghast.isBeingRidden() && !this.isRidingSameEntity(ghast) ? ghast.getEntityBoundingBox() : null;
    }

    // ---- flight ----

    @Override
    public void travel(float strafe, float vertical, float forward) {
        if (this.getControllingPassenger() instanceof EntityPlayer player && this.isEntityAlive()) {
            Vec3d input = this.getRiddenInput(player);
            this.tickRidden(player);
            if (this.canPassengerSteer()) {
                this.fly(input);
            } else {
                Later.swingLimbs(this);
                C.setDeltaMovement(this, Vec3d.ZERO);
                this.doBlockCollisions();
            }
        } else {
            this.fly(new Vec3d(strafe, vertical, forward));
        }
    }

    private void fly(Vec3d input) {
        float landMovementFactor = (float) this.getEntityAttribute(SharedMonsterAttributes.FLYING_SPEED).getAttributeValue() * 5.0F / 3.0F;
        if (this.isServerWorld() || this.canPassengerSteer()) {
            this.moveRelative((float) input.x, (float) input.y, (float) input.z, landMovementFactor);
            this.move(MoverType.SELF, this.motionX, this.motionY, this.motionZ);
            C.setDeltaMovement(this, C.getDeltaMovement(this).scale(this.isInWater() ? 0.8D : this.isInLava() ? 0.5D : 0.91D));
        }
        Later.swingLimbs(this);
    }

    /** The server would take a rider for a cheater if this vehicle had gravity. */
    @Override
    public boolean hasNoGravity() {
        return !this.isChild() || super.hasNoGravity();
    }

    @Override
    protected void updateFallState(double y, boolean onGround, IBlockState state, BlockPos pos) {
    }

    @Override
    public void fall(float distance, float multiplier) {
    }

    @Override
    public boolean isOnLadder() {
        return false;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return this.isChild() || super.canBreatheUnderwater();
    }

    // ---- riding ----

    @Override
    public boolean processInteract(EntityPlayer player, EnumHand hand) {
        if (!this.isChild() && !player.getHeldItem(hand).isEmpty()) {
            boolean result = player.getHeldItem(hand).interactWithEntity(player, this, hand);
            if (result) {
                return result;
            }
        }
        if (this.hasHarness() && !player.isSneaking()) {
            if (!this.world.isRemote) {
                player.startRiding(this);
            }
            return true;
        }
        return super.processInteract(player, hand);
    }

    @Override
    protected void addPassenger(Entity passenger) {
        if (!this.isBeingRidden()) {
            this.playForAll(ModSounds.HAPPY_GHAST_HARNESS_GOGGLES_DOWN.get());
        }
        super.addPassenger(passenger);
        if (!this.world.isRemote) {
            this.setStillTicks(this.isPlayerOnTop() ? Math.min(this.stillTicks, STILL_TICKS) : 0);
        }
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!this.world.isRemote) {
            this.setStillTicks(STILL_TICKS);
        }
        if (!this.isBeingRidden()) {
            Later.clearRestriction(this);
            this.playForAll(ModSounds.HAPPY_GHAST_HARNESS_GOGGLES_UP.get());
        }
    }

    private void playForAll(SoundEvent sound) {
        this.world.playSound(null, this.posX, this.posY, this.posZ, sound, this.getSoundCategory(), 1.0F, 1.0F);
    }

    @Override
    protected boolean canFitPassenger(Entity passenger) {
        return this.getPassengers().size() < SEATS.length;
    }

    @Override
    public void updatePassenger(Entity passenger) {
        int seat = this.getPassengers().indexOf(passenger);
        if (seat >= 0) {
            double[] place = SEATS[Math.min(seat, SEATS.length - 1)];
            Vec3d offset = new Vec3d(place[0], 0.0D, place[1]).scale(this.getScale()).rotateYaw(-this.renderYawOffset * Later.DEG_TO_RAD);
            passenger.setPosition(this.posX + offset.x, this.posY + this.height + passenger.getYOffset() - 0.25D, this.posZ + offset.z);
        }
    }

    @Override
    public boolean canBeSteered() {
        return this.getControllingPassenger() instanceof EntityPlayer;
    }

    @Nullable
    @Override
    public Entity getControllingPassenger() {
        return this.hasHarness() && !this.isHeldStill() && Later.firstPassenger(this) instanceof EntityPlayer player ? player : null;
    }

    private Vec3d getRiddenInput(EntityPlayer player) {
        double forward = 0.0D;
        double up = 0.0D;
        if (player.moveForward != 0.0F) {
            float pitch = player.rotationPitch * Later.DEG_TO_RAD;
            double way = player.moveForward < 0.0F ? -0.5D : 1.0D;
            forward = MathHelper.cos(pitch) * way;
            up = -MathHelper.sin(pitch) * way;
        }
        if (Later.isJumping(player)) {
            up += 0.5D;
        }
        return new Vec3d(player.moveStrafing, up, forward).scale(3.9D * this.getEntityAttribute(SharedMonsterAttributes.FLYING_SPEED).getAttributeValue());
    }

    private void tickRidden(EntityPlayer player) {
        float yaw = this.rotationYaw + MathHelper.wrapDegrees(player.rotationYaw - this.rotationYaw) * TURN;
        this.setRotation(yaw, player.rotationPitch * 0.5F);
        this.prevRotationYaw = this.renderYawOffset = this.rotationYawHead = yaw;
    }


    // ---- harness and ropes ----

    public ItemStack getHarness() {
        return this.dataManager.get(HARNESS);
    }

    public void setHarness(ItemStack harness) {
        this.dataManager.set(HARNESS, harness);
    }

    public boolean hasHarness() {
        return !this.getHarness().isEmpty();
    }

    @Override
    protected void dropEquipment(boolean wasRecentlyHit, int lootingModifier) {
        super.dropEquipment(wasRecentlyHit, lootingModifier);
        if (this.hasHarness()) {
            this.entityDropItem(this.getHarness(), 0.0F);
            this.setHarness(ItemStack.EMPTY);
        }
    }

    @Override
    public void holdFourRopes() {
        this.ropeTicks = 5;
    }

    public boolean holdsRopes() {
        return this.dataManager.get(HOLDS_ROPES);
    }

    /** Called when a leash pulls this ghast. */
    public void stopFlight() {
        if (this.moveHelper instanceof GhastMoveControl control) {
            control.halt();
        }
    }

    // ---- the rest ----

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return Later.is(stack, ChaseTheSkies.GHAST_FOOD);
    }

    @Nullable
    @Override
    public EntityAgeable createChild(EntityAgeable other) {
        return new HappyGhast(this.world);
    }

    public float getScale() {
        return this.isChild() ? BABY_SCALE : 1.0F;
    }

    @Override
    public float getEyeHeight() {
        return this.height * 0.65F;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    @Override
    protected void playStepSound(BlockPos pos, Block block) {
    }

    @Override
    public float getSoundPitch() {
        return 1.0F;
    }

    @Override
    public SoundCategory getSoundCategory() {
        return SoundCategory.NEUTRAL;
    }

    @Override
    public int getTalkInterval() {
        return super.getTalkInterval() * (this.isBeingRidden() ? 6 : 1);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isChild() ? ModSounds.GHASTLING_AMBIENT.get() : ModSounds.HAPPY_GHAST_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isChild() ? ModSounds.GHASTLING_HURT.get() : ModSounds.HAPPY_GHAST_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return this.isChild() ? ModSounds.GHASTLING_DEATH.get() : ModSounds.HAPPY_GHAST_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isChild() ? 1.0F : 4.0F;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("still_timeout", this.stillTicks);
        if (this.hasHarness()) {
            tag.setTag("body_armor_item", this.getHarness().writeToNBT(new NBTTagCompound()));
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.setHarness(new ItemStack(tag.getCompoundTag("body_armor_item")));
        this.setStillTicks(tag.getInteger("still_timeout"));
    }

    /** Looks where it flies, and turns to the nearest quarter while a player stands on it. */
    private final class GhastLookControl extends EntityLookHelper {
        private boolean hasWanted;
        private double wantedX;
        private double wantedZ;

        private GhastLookControl() {
            super(HappyGhast.this);
        }

        @Override
        public void setLookPositionWithEntity(Entity entity, float yawSpeed, float pitchSpeed) {
            this.setLookPosition(entity.posX, entity.posY, entity.posZ, yawSpeed, pitchSpeed);
        }

        @Override
        public void setLookPosition(double x, double y, double z, float yawSpeed, float pitchSpeed) {
            this.hasWanted = true;
            this.wantedX = x;
            this.wantedZ = z;
        }

        @Override
        public void onUpdateLook() {
            HappyGhast ghast = HappyGhast.this;
            if (ghast.isHeldStill()) {
                ghast.rotationYaw = Math.round(ghast.rotationYaw / 90.0F) * 90.0F;
                ghast.setRotationYawHead(ghast.rotationYaw);
            } else if (this.hasWanted) {
                this.hasWanted = false;
                this.face(this.wantedX - ghast.posX, this.wantedZ - ghast.posZ);
                ghast.rotationYawHead = ghast.renderYawOffset;
            } else {
                this.face(C.getDeltaMovement(ghast).x, C.getDeltaMovement(ghast).z);
            }
        }

        private void face(double x, double z) {
            HappyGhast.this.rotationYaw = -((float) MathHelper.atan2(x, z)) * Later.RAD_TO_DEG;
            HappyGhast.this.renderYawOffset = HappyGhast.this.rotationYaw;
        }
    }
}
