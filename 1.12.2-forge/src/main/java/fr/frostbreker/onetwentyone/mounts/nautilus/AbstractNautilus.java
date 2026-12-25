package fr.frostbreker.onetwentyone.mounts.nautilus;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.AttributeModifierMap;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.ParticleTypes;
import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.compat.ai.SmoothSwimmingMoveControl;
import fr.frostbreker.onetwentyone.compat.ai.SwimmingLook;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.menu.GuiHandler;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.Block;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IJumpingMount;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathNavigateSwimmer;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

/** What the living nautilus and the zombie one share: a mount of the seas with a saddle, an armor and a dash. */
public abstract class AbstractNautilus extends EntityTameable implements IJumpingMount {
    public static final int SADDLE_SLOT = 0;
    public static final int ARMOR_SLOT = 1;
    private static final int DASH_COOLDOWN = 40;
    private static final DataParameter<Boolean> DASH = EntityDataManager.createKey(AbstractNautilus.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> SADDLED = EntityDataManager.createKey(AbstractNautilus.class, DataSerializers.BOOLEAN);

    final InventoryBasic inventory = new InventoryBasic("nautilus", false, 2);
    private int dashCooldown;
    private float pendingDash;
    /** Ticks before the next hunt and the next charge. */
    int huntPause;
    int chargePause;
    private @Nullable EntityLivingBase enemy;
    private int anger;

    protected AbstractNautilus(World level) {
        super(level);
        this.setSize(0.875F, 0.95F);
        this.moveHelper = new SmoothSwimmingMoveControl(this, 85, 10, 0.011F, 0.0F, true);
        Later.setLookHelper(this, new SwimmingLook(this, 10));
        this.setPathPriority(PathNodeType.WATER, 0.0F);
        this.setDropChance(EntityEquipmentSlot.CHEST, 0.0F);
        this.inventory.addInventoryChangeListener(container -> this.wearInventory());
        this.huntPause = NautilusMind.pause(this.rand);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return new AttributeModifierMap.MutableAttribute().add(SharedMonsterAttributes.MAX_HEALTH, 15.0D).add(SharedMonsterAttributes.MOVEMENT_SPEED, 1.0D).add(SharedMonsterAttributes.ATTACK_DAMAGE, 3.0D)
                .add(SharedMonsterAttributes.KNOCKBACK_RESISTANCE, 0.3D);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        createAttributes().apply(this);
    }

    @Override
    protected void initEntityAI() {
        NautilusMind.learn(this, true);
    }

    @Override
    public boolean getCanSpawnHere() {
        int sea = this.world.getSeaLevel();
        BlockPos pos = new BlockPos(this);
        return MountsOfMayhem.isEnabled() && pos.getY() >= sea - 25 && pos.getY() <= sea - 5 && C.isWaterAt(this.world, pos.down()) && C.isWaterAt(this.world, pos.up());
    }

    protected abstract SoundEvent getDashSound();

    protected abstract SoundEvent getDashReadySound();

    protected abstract SoundEvent getMealSound();

    // ---- equipment ----

    public IInventory getInventory() {
        return this.inventory;
    }

    public ItemStack getArmor() {
        return this.getItemStackFromSlot(EntityEquipmentSlot.CHEST);
    }

    /** The client learns the armor as a chestplate and the saddle as a flag. */
    private void wearInventory() {
        if (!this.world.isRemote) {
            boolean saddled = !this.inventory.getStackInSlot(SADDLE_SLOT).isEmpty();
            if (saddled && !this.isHorseSaddled() && this.ticksExisted > 20) {
                this.playSound((C.isUnderWater(this) ? ModSounds.NAUTILUS_SADDLE_UNDERWATER_EQUIP : ModSounds.NAUTILUS_SADDLE_EQUIP).get(), 0.5F, 1.0F);
            }
            this.dataManager.set(SADDLED, saddled);
            ItemStack armor = this.inventory.getStackInSlot(ARMOR_SLOT);
            if (!ItemStack.areItemStacksEqual(armor, this.getArmor())) {
                if (!armor.isEmpty() && this.ticksExisted > 20) {
                    this.playSound(ModSounds.ARMOR_EQUIP_NAUTILUS.get(), 1.0F, 1.0F);
                }
                this.setItemStackToSlot(EntityEquipmentSlot.CHEST, armor.copy());
            }
        }
    }

    public boolean canBeEquipped() {
        return this.isEntityAlive() && !this.isChild() && this.isTamed();
    }

    public void equipSaddle() {
        this.inventory.setInventorySlotContents(SADDLE_SLOT, new ItemStack(Items.SADDLE));
    }

    public boolean isHorseSaddled() {
        return this.dataManager.get(SADDLED);
    }

    public void openCustomInventoryScreen(EntityPlayer player) {
        if (player instanceof EntityPlayerMP && (!this.isBeingRidden() || this.isPassenger(player)) && this.isTamed()) {
            player.openGui(OneTwentyOneMod.instance, GuiHandler.NAUTILUS, this.world, this.getEntityId(), 0, 0);
        }
    }

    @Override
    public boolean replaceItemInInventory(int slot, ItemStack stack) {
        if (slot == 400 || slot == 401) {
            this.inventory.setInventorySlotContents(slot - 400, stack);
            return true;
        }
        return super.replaceItemInInventory(slot, stack);
    }

    @Override
    protected void dropEquipment(boolean wasRecentlyHit, int lootingModifier) {
        super.dropEquipment(wasRecentlyHit, lootingModifier);
        for (int slot = 0; slot < this.inventory.getSizeInventory(); slot++) {
            ItemStack stack = this.inventory.removeStackFromSlot(slot);
            if (!stack.isEmpty() && !EnchantmentHelper.hasVanishingCurse(stack)) {
                this.entityDropItem(stack, 0.0F);
            }
        }
    }

    // ---- data ----

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(DASH, false);
        this.dataManager.register(SADDLED, false);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        if (!this.inventory.getStackInSlot(SADDLE_SLOT).isEmpty()) {
            tag.setTag("SaddleItem", this.inventory.getStackInSlot(SADDLE_SLOT).writeToNBT(new NBTTagCompound()));
        }
        if (!this.inventory.getStackInSlot(ARMOR_SLOT).isEmpty()) {
            tag.setTag("ArmorItem", this.inventory.getStackInSlot(ARMOR_SLOT).writeToNBT(new NBTTagCompound()));
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.inventory.setInventorySlotContents(SADDLE_SLOT, new ItemStack(tag.getCompoundTag("SaddleItem")));
        this.inventory.setInventorySlotContents(ARMOR_SLOT, new ItemStack(tag.getCompoundTag("ArmorItem")));
        this.setDropChance(EntityEquipmentSlot.CHEST, 0.0F);
    }

    @Override
    public void notifyDataManagerChange(DataParameter<?> key) {
        if (!this.firstUpdate && DASH.equals(key) && this.dashCooldown == 0) {
            this.dashCooldown = DASH_COOLDOWN;
        }
        super.notifyDataManagerChange(key);
    }

    // ---- swimming ----

    @Override
    protected PathNavigate createNavigator(World level) {
        return new PathNavigateSwimmer(this, level);
    }

    @Override
    public boolean isPushedByWater() {
        return false;
    }

    @Override
    public float getBlockPathWeight(BlockPos pos) {
        return 0.0F;
    }

    @Override
    public boolean isNotColliding() {
        return this.world.checkNoEntityCollision(this.getEntityBoundingBox(), this) && this.world.getCollisionBoxes(this, this.getEntityBoundingBox()).isEmpty();
    }

    /** The horses of this version throw their riders off under water. */
    @Override
    public boolean shouldDismountInWater(Entity rider) {
        return false;
    }

    @Override
    public void travel(float strafe, float vertical, float forward) {
        if (this.getControllingPassenger() instanceof EntityPlayer player && this.isEntityAlive()) {
            Vec3d input = this.getRiddenInput(player);
            this.tickRidden(player);
            if (this.canPassengerSteer()) {
                this.setAIMoveSpeed(this.getRiddenSpeed());
                this.swim(input);
            } else {
                Later.swingLimbs(this);
                C.setDeltaMovement(this, Vec3d.ZERO);
                this.doBlockCollisions();
            }
        } else {
            this.swim(new Vec3d(strafe, vertical, forward));
        }
    }

    private void swim(Vec3d way) {
        if ((this.isServerWorld() || this.canPassengerSteer()) && this.isInWater()) {
            this.moveRelative((float) way.x, (float) way.y, (float) way.z, this.getAIMoveSpeed());
            this.move(MoverType.SELF, this.motionX, this.motionY, this.motionZ);
            C.setDeltaMovement(this, C.getDeltaMovement(this).scale(0.9D));
            Later.swingLimbs(this);
        } else {
            super.travel((float) way.x, (float) way.y, (float) way.z);
        }
    }

    @Override
    protected void playStepSound(BlockPos pos, Block block) {
    }

    /** A tame nautilus stays near the place where it was left. */
    @Override
    protected void updateAITasks() {
        if (!this.getLeashed() && !this.isBeingRidden() && this.isTamed()) {
            int radius = !this.isChild() && !this.isHorseSaddled() ? 32 : 16;
            if (!this.hasHome() || !C.closerThan(this.getHomePosition(), this.getPosition(), radius + 8) || radius != this.getMaximumHomeDistance()) {
                this.setHomePosAndDistance(this.getPosition(), radius);
            }
        }
        super.updateAITasks();
        NautilusMind.think(this);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!this.world.isRemote) {
            Later.allowFloating(this);
        }
        if (!this.world.isRemote && Later.firstPassenger(this) instanceof EntityPlayer player
                && (!player.isPotionActive(MountsOfMayhem.BREATH_OF_THE_NAUTILUS.get()) || this.world.getTotalWorldTime() % 40L == 0L)) {
            player.addPotionEffect(new PotionEffect(MountsOfMayhem.BREATH_OF_THE_NAUTILUS.get(), 60, 0, true, true));
        }
        if (this.isDashing() && this.dashCooldown < DASH_COOLDOWN - 5) {
            this.setDashing(false);
        }
        if (this.dashCooldown > 0 && --this.dashCooldown == 0) {
            this.playSound(this.getDashReadySound(), this.getSoundVolume(), this.getSoundPitch());
        }
        if (this.isInWater() && this.world.isRemote) {
            this.blowBubbles();
        }
    }

