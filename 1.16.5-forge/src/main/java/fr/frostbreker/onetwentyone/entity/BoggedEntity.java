package fr.frostbreker.onetwentyone.entity;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mixin.AbstractSkeletonAccessor;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.monster.AbstractSkeletonEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootContext;
import net.minecraft.loot.LootParameterSets;
import net.minecraft.loot.LootParameters;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.IForgeShearable;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

/** The bogged of 1.21: a skeleton of the swamps with less health, slower poisoned arrows and mushrooms to shear. */
public class BoggedEntity extends AbstractSkeletonEntity implements IForgeShearable {
    private static final DataParameter<Boolean> SHEARED = EntityDataManager.defineId(BoggedEntity.class, DataSerializers.BOOLEAN);
    private static final ResourceLocation SHEARING_LOOT = OneTwentyOneMod.id("shearing/bogged");

    public BoggedEntity(EntityType<? extends AbstractSkeletonEntity> type, World level) {
        super(type, level);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return AbstractSkeletonEntity.createAttributes().add(Attributes.MAX_HEALTH, 16.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SHEARED, false);
    }

    public boolean isSheared() {
        return this.entityData.get(SHEARED);
    }

    public void setSheared(boolean sheared) {
        this.entityData.set(SHEARED, sheared);
    }

    @Override
    public boolean isShearable(@Nonnull ItemStack item, World level, BlockPos pos) {
        return !this.isSheared() && this.isAlive();
    }

    @Nonnull
    @Override
    public List<ItemStack> onSheared(@Nullable PlayerEntity player, @Nonnull ItemStack item, World level, BlockPos pos, int fortune) {
        level.playSound(null, this, ModSounds.BOGGED_SHEAR.get(), player == null ? SoundCategory.BLOCKS : SoundCategory.PLAYERS, 1.0F, 1.0F);
        GameEvent.post(this, GameEvent.SHEAR, player);
        this.setSheared(true);
        if (!(level instanceof ServerWorld server)) {
            return Collections.emptyList();
        }
        LootContext params = new LootContext.Builder(server)
                .withParameter(LootParameters.ORIGIN, this.position())
                .withParameter(LootParameters.THIS_ENTITY, this)
                .create(LootParameterSets.SELECTOR);
        return server.getServer().getLootTables().get(SHEARING_LOOT).getRandomItems(params);
    }

    @Override
    protected AbstractArrowEntity getArrow(ItemStack arrowStack, float distanceFactor) {
        AbstractArrowEntity arrow = super.getArrow(arrowStack, distanceFactor);
        if (arrow instanceof ArrowEntity tipped) {
            tipped.addEffect(new EffectInstance(Effects.POISON, 100));
        }
        return arrow;
    }

    /** The bogged waits 70 ticks between two arrows, and 50 in hard. */
    @Override
    public void reassessWeaponGoal() {
        super.reassessWeaponGoal();
        if (this.level != null && !this.level.isClientSide) {
            ((AbstractSkeletonAccessor) this).getBowGoal().setMinAttackInterval(this.level.getDifficulty() == Difficulty.HARD ? 50 : 70);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("sheared", this.isSheared());
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        this.setSheared(tag.getBoolean("sheared"));
    }

    @Override
    protected SoundEvent getStepSound() {
        return ModSounds.BOGGED_STEP.get();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.BOGGED_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.BOGGED_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.BOGGED_DEATH.get();
    }
}
