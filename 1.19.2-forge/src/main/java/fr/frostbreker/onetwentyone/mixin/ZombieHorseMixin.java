package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.ZombieHorse;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HorseArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

/** The zombie horse of 1.21.11 comes at night under a zombie. It can be tamed, wears armor, and burns in the sun without it. */
@Mixin(ZombieHorse.class)
public abstract class ZombieHorseMixin extends AbstractHorse {
    @Unique
    private static final UUID onetwentyone$ARMOR = UUID.fromString("556e1665-8b10-40c8-8f9d-cf9b1667f295");

    protected ZombieHorseMixin(EntityType<? extends AbstractHorse> type, Level level) {
        super(type, level);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void onetwentyone$fearFire(EntityType<? extends ZombieHorse> type, Level level, CallbackInfo info) {
        this.setPathfindingMalus(BlockPathTypes.DANGER_OTHER, -1.0F);
        this.setPathfindingMalus(BlockPathTypes.DAMAGE_OTHER, -1.0F);
    }

    @Inject(method = "createAttributes", at = @At("RETURN"))
    private static void onetwentyone$beStronger(CallbackInfoReturnable<AttributeSupplier.Builder> info) {
        info.getReturnValue().add(Attributes.MAX_HEALTH, 25.0D);
    }

    @Inject(method = "randomizeAttributes", at = @At("TAIL"))
    private void onetwentyone$beFaster(RandomSource random, CallbackInfo info) {
        double luck = random.nextDouble() + random.nextDouble() + random.nextDouble();
        this.getAttribute(Attributes.JUMP_STRENGTH).setBaseValue(0.5D + luck / 15.0D);
        luck = random.nextDouble() + random.nextDouble() + random.nextDouble();
        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue((9.0D + luck) / 42.16D);
    }

    @Inject(method = "addBehaviourGoals", at = @At("TAIL"))
    private void onetwentyone$followFood(CallbackInfo info) {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.25D, Ingredient.of(MountsOfMayhem.ZOMBIE_HORSE_FOOD), false));
    }

    // ---- spawning ----

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData data, CompoundTag tag) {
        if (reason == MobSpawnType.NATURAL && MountsOfMayhem.isEnabled()) {
            Zombie rider = EntityType.ZOMBIE.create(this.level);
            if (rider != null) {
                rider.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
                rider.finalizeSpawn(level, difficulty, reason, null, null);
                rider.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(MountsOfMayhem.IRON_SPEAR.get()));
                rider.startRiding(this);
            }
        }
        return super.finalizeSpawn(level, difficulty, reason, data, tag);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return true;
    }

    @Override
    public void aiStep() {
        if (this.isAlive() && this.isSunBurnTick() && !this.isWearingArmor() && MountsOfMayhem.isEnabled()) {
            this.setSecondsOnFire(8);
        }
        super.aiStep();
    }

    // ---- care ----

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$tame(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> info) {
        this.setPersistenceRequired();
        if (!MountsOfMayhem.isEnabled()) {
            return;
        }
        ItemStack stack = player.getItemInHand(hand);
        boolean inventory = !this.isBaby() && this.isTamed() && player.isSecondaryUseActive();
        if (!this.isVehicle() && !inventory && this.isFood(stack)) {
            info.setReturnValue(this.fedFood(player, stack));
        } else if (!this.isVehicle() && !inventory && !stack.isEmpty() && !this.isTamed()) {
            this.makeMad();
            info.setReturnValue(InteractionResult.sidedSuccess(this.level.isClientSide));
        } else if (!this.isVehicle() && !this.isBaby() && !this.isTamed()) {
            this.doPlayerRide(player);
            info.setReturnValue(InteractionResult.sidedSuccess(this.level.isClientSide));
        } else if (!this.isVehicle() && !inventory && this.isArmor(stack) && !this.isWearingArmor()) {
            // Like the other horses of this version, which only take armor in their inventory.
            this.openCustomInventoryScreen(player);
            info.setReturnValue(InteractionResult.sidedSuccess(this.level.isClientSide));
        }
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(MountsOfMayhem.ZOMBIE_HORSE_FOOD);
    }

    @Override
    protected boolean handleEating(Player player, ItemStack stack) {
        boolean ate = false;
        if (this.getHealth() < this.getMaxHealth()) {
            this.heal(3.0F);
            ate = true;
        }
        if (!this.isTamed() && this.getTemper() < this.getMaxTemper()) {
            ate = true;
            if (!this.level.isClientSide) {
                this.modifyTemper(3);
            }
        }
        if (ate) {
            ((AbstractHorseInvoker) this).invokeEating();
            this.gameEvent(GameEvent.EAT);
        }
        return ate;
    }

    @Inject(method = "getBreedOffspring", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$noYoung(ServerLevel level, AgeableMob other, CallbackInfoReturnable<AgeableMob> info) {
        info.setReturnValue(null);
    }

    @Override
    public boolean canFallInLove() {
        return false;
    }

    @Override
    public boolean canBeLeashed(Player player) {
        return super.canBeLeashed(player) && (this.isTamed() || !(this.getFirstPassenger() instanceof Mob));
    }

    // ---- armor ----

    @Override
    public boolean canWearArmor() {
        return true;
    }

    @Override
    public boolean isArmor(ItemStack stack) {
        return stack.getItem() instanceof HorseArmorItem;
    }

    @Override
    protected void updateContainerEquipment() {
        if (!this.level.isClientSide) {
            super.updateContainerEquipment();
            ItemStack armor = this.inventory.getItem(1);
            this.setItemSlot(EquipmentSlot.CHEST, armor);
            this.setDropChance(EquipmentSlot.CHEST, 0.0F);
            this.getAttribute(Attributes.ARMOR).removeModifier(onetwentyone$ARMOR);
            if (armor.getItem() instanceof HorseArmorItem item && item.getProtection() != 0) {
                this.getAttribute(Attributes.ARMOR).addTransientModifier(new AttributeModifier(onetwentyone$ARMOR, "Horse armor bonus", item.getProtection(), AttributeModifier.Operation.ADDITION));
            }
        }
    }

    @Override
    public void containerChanged(Container container) {
        ItemStack before = this.getItemBySlot(EquipmentSlot.CHEST);
        super.containerChanged(container);
        ItemStack after = this.getItemBySlot(EquipmentSlot.CHEST);
        if (this.tickCount > 20 && this.isArmor(after) && before != after) {
            this.playSound(SoundEvents.HORSE_ARMOR, 0.5F, 1.0F);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (!this.inventory.getItem(1).isEmpty()) {
            tag.put("ArmorItem", this.inventory.getItem(1).save(new CompoundTag()));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("ArmorItem", 10)) {
            ItemStack armor = ItemStack.of(tag.getCompound("ArmorItem"));
            if (this.isArmor(armor)) {
                this.inventory.setItem(1, armor);
            }
        }
        this.updateContainerEquipment();
    }

    // ---- sounds ----

    @Override
    protected SoundEvent getAngrySound() {
        return ModSounds.ZOMBIE_HORSE_ANGRY.get();
    }

    @Override
    protected SoundEvent getEatingSound() {
        return ModSounds.ZOMBIE_HORSE_EAT.get();
    }
}
