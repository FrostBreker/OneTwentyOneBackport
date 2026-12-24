package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.water.WaterLife;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.passive.fish.AbstractGroupFishEntity;
import net.minecraft.entity.passive.fish.SalmonEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** SalmonEntity come in three sizes, also in a bucket. */
@Mixin(SalmonEntity.class)
public abstract class SalmonMixin extends AbstractGroupFishEntity implements WaterLife.Sized {
    @Unique
    private static final DataParameter<Integer> ONETWENTYONE_SIZE = EntityDataManager.defineId(SalmonEntity.class, DataSerializers.INT);
    @Unique
    private static final String ONETWENTYONE_TYPE = "type";

    private SalmonMixin(EntityType<? extends AbstractGroupFishEntity> type, World level) {
        super(type, level);
    }

    @Override
    public int onetwentyone$getSize() {
        return MathHelper.clamp(this.entityData.get(ONETWENTYONE_SIZE), 0, 2);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ONETWENTYONE_SIZE, WaterLife.MEDIUM);
    }

    @Override
    public void onSyncedDataUpdated(DataParameter<?> data) {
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
    private void onetwentyone$readSize(CompoundNBT tag) {
        this.entityData.set(ONETWENTYONE_SIZE, WaterLife.salmonSize(tag.getString(ONETWENTYONE_TYPE)));
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putString(ONETWENTYONE_TYPE, WaterLife.salmonName(this.onetwentyone$getSize()));
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        this.onetwentyone$readSize(tag);
    }

    @Override
    public void saveToBucketTag(ItemStack bucket) {
        super.saveToBucketTag(bucket);
        bucket.getOrCreateTag().putString(ONETWENTYONE_TYPE, WaterLife.salmonName(this.onetwentyone$getSize()));
    }

    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld level, DifficultyInstance difficulty, SpawnReason reason, ILivingEntityData group, CompoundNBT tag) {
        if (WaterLife.isEnabled()) {
            this.entityData.set(ONETWENTYONE_SIZE, WaterLife.randomSalmonSize(this.random));
        }
        if (tag != null && tag.contains(ONETWENTYONE_TYPE)) {
            this.onetwentyone$readSize(tag);
        }
        return super.finalizeSpawn(level, difficulty, reason, group, tag);
    }
}
