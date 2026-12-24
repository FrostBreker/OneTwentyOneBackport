package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.water.WaterLife;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Squids and dolphins can be young, and they grow like the animals on land. */
@Mixin(WaterAnimal.class)
public abstract class WaterAnimalMixin extends PathfinderMob implements WaterLife.Young {
    @Unique
    private static final EntityDataAccessor<Boolean> ONETWENTYONE_YOUNG = SynchedEntityData.defineId(WaterAnimal.class, EntityDataSerializers.BOOLEAN);
    @Unique
    private static final String ONETWENTYONE_AGE = "Age";
    @Unique
    private int onetwentyone$age;

    private WaterAnimalMixin(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Unique
    private WaterAnimal onetwentyone$self() {
        return (WaterAnimal) (Object) this;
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
    public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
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
        if (!this.level().isClientSide && this.onetwentyone$age < 0 && this.isAlive()) {
            this.onetwentyone$grow(1);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.onetwentyone$age < 0) {
            tag.putInt(ONETWENTYONE_AGE, this.onetwentyone$age);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (WaterLife.canBeYoung(this.onetwentyone$self())) {
            this.onetwentyone$setAge(tag.getInt(ONETWENTYONE_AGE));
        }
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData group, CompoundTag tag) {
        if (WaterLife.canBeYoung(this.onetwentyone$self()) && WaterLife.isEnabled()) {
            AgeableMob.AgeableMobGroupData family = group instanceof AgeableMob.AgeableMobGroupData data ? data : new AgeableMob.AgeableMobGroupData(true);
            if (family.isShouldSpawnBaby() && family.getGroupSize() > 0 && level.getRandom().nextFloat() <= family.getBabySpawnChance()) {
                this.setBaby(true);
            }
            family.increaseGroupSizeByOne();
            group = family;
        }
        return super.finalizeSpawn(level, difficulty, reason, group, tag);
    }
}
