package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

/**
 * Minecraft 1.21 Armadillo: passive Savanna/Badlands mob that rolls up when threatened,
 * periodically sheds Armadillo Scutes, and drops scutes when brushed with a Brush.
 */
public class ArmadilloEntity extends Animal {
    private static final EntityDataAccessor<Boolean> ROLLED_UP =
            SynchedEntityData.defineId(ArmadilloEntity.class, EntityDataSerializers.BOOLEAN);

    private int scuteDropTimer = 6000;
    private int unrollTimer = 0;

    public ArmadilloEntity(EntityType<? extends Animal> type, Level level) {
        super(type, level);
        this.scuteDropTimer = 6000 + this.random.nextInt(6000);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 12.0)
                .add(Attributes.MOVEMENT_SPEED, 0.14);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ROLLED_UP, false);
    }

    public boolean isRolledUp() {
        return this.entityData.get(ROLLED_UP);
    }

    public void setRolledUp(boolean rolledUp) {
        this.entityData.set(ROLLED_UP, rolledUp);
        if (rolledUp) {
            this.unrollTimer = 80;
        }
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 2.0));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.25, Ingredient.of(Items.SPIDER_EYE), false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.25));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level.isClientSide && this.isAlive() && !this.isBaby()) {
            if (--this.scuteDropTimer <= 0) {
                this.spawnAtLocation(ModItems.ARMADILLO_SCUTE.get());
                this.playSound(ModSounds.ARMADILLO_SCUTE_DROP.get(), 1.0F, 1.0F);
                this.scuteDropTimer = 6000 + this.random.nextInt(6000);
            }
            if (this.tickCount % 10 == 0 && this.isThreatened()) {
                // Vanilla: stay rolled up while a threat is within 7 blocks
                if (!this.isRolledUp()) {
                    this.setRolledUp(true);
                    this.playSound(ModSounds.ARMADILLO_ROLL.get(), 1.0F, 1.0F);
                } else {
                    this.unrollTimer = 80;
                }
            }
            if (this.isRolledUp()) {
                this.getNavigation().stop();
            }
            if (this.isRolledUp() && --this.unrollTimer <= 0) {
                this.setRolledUp(false);
            }
        }
    }

    /** Vanilla armadillo threats: undead mobs, and players that sprint or ride, within 7 blocks. */
    private boolean isThreatened() {
        return !this.level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, this.getBoundingBox().inflate(7.0D), e -> {
            if (e == this || !e.isAlive()) return false;
            if (e.getMobType() == net.minecraft.world.entity.MobType.UNDEAD) return true;
            if (e instanceof net.minecraft.world.entity.player.Player) {
                net.minecraft.world.entity.player.Player pl = (net.minecraft.world.entity.player.Player) e;
                return !pl.isSpectator() && !pl.isCreative() && (pl.isSprinting() || pl.isPassenger());
            }
            return false;
        }).isEmpty();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isRolledUp()) {
            amount = Math.max(0.0F, (amount - 1.0F) * 0.5F);
        }
        // Vanilla: a hurt armadillo that is not rolled up panics (PanicGoal) instead of rolling up
        return super.hurt(source, amount);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.getItem()) != null && net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.getItem()).getPath().contains("brush") && !this.isBaby()) {
            if (!this.level.isClientSide) {
                this.spawnAtLocation(ModItems.ARMADILLO_SCUTE.get());
                this.playSound(ModSounds.ARMADILLO_BRUSH.get(), 1.0F, 1.0F);
                stack.hurtAndBreak(16, player, p -> p.broadcastBreakEvent(hand));
            }
            return InteractionResult.sidedSuccess(this.level.isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.SPIDER_EYE);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return ModEntities.ARMADILLO.get().create(level);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("scute_time", this.scuteDropTimer);
        tag.putBoolean("rolled_up", this.isRolledUp());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("scute_time")) {
            this.scuteDropTimer = tag.getInt("scute_time");
        }
        this.setRolledUp(tag.getBoolean("rolled_up"));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ARMADILLO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.ARMADILLO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.ARMADILLO_DEATH.get();
    }
}
