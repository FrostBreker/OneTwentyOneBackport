package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.mounts.JockeyGroup;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.monster.HuskEntity;
import net.minecraft.entity.monster.ZombieEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;

/** One group of husks in ten comes with a camel husk. */
@Mixin(HuskEntity.class)
public abstract class HuskMixin extends ZombieEntity {
    protected HuskMixin(EntityType<? extends ZombieEntity> type, World level) {
        super(type, level);
    }

    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld level, DifficultyInstance difficulty, SpawnReason reason, ILivingEntityData data, CompoundNBT tag) {
        return JockeyGroup.mountHusk(this, level, difficulty, reason, super.finalizeSpawn(level, difficulty, reason, data, tag));
    }
}
