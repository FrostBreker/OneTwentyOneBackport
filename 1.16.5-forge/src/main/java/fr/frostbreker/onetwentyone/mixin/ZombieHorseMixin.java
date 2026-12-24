package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.monster.ZombieEntity;
import net.minecraft.entity.passive.horse.AbstractHorseEntity;
import net.minecraft.entity.passive.horse.ZombieHorseEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.HorseArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

/** The zombie horse of 1.21.11 comes at night under a zombie. It can be tamed, wears armor, and burns in the sun without it. */
@Mixin(ZombieHorseEntity.class)
public abstract class ZombieHorseMixin extends AbstractHorseEntity {
    @Unique
    private static final UUID onetwentyone$ARMOR = UUID.fromString("556e1665-8b10-40c8-8f9d-cf9b1667f295");

    protected ZombieHorseMixin(EntityType<? extends AbstractHorseEntity> type, World level) {
        super(type, level);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void onetwentyone$fearFire(EntityType<? extends ZombieHorseEntity> type, World level, CallbackInfo info) {
        this.setPathfindingMalus(PathNodeType.DANGER_OTHER, -1.0F);
        this.setPathfindingMalus(PathNodeType.DAMAGE_OTHER, -1.0F);
    }

    @Inject(method = "createAttributes", at = @At("RETURN"))
    private static void onetwentyone$beStronger(CallbackInfoReturnable<AttributeModifierMap.MutableAttribute> info) {
        info.getReturnValue().add(Attributes.MAX_HEALTH, 25.0D);
    }

    @Inject(method = "randomizeAttributes", at = @At("TAIL"))
    private void onetwentyone$beFaster(CallbackInfo info) {
        double luck = random.nextDouble() + random.nextDouble() + random.nextDouble();
        this.getAttribute(Attributes.JUMP_STRENGTH).setBaseValue(0.5D + luck / 15.0D);
        luck = random.nextDouble() + random.nextDouble() + random.nextDouble();
        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue((9.0D + luck) / 42.16D);
    }

    @Inject(method = "addBehaviourGoals", at = @At("TAIL"))
    private void onetwentyone$followFood(CallbackInfo info) {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.25D, Ingredient.of(MountsOfMayhem.ZOMBIE_HORSE_FOOD), false));
    }

    // ---- spawning ----

    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld level, DifficultyInstance difficulty, SpawnReason reason, ILivingEntityData data, CompoundNBT tag) {
        if (reason == SpawnReason.NATURAL && MountsOfMayhem.isEnabled()) {
            ZombieEntity rider = EntityType.ZOMBIE.create(this.level);
            if (rider != null) {
                rider.moveTo(this.getX(), this.getY(), this.getZ(), this.yRot, 0.0F);
                rider.finalizeSpawn(level, difficulty, reason, null, null);
                rider.setItemSlot(EquipmentSlotType.MAINHAND, new ItemStack(MountsOfMayhem.IRON_SPEAR.get()));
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
    private void onetwentyone$tame(PlayerEntity player, Hand hand, CallbackInfoReturnable<ActionResultType> info) {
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
            info.setReturnValue(ActionResultType.sidedSuccess(this.level.isClientSide));
        } else if (!this.isVehicle() && !this.isBaby() && !this.isTamed()) {
            this.doPlayerRide(player);
            info.setReturnValue(ActionResultType.sidedSuccess(this.level.isClientSide));
        } else if (!this.isVehicle() && !inventory && this.isArmor(stack) && !this.isWearingArmor()) {
            // Like the other horses of this version, which only take armor in their inventory.
            this.openInventory(player);
            info.setReturnValue(ActionResultType.sidedSuccess(this.level.isClientSide));
        }
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return Later.is(stack, MountsOfMayhem.ZOMBIE_HORSE_FOOD);
    }

    @Override
    protected boolean handleEating(PlayerEntity player, ItemStack stack) {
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
            GameEvent.post(this, GameEvent.EAT);
        }
        return ate;
    }

    @Inject(method = "getBreedOffspring", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$noYoung(ServerWorld level, AgeableEntity other, CallbackInfoReturnable<AgeableEntity> info) {
        info.setReturnValue(null);
    }

    @Override
    public boolean canFallInLove() {
        return false;
    }

    @Override
    public boolean canBeLeashed(PlayerEntity player) {
        return super.canBeLeashed(player) && (this.isTamed() || !(Later.firstPassenger(this) instanceof MobEntity));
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
            this.setItemSlot(EquipmentSlotType.CHEST, armor);
            this.setDropChance(EquipmentSlotType.CHEST, 0.0F);
            this.getAttribute(Attributes.ARMOR).removeModifier(onetwentyone$ARMOR);
            if (armor.getItem() instanceof HorseArmorItem item && item.getProtection() != 0) {
                this.getAttribute(Attributes.ARMOR).addTransientModifier(new AttributeModifier(onetwentyone$ARMOR, "Horse armor bonus", item.getProtection(), AttributeModifier.Operation.ADDITION));
            }
        }
    }

    @Override
    public void containerChanged(IInventory container) {
        ItemStack before = this.getItemBySlot(EquipmentSlotType.CHEST);
        super.containerChanged(container);
        ItemStack after = this.getItemBySlot(EquipmentSlotType.CHEST);
        if (this.tickCount > 20 && this.isArmor(after) && before != after) {
            this.playSound(SoundEvents.HORSE_ARMOR, 0.5F, 1.0F);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        if (!this.inventory.getItem(1).isEmpty()) {
            tag.put("ArmorItem", this.inventory.getItem(1).save(new CompoundNBT()));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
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
