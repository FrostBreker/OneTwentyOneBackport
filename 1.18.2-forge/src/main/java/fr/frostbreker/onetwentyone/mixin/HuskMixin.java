package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.mounts.JockeyGroup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;

/** One group of husks in ten comes with a camel husk. */
@Mixin(Husk.class)
public abstract class HuskMixin extends Zombie {
    protected HuskMixin(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, SpawnGroupData data, CompoundTag tag) {
        return JockeyGroup.mountHusk(this, level, difficulty, reason, super.finalizeSpawn(level, difficulty, reason, data, tag));
    }
}
