package fr.frostbreker.onetwentyone.compat;

import fr.frostbreker.onetwentyone.mixin.SpawnPlacementsAccessor;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.world.gen.Heightmap;

/** Says where a mob appears by itself, also for a mob that has rules already. */
public final class SpawnRules {
    private SpawnRules() {
    }

    /** @param place  null to keep the kind of place the mob has now
     *  @param height null to keep the height the mob appears at now */
    public static <T extends MobEntity> void register(EntityType<T> type, EntitySpawnPlacementRegistry.PlacementType place, Heightmap.Type height, EntitySpawnPlacementRegistry.IPlacementPredicate<T> rule) {
        EntitySpawnPlacementRegistry.PlacementType newPlace = place != null ? place : EntitySpawnPlacementRegistry.getPlacementType(type);
        Heightmap.Type newHeight = height != null ? height : EntitySpawnPlacementRegistry.getHeightmapType(type);
        SpawnPlacementsAccessor.getRules().remove(type);
        EntitySpawnPlacementRegistry.register(type, newPlace, newHeight, rule);
    }
}
