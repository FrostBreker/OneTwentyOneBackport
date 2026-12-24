package fr.frostbreker.onetwentyone.mounts.nautilus;

import com.mojang.serialization.Dynamic;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.CreatureAttribute;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;

/** The mount of some drowned. It burns in the sun without armor, and wears corals in the warm oceans. */
public class ZombieNautilus extends AbstractNautilus {
    private static final DataParameter<Boolean> WARM = EntityDataManager.defineId(ZombieNautilus.class, DataSerializers.BOOLEAN);

    public ZombieNautilus(EntityType<? extends ZombieNautilus> type, World level) {
        super(type, level);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return AbstractNautilus.createAttributes().add(Attributes.MOVEMENT_SPEED, 1.1D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(WARM, false);
    }

    public boolean isWarm() {
        return this.entityData.get(WARM);
    }

    public void setWarm(boolean warm) {
        this.entityData.set(WARM, warm);
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("variant", this.isWarm() ? "warm" : "temperate");
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        this.setWarm(tag.getString("variant").endsWith("warm"));
    }

    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld level, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData data, @Nullable CompoundNBT tag) {
        this.setWarm(Biomes.WARM_OCEAN.location().equals(Later.biomeAt(level, this.blockPosition())));
        return super.finalizeSpawn(level, difficulty, reason, data, tag);
    }

    @Override
    protected Brain.BrainCodec<ZombieNautilus> brainProvider() {
        return NautilusMind.provider();
    }

    @Override
    protected Brain<?> makeBrain(Dynamic<?> data) {
        return NautilusMind.make(this.brainProvider().makeBrain(data), false);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Brain<ZombieNautilus> getBrain() {
        return (Brain<ZombieNautilus>) super.getBrain();
    }

    @Override
    protected void customServerAiStep() {
        this.getBrain().tick((ServerWorld) this.level, this);
        NautilusMind.chooseActivity(this.getBrain());
        super.customServerAiStep();
    }

    @Override
    public void aiStep() {
        if (this.isAlive() && this.isSunBurnTick() && this.getArmor().isEmpty()) {
            this.setSecondsOnFire(8);
        }
        super.aiStep();
    }

    @Nullable
    @Override
    public AgeableEntity getBreedOffspring(ServerWorld level, AgeableEntity other) {
        return null;
    }

    @Override
    public boolean canFallInLove() {
        return false;
    }

    @Override
    public boolean isBaby() {
        return false;
    }

    @Override
    public boolean canBeLeashed(PlayerEntity player) {
        return super.canBeLeashed(player) && !(Later.firstPassenger(this) instanceof MobEntity);
    }

    @Override
    public CreatureAttribute getMobType() {
        return CreatureAttribute.UNDEAD;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return (this.isUnderWater() ? ModSounds.ZOMBIE_NAUTILUS_AMBIENT : ModSounds.ZOMBIE_NAUTILUS_AMBIENT_LAND).get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return (this.isUnderWater() ? ModSounds.ZOMBIE_NAUTILUS_HURT : ModSounds.ZOMBIE_NAUTILUS_HURT_LAND).get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return (this.isUnderWater() ? ModSounds.ZOMBIE_NAUTILUS_DEATH : ModSounds.ZOMBIE_NAUTILUS_DEATH_LAND).get();
    }

    @Override
    protected SoundEvent getDashSound() {
        return (this.isUnderWater() ? ModSounds.ZOMBIE_NAUTILUS_DASH : ModSounds.ZOMBIE_NAUTILUS_DASH_LAND).get();
    }

    @Override
    protected SoundEvent getDashReadySound() {
        return (this.isUnderWater() ? ModSounds.ZOMBIE_NAUTILUS_DASH_READY : ModSounds.ZOMBIE_NAUTILUS_DASH_READY_LAND).get();
    }

    @Override
    protected SoundEvent getMealSound() {
        return ModSounds.ZOMBIE_NAUTILUS_EAT.get();
    }

    @Override
    protected SoundEvent getSwimSound() {
        return ModSounds.ZOMBIE_NAUTILUS_SWIM.get();
    }
}
