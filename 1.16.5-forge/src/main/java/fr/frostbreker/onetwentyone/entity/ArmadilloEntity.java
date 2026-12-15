package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.BreedGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.PanicGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;

public class ArmadilloEntity extends AnimalEntity {
    private static final DataParameter<Boolean> ROLLED_UP =
            EntityDataManager.defineId(ArmadilloEntity.class, DataSerializers.BOOLEAN);

    private int scuteDropTimer = 6000;
    private int unrollTimer = 0;

    public ArmadilloEntity(EntityType<? extends AnimalEntity> type, World level) {
        super(type, level);
        this.scuteDropTimer = 6000 + this.random.nextInt(6000);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return MobEntity.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 12.0)
                .add(Attributes.MOVEMENT_SPEED, 0.14);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ROLLED_UP, false);
    }

    public boolean isRolledUp() { return this.entityData.get(ROLLED_UP); }

    public void setRolledUp(boolean rolledUp) {
        this.entityData.set(ROLLED_UP, rolledUp);
        if (rolledUp) this.unrollTimer = 80;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 2.0));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.25, Ingredient.of(Items.SPIDER_EYE), false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.25));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomWalkingGoal(this, 1.0));
        this.goalSelector.addGoal(6, new LookAtGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.addGoal(7, new LookRandomlyGoal(this));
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
        return !this.level.getEntitiesOfClass(net.minecraft.entity.LivingEntity.class, this.getBoundingBox().inflate(7.0D), e -> {
            if (e == this || !e.isAlive()) return false;
            if (e.getMobType() == net.minecraft.entity.CreatureAttribute.UNDEAD) return true;
            if (e instanceof net.minecraft.entity.player.PlayerEntity) {
                net.minecraft.entity.player.PlayerEntity pl = (net.minecraft.entity.player.PlayerEntity) e;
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
    public ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (key != null && key.getPath().contains("brush") && !this.isBaby()) {
            if (!this.level.isClientSide) {
                this.spawnAtLocation(ModItems.ARMADILLO_SCUTE.get());
                this.playSound(ModSounds.ARMADILLO_BRUSH.get(), 1.0F, 1.0F);
                stack.hurtAndBreak(16, player, p -> p.broadcastBreakEvent(hand));
            }
            return ActionResultType.sidedSuccess(this.level.isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.getItem() == Items.SPIDER_EYE;
    }

    @Nullable
    @Override
    public AgeableEntity getBreedOffspring(ServerWorld level, AgeableEntity otherParent) {
        return ModEntities.ARMADILLO.get().create(level);
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("scute_time", this.scuteDropTimer);
        tag.putBoolean("rolled_up", this.isRolledUp());
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("scute_time")) this.scuteDropTimer = tag.getInt("scute_time");
        this.setRolledUp(tag.getBoolean("rolled_up"));
    }

    @Override
    protected SoundEvent getAmbientSound() { return ModSounds.ARMADILLO_AMBIENT.get(); }
    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return ModSounds.ARMADILLO_HURT.get(); }
    @Override
    protected SoundEvent getDeathSound() { return ModSounds.ARMADILLO_DEATH.get(); }
}
