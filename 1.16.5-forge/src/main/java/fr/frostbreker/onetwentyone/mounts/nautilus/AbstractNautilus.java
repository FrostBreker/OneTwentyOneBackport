package fr.frostbreker.onetwentyone.mounts.nautilus;

import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.compat.ai.SmoothSwimmingMoveControl;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.IEquipable;
import net.minecraft.entity.IJumpingMount;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.brain.memory.MemoryModuleType;
import net.minecraft.entity.ai.controller.DolphinLookController;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.container.SimpleNamedContainerProvider;
import net.minecraft.item.Food;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.pathfinding.SwimmerPathNavigator;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.DrinkHelper;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.IWorld;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.fml.network.NetworkHooks;

import javax.annotation.Nullable;
import java.util.Random;

/** What the living nautilus and the zombie one share: a mount of the seas with a saddle, an armor and a dash. */
public abstract class AbstractNautilus extends TameableEntity implements IJumpingMount, IEquipable {
    public static final int SADDLE_SLOT = 0;
    public static final int ARMOR_SLOT = 1;
    private static final int DASH_COOLDOWN = 40;
    private static final DataParameter<Boolean> DASH = EntityDataManager.defineId(AbstractNautilus.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> SADDLED = EntityDataManager.defineId(AbstractNautilus.class, DataSerializers.BOOLEAN);

    final Inventory inventory = new Inventory(2);
    private int dashCooldown;
    private float pendingDash;

    protected AbstractNautilus(EntityType<? extends AbstractNautilus> type, World level) {
        super(type, level);
        this.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.011F, 0.0F, true);
        this.lookControl = new DolphinLookController(this, 10);
        this.setPathfindingMalus(PathNodeType.WATER, 0.0F);
        this.setDropChance(EquipmentSlotType.CHEST, 0.0F);
        this.inventory.addListener(container -> this.wearInventory());
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MobEntity.createMobAttributes().add(Attributes.MAX_HEALTH, 15.0D).add(Attributes.MOVEMENT_SPEED, 1.0D).add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3D);
    }

    public static boolean canSpawn(EntityType<? extends AbstractNautilus> type, IWorld level, SpawnReason reason, BlockPos pos, Random random) {
        int sea = level.getSeaLevel();
        return pos.getY() >= sea - 25 && pos.getY() <= sea - 5 && level.getFluidState(pos.below()).is(FluidTags.WATER) && level.getBlockState(pos.above()).is(Blocks.WATER);
    }

    protected abstract SoundEvent getDashSound();

    protected abstract SoundEvent getDashReadySound();

    protected abstract SoundEvent getMealSound();

    // ---- equipment ----

    public IInventory getInventory() {
        return this.inventory;
    }

    public ItemStack getArmor() {
        return this.getItemBySlot(EquipmentSlotType.CHEST);
    }

    /** The client learns the armor as a chestplate and the saddle as a flag. */
    private void wearInventory() {
        if (!this.level.isClientSide) {
            boolean saddled = !this.inventory.getItem(SADDLE_SLOT).isEmpty();
            if (saddled && !this.isSaddled() && this.tickCount > 20) {
                this.playSound((this.isUnderWater() ? ModSounds.NAUTILUS_SADDLE_UNDERWATER_EQUIP : ModSounds.NAUTILUS_SADDLE_EQUIP).get(), 0.5F, 1.0F);
            }
            this.entityData.set(SADDLED, saddled);
            ItemStack armor = this.inventory.getItem(ARMOR_SLOT);
            if (!ItemStack.matches(armor, this.getArmor())) {
                if (!armor.isEmpty() && this.tickCount > 20) {
                    this.playSound(ModSounds.ARMOR_EQUIP_NAUTILUS.get(), 1.0F, 1.0F);
                }
                this.setItemSlot(EquipmentSlotType.CHEST, armor.copy());
            }
        }
    }

    public boolean canBeEquipped() {
        return this.isAlive() && !this.isBaby() && this.isTame();
    }

    @Override
    public boolean isSaddleable() {
        return this.canBeEquipped();
    }

    @Override
    public void equipSaddle(@Nullable SoundCategory source) {
        this.inventory.setItem(SADDLE_SLOT, new ItemStack(Items.SADDLE));
    }

    @Override
    public boolean isSaddled() {
        return this.entityData.get(SADDLED);
    }

    public void openCustomInventoryScreen(PlayerEntity player) {
        if (player instanceof ServerPlayerEntity server && (!this.isVehicle() || this.hasPassenger(player)) && this.isTame()) {
            NetworkHooks.openGui(server, new SimpleNamedContainerProvider((id, bag, viewer) -> new NautilusMenu(id, bag, this), this.getDisplayName()), buf -> buf.writeVarInt(this.getId()));
        }
    }

    @Override
    public boolean setSlot(int slot, ItemStack stack) {
        if (slot == 400 || slot == 401) {
            this.inventory.setItem(slot - 400, stack);
            return true;
        }
        return super.setSlot(slot, stack);
    }

    @Override
    protected void dropEquipment() {
        super.dropEquipment();
        for (ItemStack stack : this.inventory.removeAllItems()) {
            if (!EnchantmentHelper.hasVanishingCurse(stack)) {
                this.spawnAtLocation(stack);
            }
        }
    }

    // ---- data ----

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DASH, false);
        this.entityData.define(SADDLED, false);
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        if (!this.inventory.getItem(SADDLE_SLOT).isEmpty()) {
            tag.put("SaddleItem", this.inventory.getItem(SADDLE_SLOT).save(new CompoundNBT()));
        }
        if (!this.inventory.getItem(ARMOR_SLOT).isEmpty()) {
            tag.put("ArmorItem", this.inventory.getItem(ARMOR_SLOT).save(new CompoundNBT()));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        this.inventory.setItem(SADDLE_SLOT, ItemStack.of(tag.getCompound("SaddleItem")));
        this.inventory.setItem(ARMOR_SLOT, ItemStack.of(tag.getCompound("ArmorItem")));
        this.setDropChance(EquipmentSlotType.CHEST, 0.0F);
    }

    @Override
    public void onSyncedDataUpdated(DataParameter<?> key) {
        if (!this.firstTick && DASH.equals(key) && this.dashCooldown == 0) {
            this.dashCooldown = DASH_COOLDOWN;
        }
        super.onSyncedDataUpdated(key);
    }

    // ---- swimming ----

    @Override
    protected PathNavigator createNavigation(World level) {
        return new SwimmerPathNavigator(this, level);
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, IWorldReader level) {
        return 0.0F;
    }

    @Override
    public boolean checkSpawnObstruction(IWorldReader level) {
        return level.isUnobstructed(this);
    }

    /** The horses of this version throw their riders off under water. */
    @Override
    public boolean rideableUnderWater() {
        return true;
    }

    @Override
    public void travel(Vector3d way) {
        if (this.getControllingPassenger() instanceof PlayerEntity player && this.isAlive()) {
            Vector3d input = this.getRiddenInput(player);
            this.tickRidden(player);
            if (this.isControlledByLocalInstance()) {
                this.setSpeed(this.getRiddenSpeed());
                this.swim(input);
            } else {
                this.calculateEntityAnimation(this, false);
                this.setDeltaMovement(Vector3d.ZERO);
                this.checkInsideBlocks();
            }
        } else {
            this.swim(way);
        }
    }

    private void swim(Vector3d way) {
        if ((this.isEffectiveAi() || this.isControlledByLocalInstance()) && this.isInWater()) {
            this.moveRelative(this.getSpeed(), way);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9D));
            this.calculateEntityAnimation(this, false);
        } else {
            super.travel(way);
        }
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }

    /** A tame nautilus stays near the place where it was left. */
    @Override
    protected void customServerAiStep() {
        if (!this.isLeashed() && !this.isVehicle() && this.isTame()) {
            int radius = !this.isBaby() && !this.isSaddled() ? 32 : 16;
            if (!this.hasRestriction() || !this.getRestrictCenter().closerThan(this.blockPosition(), radius + 8) || radius != this.getRestrictRadius()) {
                this.restrictTo(this.blockPosition(), radius);
            }
        }
        super.customServerAiStep();
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level.isClientSide && Later.firstPassenger(this) instanceof PlayerEntity player
                && (!player.hasEffect(MountsOfMayhem.BREATH_OF_THE_NAUTILUS.get()) || this.level.getGameTime() % 40L == 0L)) {
            player.addEffect(new EffectInstance(MountsOfMayhem.BREATH_OF_THE_NAUTILUS.get(), 60, 0, true, true, true));
        }
        if (this.isDashing() && this.dashCooldown < DASH_COOLDOWN - 5) {
            this.setDashing(false);
        }
        if (this.dashCooldown > 0 && --this.dashCooldown == 0) {
            this.playSound(this.getDashReadySound(), this.getSoundVolume(), this.getVoicePitch());
        }
        if (this.isInWater() && this.level.isClientSide) {
            this.blowBubbles();
        }
    }

    private void blowBubbles() {
        double speed = this.getDeltaMovement().length();
        if (this.random.nextFloat() < MathHelper.clamp(speed * 2.0D, 0.15D, 1.0D)) {
            Vector3d front = this.calculateViewVector(MathHelper.clamp(this.xRot, -10.0F, 10.0F), this.yRot);
            double spread = this.random.nextDouble() * 0.8D * (1.0D + speed);
            this.level.addParticle(ParticleTypes.BUBBLE, this.getX() - front.x * 1.1D, this.getY() - front.y + 0.25D, this.getZ() - front.z * 1.1D,
                    (this.random.nextFloat() - 0.5D) * spread, (this.random.nextFloat() - 0.5D) * spread, (this.random.nextFloat() - 0.5D) * spread);
        }
    }

    // ---- riding ----

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return !this.isVehicle();
    }

    @Override
    public boolean canBeControlledByRider() {
        return this.getControllingPassenger() instanceof PlayerEntity;
    }

    @Nullable
    @Override
    public Entity getControllingPassenger() {
        return this.isSaddled() && Later.firstPassenger(this) instanceof PlayerEntity player ? player : super.getControllingPassenger();
    }

    @Override
    public double getPassengersRidingOffset() {
        return 0.8875D;
    }

    private Vector3d getRiddenInput(PlayerEntity player) {
        if (player.zza == 0.0F) {
            return new Vector3d(player.xxa, 0.0D, 0.0D);
        }
        float power = player.zza < 0.0F ? -0.5F : 1.0F;
        return new Vector3d(player.xxa, -MathHelper.sin(player.xRot * Later.DEG_TO_RAD) * power, MathHelper.cos(player.xRot * Later.DEG_TO_RAD) * power);
    }

    private void tickRidden(PlayerEntity player) {
        float yaw = this.yRot;
        yaw += MathHelper.wrapDegrees(player.yRot - yaw) * 0.5F;
        this.setRot(yaw, player.xRot * 0.5F);
        this.yRotO = this.yBodyRot = this.yHeadRot = yaw;
        if (this.isControlledByLocalInstance()) {
            if (this.pendingDash > 0.0F) {
                double power = (this.isInWater() ? 1.2D : 0.5D) * this.pendingDash * this.getAttributeValue(Attributes.MOVEMENT_SPEED) * this.getBlockSpeedFactor();
                this.setDeltaMovement(this.getDeltaMovement().add(player.getLookAngle().scale(power)));
                this.dashCooldown = DASH_COOLDOWN;
                this.setDashing(true);
                this.hasImpulse = true;
            }
            this.pendingDash = 0.0F;
        }
    }

    private float getRiddenSpeed() {
        return (this.isInWater() ? 0.0325F : 0.02F) * (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED);
    }

    public boolean isDashing() {
        return this.entityData.get(DASH);
    }

    private void setDashing(boolean dashing) {
        this.entityData.set(DASH, dashing);
    }

    @Override
    public boolean canJump() {
        return this.isSaddled();
    }

    @Override
    public void onPlayerJump(int power) {
        if (this.isSaddled() && this.dashCooldown <= 0) {
            this.pendingDash = power >= 90 ? 1.0F : 0.4F + 0.4F * Math.max(0, power) / 90.0F;
        }
    }

    @Override
    public void handleStartJump(int power) {
        if (this.dashCooldown > 0) {
            return;
        }
        this.playSound(this.getDashSound(), this.getSoundVolume(), this.getVoicePitch());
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
    public boolean isFood(ItemStack stack) {
        return Later.is(stack, this.isTame() || this.isBaby() ? MountsOfMayhem.NAUTILUS_FOOD : MountsOfMayhem.NAUTILUS_TAMING_ITEMS);
    }

    @Override
    protected void usePlayerItem(PlayerEntity player, ItemStack stack) {
        if (Later.is(stack, MountsOfMayhem.NAUTILUS_BUCKET_FOOD)) {
            Hand hand = player.getMainHandItem() == stack ? Hand.MAIN_HAND : Hand.OFF_HAND;
            player.setItemInHand(hand, DrinkHelper.createFilledResult(stack, player, new ItemStack(Items.WATER_BUCKET)));
        } else {
            super.usePlayerItem(player, stack);
        }
    }

    @Override
    public ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        this.setPersistenceRequired();
        ItemStack stack = player.getItemInHand(hand);
        if (this.isBaby()) {
            return super.mobInteract(player, hand);
        }
        boolean client = this.level.isClientSide;
        if (this.isTame() && player.isSecondaryUseActive()) {
            this.openCustomInventoryScreen(player);
            return ActionResultType.sidedSuccess(client);
        }
        boolean food = this.isFood(stack);
        if (food && !this.isTame()) {
            if (!client) {
                this.usePlayerItem(player, stack);
                boolean tamed = this.random.nextInt(3) == 0 && !ForgeEventFactory.onAnimalTame(this, player);
                if (tamed) {
                    this.tame(player);
                    this.navigation.stop();
                }
                this.level.broadcastEntityEvent(this, (byte) (tamed ? 7 : 6));
                this.playSound(this.getMealSound(), 1.0F, 1.0F);
            }
            return ActionResultType.sidedSuccess(client);
        }
        if (food && this.getHealth() < this.getMaxHealth()) {
            if (!client) {
                Food meal = stack.getItem().getFoodProperties();
                this.heal(meal == null ? 1.0F : 2.0F * meal.getNutrition());
                this.usePlayerItem(player, stack);
                this.playSound(this.getMealSound(), 1.0F, 1.0F);
            }
            return ActionResultType.sidedSuccess(client);
        }
        if (!stack.isEmpty()) {
            ActionResultType result = stack.interactLivingEntity(player, this, hand);
            if (result.consumesAction()) {
                return result;
            }
        }
        if (this.isTame() && !food) {
            if (!client) {
                player.startRiding(this);
                Later.clearRestriction(this);
            }
            return ActionResultType.sidedSuccess(client);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return !this.isTame();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && !this.level.isClientSide && source.getEntity() instanceof LivingEntity attacker) {
            NautilusMind.getAngryAt(this, attacker);
        }
        return hurt;
    }

    @Override
    public boolean canBeAffected(EffectInstance effect) {
        return effect.getEffect() != Effects.POISON && super.canBeAffected(effect);
    }

    protected boolean isAggravated() {
        return this.getBrain().hasMemoryValue(MemoryModuleType.ANGRY_AT) || this.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET);
    }

    @Override
    public boolean canBeLeashed(PlayerEntity player) {
        return super.canBeLeashed(player) && !this.isAggravated();
    }

    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld level, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data, @Nullable CompoundNBT tag) {
        NautilusMind.start(this);
        return super.finalizeSpawn(level, difficulty, reason, data, tag);
    }

    @Override
    public boolean canMate(AnimalEntity other) {
        return other != this && other.getClass() == this.getClass() && this.isInLove() && other.isInLove();
    }
}
