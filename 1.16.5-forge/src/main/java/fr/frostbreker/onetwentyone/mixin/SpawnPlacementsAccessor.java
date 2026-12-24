package fr.frostbreker.onetwentyone.mixin;

import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(EntitySpawnPlacementRegistry.class)
public interface SpawnPlacementsAccessor {
    @Accessor("DATA_BY_TYPE")
    static Map<EntityType<?>, Object> getRules() {
        throw new AssertionError();
    }
}
