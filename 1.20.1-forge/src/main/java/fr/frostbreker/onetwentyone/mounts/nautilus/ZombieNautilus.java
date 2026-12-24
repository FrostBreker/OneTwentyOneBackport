package fr.frostbreker.onetwentyone.mounts.nautilus;

import com.mojang.serialization.Dynamic;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biomes;
import org.jetbrains.annotations.Nullable;

/** The mount of some drowned. It burns in the sun without armor, and wears corals in the warm oceans. */
public class ZombieNautilus extends AbstractNautilus {
    private static final EntityDataAccessor<Boolean> WARM = SynchedEntityData.defineId(ZombieNautilus.class, EntityDataSerializers.BOOLEAN);

    public ZombieNautilus(EntityType<? extends ZombieNautilus> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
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
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("variant", this.isWarm() ? "warm" : "temperate");
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setWarm(tag.getString("variant").endsWith("warm"));
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        this.setWarm(level.getBiome(this.blockPosition()).is(Biomes.WARM_OCEAN));
        return super.finalizeSpawn(level, difficulty, reason, data, tag);
    }

    @Override
    protected Brain.Provider<ZombieNautilus> brainProvider() {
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
        this.getBrain().tick((ServerLevel) this.level(), this);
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
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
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
    public boolean canBeLeashed(Player player) {
        return super.canBeLeashed(player) && !(this.getFirstPassenger() instanceof Mob);
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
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