    private void blowBubbles() {
        double landMovementFactor = C.getDeltaMovement(this).length();
        if (this.rand.nextFloat() < MathHelper.clamp(landMovementFactor * 2.0D, 0.15D, 1.0D)) {
            Vec3d front = this.getVectorForRotation(MathHelper.clamp(this.rotationPitch, -10.0F, 10.0F), this.rotationYaw);
            double spread = this.rand.nextDouble() * 0.8D * (1.0D + landMovementFactor);
            C.addParticle(this.world, ParticleTypes.BUBBLE, this.posX - front.x * 1.1D, this.posY - front.y + 0.25D, this.posZ - front.z * 1.1D,
                    (this.rand.nextFloat() - 0.5D) * spread, (this.rand.nextFloat() - 0.5D) * spread, (this.rand.nextFloat() - 0.5D) * spread);
        }
    }

    // ---- riding ----

    @Override
    protected boolean canFitPassenger(Entity passenger) {
        return !this.isBeingRidden();
    }

    @Override
    public boolean canBeSteered() {
        return this.getControllingPassenger() instanceof EntityPlayer;
    }

    @Nullable
    @Override
    public Entity getControllingPassenger() {
        return Later.firstPassenger(this) instanceof EntityPlayer player && !this.isHorseSaddled() ? null : Later.firstPassenger(this);
    }

