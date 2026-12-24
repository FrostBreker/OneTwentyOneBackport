package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.water.WaterLife;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Squids and dolphins can be young, and they grow like the animals on land. */
@Mixin(WaterMobEntity.class)
public abstract class WaterAnimalMixin extends CreatureEntity implements WaterLife.Young {
    @Unique
    private static final DataParameter<Boolean> ONETWENTYONE_YOUNG = EntityDataManager.defineId(WaterMobEntity.class, DataSerializers.BOOLEAN);
    @Unique
    private static final String ONETWENTYONE_AGE = "Age";
    @Unique
    private int onetwentyone$age;

    private WaterAnimalMixin(EntityType<? extends CreatureEntity> type, World level) {
        super(type, level);
    }

    @Unique
    private WaterMobEntity onetwentyone$self() {
        return (WaterMobEntity) (Object) this;
    }

    @Unique
    private void onetwentyone$setAge(int age) {
        this.onetwentyone$age = Math.min(0, age);
        this.entityData.set(ONETWENTYONE_YOUNG, this.onetwentyone$age < 0);
    }

    @Override
    public void onetwentyone$grow(int ticks) {
        this.onetwentyone$setAge(this.onetwentyone$age + ticks);
    }

    @Override
    public int onetwentyone$getAge() {
        return this.onetwentyone$age;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ONETWENTYONE_YOUNG, false);
    }

    @Override
    public void onSyncedDataUpdated(DataParameter<?> data) {
        if (ONETWENTYONE_YOUNG.equals(data)) {
            this.refreshDimensions();
        }
        super.onSyncedDataUpdated(data);
    }

    @Override
    public boolean isBaby() {
        return this.entityData.get(ONETWENTYONE_YOUNG);
    }

    @Override
    public void setBaby(boolean baby) {
        if (WaterLife.canBeYoung(this.onetwentyone$self()) && (!baby || WaterLife.isEnabled())) {
            this.onetwentyone$setAge(baby ? WaterLife.YOUNGEST : 0);
        }
    }

    @Override
    public float getScale() {
        return this.isBaby() ? WaterLife.youngScale(this.onetwentyone$self()) : super.getScale();
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return !this.isBaby() && super.canAttack(target);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level.isClientSide && this.onetwentyone$age < 0 && this.isAlive()) {
            this.onetwentyone$grow(1);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        if (this.onetwentyone$age < 0) {
            tag.putInt(ONETWENTYONE_AGE, this.onetwentyone$age);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        if (WaterLife.canBeYoung(this.onetwentyone$self())) {
            this.onetwentyone$setAge(tag.getInt(ONETWENTYONE_AGE));
        }
    }

    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld level, DifficultyInstance difficulty, SpawnReason reason, ILivingEntityData group, CompoundNBT tag) {
        if (WaterLife.canBeYoung(this.onetwentyone$self()) && WaterLife.isEnabled()) {
            AgeableEntity.AgeableData family = group instanceof AgeableEntity.AgeableData ? (AgeableEntity.AgeableData) group : new AgeableEntity.AgeableData(true);
            if (family.isShouldSpawnBaby() && family.getGroupSize() > 0 && level.getRandom().nextFloat() <= family.getBabySpawnChance()) {
                this.setBaby(true);
            }
            family.increaseGroupSizeByOne();
            group = family;
        }
        return super.finalizeSpawn(level, difficulty, reason, group, tag);
    }
}
