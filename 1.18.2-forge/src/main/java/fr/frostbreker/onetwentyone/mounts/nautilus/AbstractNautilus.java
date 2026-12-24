package fr.frostbreker.onetwentyone.mounts.nautilus;

import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.Saddleable;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

import java.util.Random;

/** What the living nautilus and the zombie one share: a mount of the seas with a saddle, an armor and a dash. */
public abstract class AbstractNautilus extends TamableAnimal implements PlayerRideableJumping, Saddleable {
    public static final int SADDLE_SLOT = 0;
    public static final int ARMOR_SLOT = 1;
    private static final int DASH_COOLDOWN = 40;
    private static final EntityDataAccessor<Boolean> DASH = SynchedEntityData.defineId(AbstractNautilus.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SADDLED = SynchedEntityData.defineId(AbstractNautilus.class, EntityDataSerializers.BOOLEAN);

    private final SimpleContainer inventory = new SimpleContainer(2);
    private int dashCooldown;
    private float pendingDash;

    protected AbstractNautilus(EntityType<? extends AbstractNautilus> type, Level level) {
        super(type, level);
        this.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.011F, 0.0F, true);
        this.lookControl = new SmoothSwimmingLookControl(this, 10);
        this.setPathfindingMalus(BlockPathTypes.WATER, 0.0F);
        this.setDropChance(EquipmentSlot.CHEST, 0.0F);
        this.inventory.addListener(container -> this.wearInventory());
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 15.0D).add(Attributes.MOVEMENT_SPEED, 1.0D).add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3D);
    }

    public static boolean canSpawn(EntityType<? extends AbstractNautilus> type, LevelAccessor level, MobSpawnType reason, BlockPos pos, Random random) {
        int sea = level.getSeaLevel();
        return pos.getY() >= sea - 25 && pos.getY() <= sea - 5 && level.getFluidState(pos.below()).is(FluidTags.WATER) && level.getBlockState(pos.above()).is(Blocks.WATER);
    }

    protected abstract SoundEvent getDashSound();

    protected abstract SoundEvent getDashReadySound();

    protected abstract SoundEvent getMealSound();

    // ---- equipment ----

    public Container getInventory() {
        return this.inventory;
    }

    public ItemStack getArmor() {
        return this.getItemBySlot(EquipmentSlot.CHEST);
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
                this.setItemSlot(EquipmentSlot.CHEST, armor.copy());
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
    public void equipSaddle(@Nullable SoundSource source) {
        this.inventory.setItem(SADDLE_SLOT, new ItemStack(Items.SADDLE));
    }

    @Override
    public boolean isSaddled() {
        return this.entityData.get(SADDLED);
    }

    public void openCustomInventoryScreen(Player player) {
        if (player instanceof ServerPlayer server && (!this.isVehicle() || this.hasPassenger(player)) && this.isTame()) {
            NetworkHooks.openGui(server, new SimpleMenuProvider((id, bag, viewer) -> new NautilusMenu(id, bag, this), this.getDisplayName()), buf -> buf.writeVarInt(this.getId()));
        }
    }

    @Override
    public SlotAccess getSlot(int slot) {
        return slot == 400 || slot == 401 ? SlotAccess.forContainer(this.inventory, slot - 400) : super.getSlot(slot);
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
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (!this.inventory.getItem(SADDLE_SLOT).isEmpty()) {
            tag.put("SaddleItem", this.inventory.getItem(SADDLE_SLOT).save(new CompoundTag()));
        }
        if (!this.inventory.getItem(ARMOR_SLOT).isEmpty()) {
            tag.put("ArmorItem", this.inventory.getItem(ARMOR_SLOT).save(new CompoundTag()));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.inventory.setItem(SADDLE_SLOT, ItemStack.of(tag.getCompound("SaddleItem")));
        this.inventory.setItem(ARMOR_SLOT, ItemStack.of(tag.getCompound("ArmorItem")));
        this.setDropChance(EquipmentSlot.CHEST, 0.0F);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        if (!this.firstTick && DASH.equals(key) && this.dashCooldown == 0) {
            this.dashCooldown = DASH_COOLDOWN;
        }
        super.onSyncedDataUpdated(key);
    }

    // ---- swimming ----

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WaterBoundPathNavigation(this, level);
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return 0.0F;
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader level) {
        return level.isUnobstructed(this);
    }

    /** The horses of this version throw their riders off under water. */
    @Override
    public boolean rideableUnderWater() {
        return true;
    }

    @Override
    public void travel(Vec3 way) {
        if (this.getControllingPassenger() instanceof Player player && this.isAlive()) {
            Vec3 input = this.getRiddenInput(player);
            this.tickRidden(player);
            if (this.isControlledByLocalInstance()) {
                this.setSpeed(this.getRiddenSpeed());
                this.swim(input);
            } else {
                this.calculateEntityAnimation(this, false);
                this.setDeltaMovement(Vec3.ZERO);
                this.tryCheckInsideBlocks();
            }
        } else {
            this.swim(way);
        }
    }

    private void swim(Vec3 way) {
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
        if (!this.level.isClientSide && this.getFirstPassenger() instanceof Player player
                && (!player.hasEffect(MountsOfMayhem.BREATH_OF_THE_NAUTILUS.get()) || this.level.getGameTime() % 40L == 0L)) {
            player.addEffect(new MobEffectInstance(MountsOfMayhem.BREATH_OF_THE_NAUTILUS.get(), 60, 0, true, true, true));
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
        if (this.random.nextFloat() < Mth.clamp(speed * 2.0D, 0.15D, 1.0D)) {
            Vec3 front = this.calculateViewVector(Mth.clamp(this.getXRot(), -10.0F, 10.0F), this.getYRot());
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
        return this.getControllingPassenger() instanceof Player;
    }

    @Nullable
    @Override
    public Entity getControllingPassenger() {
        return this.isSaddled() && this.getFirstPassenger() instanceof Player player ? player : super.getControllingPassenger();
    }

    @Override
    public double getPassengersRidingOffset() {
        return 0.8875D;
    }

    private Vec3 getRiddenInput(Player player) {
        if (player.zza == 0.0F) {
            return new Vec3(player.xxa, 0.0D, 0.0D);
        }
        float power = player.zza < 0.0F ? -0.5F : 1.0F;
        return new Vec3(player.xxa, -Mth.sin(player.getXRot() * Mth.DEG_TO_RAD) * power, Mth.cos(player.getXRot() * Mth.DEG_TO_RAD) * power);
    }

    private void tickRidden(Player player) {
        float yaw = this.getYRot();
        yaw += Mth.wrapDegrees(player.getYRot() - yaw) * 0.5F;
        this.setRot(yaw, player.getXRot() * 0.5F);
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
        this.gameEvent(GameEvent.RAVAGER_ROAR);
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
        return stack.is(this.isTame() || this.isBaby() ? MountsOfMayhem.NAUTILUS_FOOD : MountsOfMayhem.NAUTILUS_TAMING_ITEMS);
    }

    @Override
    protected void usePlayerItem(Player player, InteractionHand hand, ItemStack stack) {
        if (stack.is(MountsOfMayhem.NAUTILUS_BUCKET_FOOD)) {
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.WATER_BUCKET)));
        } else {
            super.usePlayerItem(player, hand, stack);
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        this.setPersistenceRequired();
        ItemStack stack = player.getItemInHand(hand);
        if (this.isBaby()) {
            return super.mobInteract(player, hand);
        }
        boolean client = this.level.isClientSide;
        if (this.isTame() && player.isSecondaryUseActive()) {
            this.openCustomInventoryScreen(player);
            return InteractionResult.sidedSuccess(client);
        }
        boolean food = this.isFood(stack);
        if (food && !this.isTame()) {
            if (!client) {
                this.usePlayerItem(player, hand, stack);
                boolean tamed = this.random.nextInt(3) == 0 && !ForgeEventFactory.onAnimalTame(this, player);
                if (tamed) {
                    this.tame(player);
                    this.navigation.stop();
                }
                this.level.broadcastEntityEvent(this, (byte) (tamed ? 7 : 6));
                this.playSound(this.getMealSound(), 1.0F, 1.0F);
            }
            return InteractionResult.sidedSuccess(client);
        }
        if (food && this.getHealth() < this.getMaxHealth()) {
            if (!client) {
                FoodProperties meal = stack.getFoodProperties(this);
                this.heal(meal == null ? 1.0F : 2.0F * meal.getNutrition());
                this.usePlayerItem(player, hand, stack);
                this.playSound(this.getMealSound(), 1.0F, 1.0F);
            }
            return InteractionResult.sidedSuccess(client);
        }
        if (!stack.isEmpty()) {
            InteractionResult result = stack.interactLivingEntity(player, this, hand);
            if (result.consumesAction()) {
                return result;
            }
        }
        if (this.isTame() && !food) {
            if (!client) {
                player.startRiding(this);
                this.clearRestriction();
            }
            return InteractionResult.sidedSuccess(client);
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
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.POISON && super.canBeAffected(effect);
    }

    protected boolean isAggravated() {
        return this.getBrain().hasMemoryValue(MemoryModuleType.ANGRY_AT) || this.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET);
    }

    @Override
    public boolean canBeLeashed(Player player) {
        return super.canBeLeashed(player) && !this.isAggravated();
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        NautilusMind.start(this);
        return super.finalizeSpawn(level, difficulty, reason, data, tag);
    }

    @Override
    public boolean canMate(Animal other) {
        return other != this && other.getClass() == this.getClass() && this.isInLove() && other.isInLove();
    }
}
