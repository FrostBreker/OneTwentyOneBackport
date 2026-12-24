package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.water.WaterLife;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.animal.AbstractSchoolingFish;
import net.minecraft.world.entity.animal.Salmon;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Salmon come in three sizes, also in a bucket. */
@Mixin(Salmon.class)
public abstract class SalmonMixin extends AbstractSchoolingFish implements WaterLife.Sized {
    @Unique
    private static final EntityDataAccessor<Integer> ONETWENTYONE_SIZE = SynchedEntityData.defineId(Salmon.class, EntityDataSerializers.INT);
    @Unique
    private static final String ONETWENTYONE_TYPE = "type";

    private SalmonMixin(EntityType<? extends AbstractSchoolingFish> type, Level level) {
        super(type, level);
    }

    @Override
    public int onetwentyone$getSize() {
        return Mth.clamp(this.entityData.get(ONETWENTYONE_SIZE), 0, 2);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ONETWENTYONE_SIZE, WaterLife.MEDIUM);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
        super.onSyncedDataUpdated(data);
        if (ONETWENTYONE_SIZE.equals(data)) {
            this.refreshDimensions();
        }
    }

    @Override
    public float getScale() {
        return WaterLife.salmonScale(this.onetwentyone$getSize());
    }

    @Unique
    private void onetwentyone$readSize(CompoundTag tag) {
        this.entityData.set(ONETWENTYONE_SIZE, WaterLife.salmonSize(tag.getString(ONETWENTYONE_TYPE)));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString(ONETWENTYONE_TYPE, WaterLife.salmonName(this.onetwentyone$getSize()));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.onetwentyone$readSize(tag);
    }

    @Override
    public void saveToBucketTag(ItemStack bucket) {
        super.saveToBucketTag(bucket);
        bucket.getOrCreateTag().putString(ONETWENTYONE_TYPE, WaterLife.salmonName(this.onetwentyone$getSize()));
    }

    @Override
    public void loadFromBucketTag(CompoundTag tag) {
        super.loadFromBucketTag(tag);
        if (tag.contains(ONETWENTYONE_TYPE)) {
            this.onetwentyone$readSize(tag);
        }
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData group, CompoundTag tag) {
        if (WaterLife.isEnabled()) {
            this.entityData.set(ONETWENTYONE_SIZE, WaterLife.randomSalmonSize(this.random));
        }
        return super.finalizeSpawn(level, difficulty, reason, group, tag);
    }
}