    @Override
    public double getMountedYOffset() {
        return 0.8875D;
    }

    private Vec3d getRiddenInput(EntityPlayer player) {
        if (player.moveForward == 0.0F) {
            return new Vec3d(player.moveStrafing, 0.0D, 0.0D);
        }
        float power = player.moveForward < 0.0F ? -0.5F : 1.0F;
        return new Vec3d(player.moveStrafing, -MathHelper.sin(player.rotationPitch * Later.DEG_TO_RAD) * power, MathHelper.cos(player.rotationPitch * Later.DEG_TO_RAD) * power);
    }

    private void tickRidden(EntityPlayer player) {
        float yaw = this.rotationYaw;
        yaw += MathHelper.wrapDegrees(player.rotationYaw - yaw) * 0.5F;
        this.setRotation(yaw, player.rotationPitch * 0.5F);
        this.prevRotationYaw = this.renderYawOffset = this.rotationYawHead = yaw;
        if (this.canPassengerSteer()) {
            if (this.pendingDash > 0.0F) {
                double power = (this.isInWater() ? 1.2D : 0.5D) * this.pendingDash * this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).getAttributeValue();
                C.setDeltaMovement(this, C.getDeltaMovement(this).add(player.getLookVec().scale(power)));
                this.dashCooldown = DASH_COOLDOWN;
                this.setDashing(true);
                this.isAirBorne = true;
            }
            this.pendingDash = 0.0F;
        }
    }

    private float getRiddenSpeed() {
        return (this.isInWater() ? 0.0325F : 0.02F) * (float) this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).getAttributeValue();
    }

    public boolean isDashing() {
        return this.dataManager.get(DASH);
    }

    private void setDashing(boolean dashing) {
        this.dataManager.set(DASH, dashing);
    }

    @Override
    public boolean canJump() {
        return this.isHorseSaddled();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void setJumpPower(int power) {
        if (this.isHorseSaddled() && this.dashCooldown <= 0) {
            this.pendingDash = power >= 90 ? 1.0F : 0.4F + 0.4F * Math.max(0, power) / 90.0F;
        }
    }

    @Override
    public void handleStartJump(int power) {
        if (this.dashCooldown > 0) {
            return;
        }
        this.playSound(this.getDashSound(), this.getSoundVolume(), this.getSoundPitch());
        GameEvent.post(this, GameEvent.RAVAGER_ROAR);
        this.setDashing(true);
    }

    @Override
    public void handleStopJump() {
    }

    public int getDashCooldown() {
        return this.dashCooldown;
    }

    // ---- care ----

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return Later.is(stack, this.isTamed() || this.isChild() ? MountsOfMayhem.NAUTILUS_FOOD : MountsOfMayhem.NAUTILUS_TAMING_ITEMS);
    }

    @Override
    protected void consumeItemFromStack(EntityPlayer player, ItemStack stack) {
        if (Later.is(stack, MountsOfMayhem.NAUTILUS_BUCKET_FOOD)) {
            EnumHand hand = player.getHeldItemMainhand() == stack ? EnumHand.MAIN_HAND : EnumHand.OFF_HAND;
            if (!player.capabilities.isCreativeMode) {
                player.setHeldItem(hand, new ItemStack(Items.WATER_BUCKET));
            }
        } else {
            super.consumeItemFromStack(player, stack);
        }
    }

    @Override
    public boolean processInteract(EntityPlayer player, EnumHand hand) {
        this.enablePersistence();
        ItemStack stack = player.getHeldItem(hand);
        if (this.isChild()) {
            return super.processInteract(player, hand);
        }
        boolean client = this.world.isRemote;
        if (this.isTamed() && player.isSneaking()) {
            this.openCustomInventoryScreen(player);
            return true;
        }
        boolean food = this.isBreedingItem(stack);
        if (food && !this.isTamed()) {
            if (!client) {
                this.consumeItemFromStack(player, stack);
                boolean tamed = this.rand.nextInt(3) == 0 && !ForgeEventFactory.onAnimalTame(this, player);
                if (tamed) {
                    this.setTamedBy(player);
                    this.navigator.clearPath();
                }
                this.world.setEntityState(this, (byte) (tamed ? 7 : 6));
                this.playSound(this.getMealSound(), 1.0F, 1.0F);
            }
            return true;
        }
        if (food && this.getHealth() < this.getMaxHealth()) {
            if (!client) {
                this.heal(stack.getItem() instanceof ItemFood meal ? 2.0F * meal.getHealAmount(stack) : 1.0F);
                this.consumeItemFromStack(player, stack);
                this.playSound(this.getMealSound(), 1.0F, 1.0F);
            }
            return true;
        }
        if (this.isTamed() && stack.getItem() == Items.SADDLE && !this.isHorseSaddled()) {
            if (!client) {
                this.inventory.setInventorySlotContents(SADDLE_SLOT, stack.splitStack(1));
            }
            return true;
        }
        if (!stack.isEmpty()) {
            boolean result = stack.interactWithEntity(player, this, hand);
            if (result) {
                return result;
            }
        }
        if (this.isTamed() && !food) {
            if (!client) {
                player.startRiding(this);
                Later.clearRestriction(this);
            }
            return true;
        }
        return super.processInteract(player, hand);
    }

    @Override
    protected boolean canDespawn() {
        return !this.isTamed();
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        boolean hurt = super.attackEntityFrom(source, amount);
        if (hurt && !this.world.isRemote && source.getTrueSource() instanceof EntityLivingBase attacker) {
            this.getAngryAt(attacker);
        }
        return hurt;
    }

    @Override
    public boolean isPotionApplicable(PotionEffect effect) {
        return effect.getPotion() != MobEffects.POISON && super.isPotionApplicable(effect);
    }

    private void getAngryAt(EntityLivingBase attacker) {
        if (Later.canAttackUnseen(this, attacker)) {
            this.enemy = attacker;
            this.anger = NautilusMind.ANGER;
        }
    }

    /** Who hurt this nautilus some seconds ago. */
    @Nullable EntityLivingBase getEnemy() {
        return this.anger > 0 && this.enemy != null && this.enemy.isEntityAlive() ? this.enemy : null;
    }

    void calmDown() {
        this.anger = Math.max(0, this.anger - 1);
        this.huntPause = Math.max(0, this.huntPause - 1);
        this.chargePause = Math.max(0, this.chargePause - 1);
    }

    protected boolean isAggravated() {
        return this.getEnemy() != null || this.getAttackTarget() != null;
    }

    @Override
    public boolean canBeLeashedTo(EntityPlayer player) {
        return super.canBeLeashedTo(player) && !this.isAggravated();
    }

    @Override
    public boolean canMateWith(EntityAnimal other) {
        return other != this && other.getClass() == this.getClass() && this.isInLove() && other.isInLove();
    }
}
